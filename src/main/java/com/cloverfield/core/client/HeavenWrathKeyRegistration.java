package com.cloverfield.core.client;

import com.cloverfield.core.CloverfieldCore;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = CloverfieldCore.MOD_ID, value = Dist.CLIENT)
public final class HeavenWrathKeyRegistration {
    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(CloverfieldCore.MOD_ID, "abilities"));
    public static KeyMapping KEY;
    public static KeyMapping RESET_KEY;

    private HeavenWrathKeyRegistration() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        KEY = new KeyMapping("key.cloverfield_core.heavens_wrath",
                KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
        RESET_KEY = new KeyMapping("key.cloverfield_core.heavens_wrath_reset",
                KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F8, CATEGORY);
        event.register(KEY);
        event.register(RESET_KEY);
    }
}
