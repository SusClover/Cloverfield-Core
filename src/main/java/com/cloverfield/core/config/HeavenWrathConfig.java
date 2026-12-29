package com.cloverfield.core.config;

import net.minecraft.resources.Identifier;

/**
 * Central gameplay defaults for Heaven's Wrath.
 *
 * Kept together so these values can be moved into a NeoForge config spec without
 * spreading balance values throughout the implementation.
 */
public final class HeavenWrathConfig {
    public static final Identifier REQUIRED_POWER =
            Identifier.fromNamespaceAndPath("cloverfield", "speedster");
    public static final String REQUIRED_ABILITY = "heavens_wrath";

    public static final double TARGET_RANGE = 64.0D;
    public static final int COOLDOWN_TICKS = 20 * 30;
    public static final int WARNING_TICKS = 40;
    public static final int MAX_CHARGE_TICKS = 100;
    public static final float BASE_DAMAGE = 18.0F;
    public static final float MAX_CHARGE_DAMAGE_BONUS = 12.0F;
    public static final double IMPACT_RADIUS = 6.0D;
    public static final boolean DAMAGE_BLOCKS = false;
    public static final boolean SELF_DAMAGE = true;
    public static final float CHARGE_SLOWNESS = 1.0F;

    private HeavenWrathConfig() {
    }
}
