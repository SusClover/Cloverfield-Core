package com.cloverfield.core.server;

import com.cloverfield.core.CloverfieldCore;
import com.cloverfield.core.config.HeavenWrathConfig;
import com.cloverfield.core.network.HeavenWrathCooldownPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative charge, target validation, warning and impact controller. */
@EventBusSubscriber(modid = CloverfieldCore.MOD_ID)
public final class HeavenWrathController {
    private static final Map<UUID, Charge> CHARGING = new HashMap<>();
    private static final Map<UUID, Strike> PENDING_STRIKES = new HashMap<>();

    private HeavenWrathController() {
    }

    public static void resetCooldown(net.minecraft.world.entity.player.Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || !HeavenWrathConfig.developerCooldownReset()) {
            return;
        }
        HeavenWrathCooldownData.get(serverPlayer.level().getServer()).clearCooldown(serverPlayer.getUUID());
        syncCooldown(serverPlayer, 0);
        serverPlayer.sendOverlayMessage(net.minecraft.network.chat.Component.literal(
                "Developer: Heaven's Wrath cooldown reset."));
    }

    private static void syncCooldown(ServerPlayer player, int remainingTicks) {
        PacketDistributor.sendToPlayer(player, new HeavenWrathCooldownPayload(
                Math.max(0, remainingTicks), Math.max(1, HeavenWrathConfig.cooldownTicks())));
    }

    public static void handleInput(net.minecraft.world.entity.player.Player player, boolean held) {
        if (!(player instanceof ServerPlayer serverPlayer) || !serverPlayer.isAlive()) {
            return;
        }

        UUID id = serverPlayer.getUUID();
        ServerLevel level = serverPlayer.level();
        long now = serverPlayer.level().getServer().overworld().getGameTime();

        if (held) {
            if (CHARGING.containsKey(id) || PENDING_STRIKES.containsKey(id)) {
                return;
            }
            // Temporary open access: Palladium ability permission will be reintroduced later.
            long cooldownUntil = HeavenWrathCooldownData.get(serverPlayer.level().getServer()).getCooldownUntil(id);
            if (now < cooldownUntil) {
                serverPlayer.sendOverlayMessage(net.minecraft.network.chat.Component.literal(
                        "Heaven's Wrath is recharging."));
                return;
            }
            CHARGING.put(id, new Charge(level, now));
            serverPlayer.sendOverlayMessage(net.minecraft.network.chat.Component.literal(
                    "Heaven's Wrath: targeting. Release to fire."));
            return;
        }

        Charge charge = CHARGING.remove(id);
        if (charge == null) {
            return;
        }
        if (!serverPlayer.isAlive() || serverPlayer.level() != charge.level) {
            return;
        }

        HitResult hit = serverPlayer.pick(HeavenWrathConfig.targetRange(), 0.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            serverPlayer.sendOverlayMessage(net.minecraft.network.chat.Component.literal(
                    "Heaven's Wrath: no valid surface selected."));
            return;
        }

        Vec3 target = blockHit.getLocation();
        if (serverPlayer.distanceToSqr(target) > HeavenWrathConfig.targetRange() * HeavenWrathConfig.targetRange()) {
            return;
        }
        var targetState = charge.level.getBlockState(blockHit.getBlockPos());
        var targetShape = targetState.getShape(charge.level, blockHit.getBlockPos(), CollisionContext.empty());
        if (targetShape.isEmpty()) {
            serverPlayer.sendOverlayMessage(net.minecraft.network.chat.Component.literal(
                    "Heaven's Wrath: invalid impact surface."));
            return;
        }
        BlockPos targetBlock = blockHit.getBlockPos();
        target = new Vec3(target.x, targetBlock.getY() + targetShape.max(Direction.Axis.Y) + 0.025D, target.z);

        int chargeTicks = (int) Math.max(0L, Math.min(
                HeavenWrathConfig.maxChargeTicks(), now - charge.startedAt));
        float damage = HeavenWrathConfig.baseDamage()
                + HeavenWrathConfig.maxChargeDamageBonus()
                * (chargeTicks / (float) HeavenWrathConfig.maxChargeTicks());

        HeavenWrathCooldownData.get(serverPlayer.level().getServer())
                .setCooldownUntil(id, now + HeavenWrathConfig.cooldownTicks());
        syncCooldown(serverPlayer, HeavenWrathConfig.cooldownTicks());
        PENDING_STRIKES.put(id, new Strike(charge.level, target, damage,
                HeavenWrathConfig.warningTicks(), id));
        serverPlayer.sendOverlayMessage(net.minecraft.network.chat.Component.literal(
                "Heaven's Wrath locked. Incoming orbital strike!"));
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            long now = player.level().getServer().overworld().getGameTime();
            long remaining = Math.max(0L, HeavenWrathCooldownData.get(player.level().getServer())
                    .getCooldownUntil(player.getUUID()) - now);
            syncCooldown(player, (int) Math.min(Integer.MAX_VALUE, remaining));
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        CHARGING.remove(id);
        PENDING_STRIKES.remove(id);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if (CHARGING.containsKey(player.getUUID())) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 3, HeavenWrathConfig.chargeSlowness(), true, false, false));
            ServerLevel level = player.level();
            Charge charge = CHARGING.get(player.getUUID());
            long elapsed = charge == null ? 0L : Math.max(0L, level.getGameTime() - charge.startedAt);
            double progress = Math.min(1.0D, elapsed / (double) HeavenWrathConfig.maxChargeTicks());
            int sparkCount = 2 + (int) Math.floor(progress * 10.0D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    sparkCount, 0.35D + progress * 0.25D, 0.55D, 0.35D + progress * 0.25D, 0.02D);
            level.sendParticles(ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    1 + (int) Math.floor(progress * 5.0D), 0.2D + progress * 0.3D,
                    0.35D, 0.2D + progress * 0.3D, 0.01D);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<UUID, Strike>> iterator = PENDING_STRIKES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Strike> entry = iterator.next();
            Strike strike = entry.getValue();
            strike.ticksRemaining--;

            ServerPlayer caster = server.getPlayerList().getPlayer(entry.getKey());
            if (caster == null || !caster.isAlive() || caster.level() != strike.level) {
                iterator.remove();
                continue;
            }

            if (strike.ticksRemaining > 0) {
                strike.level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        strike.target.x, strike.target.y + 0.15D, strike.target.z,
                        8, 0.8D, 0.1D, 0.8D, 0.03D);
                continue;
            }

            executeImpact(strike, caster);
            iterator.remove();
        }
    }

    private static void executeImpact(Strike strike, ServerPlayer caster) {
        ServerLevel level = strike.level;
        Vec3 center = strike.target;

        // The vertical particle column is the visible orbital beam.
        for (double y = center.y + 48.0D; y > center.y + 1.0D; y -= 2.0D) {
            level.sendParticles(ParticleTypes.END_ROD,
                    center.x, y, center.z, 5, 0.22D, 0.65D, 0.22D, 0.04D);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z,
                18, 1.1D, 0.5D, 1.1D, 0.08D);

        double radius = HeavenWrathConfig.impactRadius();
        AABB bounds = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, bounds,
                entity -> entity.isAlive()
                        && entity.distanceToSqr(center) <= radius * radius
                        && (HeavenWrathConfig.selfDamage() || !entity.getUUID().equals(strike.owner)))) {
            target.hurt(level.damageSources().playerAttack(caster), strike.damage);
        }

        if (HeavenWrathConfig.damageBlocks()) {
            int blockRadius = (int) Math.ceil(radius);
            BlockPos origin = BlockPos.containing(center);
            for (BlockPos pos : BlockPos.betweenClosed(
                    origin.offset(-blockRadius, -blockRadius, -blockRadius),
                    origin.offset(blockRadius, blockRadius, blockRadius))) {
                if (pos.distToCenterSqr(center) <= radius * radius) {
                    level.destroyBlock(pos, true, caster);
                }
            }
        }
    }

    private record Charge(ServerLevel level, long startedAt) {
    }

    private static final class Strike {
        private final ServerLevel level;
        private final Vec3 target;
        private final float damage;
        private final UUID owner;
        private int ticksRemaining;

        private Strike(ServerLevel level, Vec3 target, float damage, int ticksRemaining, UUID owner) {
            this.level = level;
            this.target = target;
            this.damage = damage;
            this.ticksRemaining = ticksRemaining;
            this.owner = owner;
        }
    }
}
