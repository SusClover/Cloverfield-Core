package com.cloverfield.core.server;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent server-wide cooldown storage for Heaven's Wrath.
 * Expiration times use the Overworld game-time clock so they remain valid
 * across dimensions and server restarts.
 */
public final class HeavenWrathCooldownData extends SavedData {
    private static final MapCodec<HeavenWrathCooldownData> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.unboundedMap(Codec.STRING, Codec.LONG)
                            .optionalFieldOf("cooldowns", Map.of())
                            .forGetter(data -> data.cooldowns)
            ).apply(instance, HeavenWrathCooldownData::new)
    );

    private static final SavedDataType<HeavenWrathCooldownData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("cloverfield_core", "heaven_wrath_cooldowns"),
            HeavenWrathCooldownData::new,
            CODEC,
            null
    );

    private final Map<String, Long> cooldowns;

    private HeavenWrathCooldownData() {
        this(Map.of());
    }

    private HeavenWrathCooldownData(Map<String, Long> cooldowns) {
        this.cooldowns = new HashMap<>(cooldowns);
    }

    public static HeavenWrathCooldownData get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public long getCooldownUntil(UUID playerId) {
        return cooldowns.getOrDefault(playerId.toString(), 0L);
    }

    public void setCooldownUntil(UUID playerId, long expirationTick) {
        cooldowns.put(playerId.toString(), expirationTick);
        setDirty();
    }

    public void clearCooldown(UUID playerId) {
        if (cooldowns.remove(playerId.toString()) != null) {
            setDirty();
        }
    }
}
