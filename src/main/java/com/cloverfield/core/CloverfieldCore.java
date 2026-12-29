package com.cloverfield.core;

import com.cloverfield.core.config.HeavenWrathConfig;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/** Main entry point for Cloverfield Core. */
@Mod(CloverfieldCore.MOD_ID)
public final class CloverfieldCore {
    public static final String MOD_ID = "cloverfield_core";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CloverfieldCore(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, HeavenWrathConfig.SPEC);
        LOGGER.info("Cloverfield Core is initializing.");
    }
}
