package com.cloverfield.core;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.common.Mod;

/**
 * Main entry point for Cloverfield Core.
 *
 * Client rendering and other optional systems will be registered from here
 * as the project grows.
 */
@Mod(CloverfieldCore.MOD_ID)
public final class CloverfieldCore {
    public static final String MOD_ID = "cloverfield_core";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CloverfieldCore() {
        LOGGER.info("Cloverfield Core is initializing.");
    }
}
