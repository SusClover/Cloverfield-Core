package com.cloverfield.core.client;

import com.cloverfield.core.CloverfieldCore;
import com.cloverfield.core.config.HeavenWrathConfig;
import com.cloverfield.core.network.HeavenWrathResetPayload;
import com.cloverfield.core.network.HeavenWrathPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/** Hold to aim and charge; release to commit the strike. */
@EventBusSubscriber(modid = CloverfieldCore.MOD_ID, value = Dist.CLIENT)
public final class HeavenWrathKeybind {
    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(CloverfieldCore.MOD_ID, "abilities"));
    private static boolean previousDown;
    private static boolean locallyHolding;

    private HeavenWrathKeybind() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null || HeavenWrathKeyRegistration.KEY == null) {
            if (locallyHolding) {
                send(false);
            }
            previousDown = false;
            locallyHolding = false;
            return;
        }

        if (HeavenWrathKeyRegistration.RESET_KEY != null
                && HeavenWrathConfig.developerCooldownReset()
                && HeavenWrathKeyRegistration.RESET_KEY.consumeClick()) {
            ClientPacketDistributor.sendToServer(new HeavenWrathResetPayload());
        }

        boolean down = HeavenWrathKeyRegistration.KEY.isDown();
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
