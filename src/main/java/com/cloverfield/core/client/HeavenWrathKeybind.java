package com.cloverfield.core.client;

import com.cloverfield.core.CloverfieldCore;
import com.cloverfield.core.network.HeavenWrathPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientPacketDistributor;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/** Hold to aim and charge; release to commit the strike. */
@EventBusSubscriber(modid = CloverfieldCore.MOD_ID, value = Dist.CLIENT)
public final class HeavenWrathKeybind {
    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(CloverfieldCore.MOD_ID, "abilities"));
    private static KeyMapping key;
    private static boolean previousDown;
    private static boolean locallyHolding;

    private HeavenWrathKeybind() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        key = new KeyMapping(
                "key.cloverfield_core.heavens_wrath",
                net.neoforged.neoforge.client.settings.KeyConflictContext.IN_GAME,
                net.minecraft.client.KeyMapping.Category.GAMEPLAY == null
                        ? net.minecraft.client.KeyMapping.Category.GAMEPLAY
                        : net.minecraft.client.KeyMapping.Category.GAMEPLAY,
                net.minecraft.client.KeyMapping.Category.GAMEPLAY);
        // Replace the placeholder mapping with the actual configurable key.
        key = new KeyMapping(
                "key.cloverfield_core.heavens_wrath",
                net.minecraft.client.KeyMapping.Category.GAMEPLAY == null
                        ? net.minecraft.client.KeyMapping.Category.GAMEPLAY
                        : net.minecraft.client.KeyMapping.Category.GAMEPLAY,
                GLFW.GLFW_KEY_G,
                CATEGORY);
        event.register(key);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null || key == null) {
            if (locallyHolding) {
                send(false);
            }
            previousDown = false;
            locallyHolding = false;
            return;
        }

        boolean down = key.isDown();
        if (down != previousDown) {
            locallyHolding = down;
            send(down);
            previousDown = down;
        }
    }

    private static void send(boolean held) {
        ClientPacketDistributor.sendToServer(new HeavenWrathPayload(held));
    }

    public static boolean isLocallyHolding() {
        return locallyHolding;
    }
}
