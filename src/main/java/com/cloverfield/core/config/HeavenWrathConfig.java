package com.cloverfield.core.config;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-synced gameplay and developer settings for Heaven's Wrath. */
public final class HeavenWrathConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<String> REQUIRED_POWER =
            BUILDER.comment("Palladium power identifier reserved for the future permission binding.")
                    .define("requiredPower", "cloverfield:speedster");
    private static final ModConfigSpec.ConfigValue<String> REQUIRED_ABILITY =
            BUILDER.comment("Palladium ability key reserved for the future permission binding.")
                    .define("requiredAbility", "heavens_wrath");

    private static final ModConfigSpec.BooleanValue DEVELOPER_COOLDOWN_RESET =
            BUILDER.comment("Enable the developer cooldown reset keybind (default F8). Disabled for normal gameplay.")
                    .define("developerCooldownReset", false);
    private static final ModConfigSpec.BooleanValue DEVELOPER_DEBUG_VISUALS =
            BUILDER.comment("Enable additional Heaven's Wrath charge and targeting diagnostics.")
                    .define("developerDebugVisuals", false);

    private static final ModConfigSpec.DoubleValue TARGET_RANGE =
            BUILDER.comment("Maximum targeting distance in blocks.")
                    .defineInRange("targetRange", 64.0D, 1.0D, 256.0D);
    private static final ModConfigSpec.IntValue COOLDOWN_TICKS =
            BUILDER.comment("Cooldown after releasing the targeting key, in ticks.")
                    .defineInRange("cooldownTicks", 12000, 0, 72000);
    private static final ModConfigSpec.IntValue WARNING_TICKS =
            BUILDER.comment("Warning time between firing and impact, in ticks.")
                    .defineInRange("warningTicks", 60, 1, 400);
    private static final ModConfigSpec.IntValue MAX_CHARGE_TICKS =
            BUILDER.comment("Time required to reach maximum charge, in ticks.")
                    .defineInRange("maxChargeTicks", 100, 1, 1200);
    private static final ModConfigSpec.DoubleValue BASE_DAMAGE =
            BUILDER.comment("Base damage dealt at minimum charge.")
                    .defineInRange("baseDamage", 50.0D, 0.0D, 1000.0D);
    private static final ModConfigSpec.DoubleValue MAX_CHARGE_DAMAGE_BONUS =
            BUILDER.comment("Additional damage at maximum charge.")
                    .defineInRange("maxChargeDamageBonus", 50.0D, 0.0D, 1000.0D);
    private static final ModConfigSpec.DoubleValue IMPACT_RADIUS =
            BUILDER.comment("Damage radius in blocks.")
                    .defineInRange("impactRadius", 50.0D, 0.5D, 64.0D);
    private static final ModConfigSpec.BooleanValue DAMAGE_BLOCKS =
            BUILDER.comment("Whether the impact destroys blocks.")
                    .define("damageBlocks", true);
    private static final ModConfigSpec.BooleanValue SELF_DAMAGE =
            BUILDER.comment("Whether the caster can be hurt by their own orbital strike.")
                    .define("selfDamage", true);
    private static final ModConfigSpec.IntValue CHARGE_SLOWNESS =
            BUILDER.comment("Slowness amplifier applied while charging (0 = Slowness I).")
                    .defineInRange("chargeSlowness", 1, 0, 4);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private HeavenWrathConfig() {}

    public static Identifier requiredPower() {
        String value = REQUIRED_POWER.get();
        int separator = value.indexOf(':');
        if (separator < 1 || separator == value.length() - 1) {
            return Identifier.fromNamespaceAndPath("cloverfield", "speedster");
        }
        return Identifier.fromNamespaceAndPath(value.substring(0, separator), value.substring(separator + 1));
    }

    public static String requiredAbility() { return REQUIRED_ABILITY.get(); }
    public static boolean developerCooldownReset() { return DEVELOPER_COOLDOWN_RESET.get(); }
    public static boolean developerDebugVisuals() { return DEVELOPER_DEBUG_VISUALS.get(); }
    public static double targetRange() { return TARGET_RANGE.get(); }
    public static int cooldownTicks() { return COOLDOWN_TICKS.get(); }
    public static int warningTicks() { return WARNING_TICKS.get(); }
    public static int maxChargeTicks() { return MAX_CHARGE_TICKS.get(); }
    public static float baseDamage() { return BASE_DAMAGE.get().floatValue(); }
    public static float maxChargeDamageBonus() { return MAX_CHARGE_DAMAGE_BONUS.get().floatValue(); }
    public static double impactRadius() { return IMPACT_RADIUS.get(); }
    public static boolean damageBlocks() { return DAMAGE_BLOCKS.get(); }
    public static boolean selfDamage() { return SELF_DAMAGE.get(); }
    public static int chargeSlowness() { return CHARGE_SLOWNESS.get(); }
}
