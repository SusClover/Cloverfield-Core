package com.cloverfield.core.client;

import com.cloverfield.core.CloverfieldCore;
import com.cloverfield.core.network.HeavenWrathCooldownPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = CloverfieldCore.MOD_ID, value = Dist.CLIENT)
public final class HeavenWrathHud {
    private static int remainingTicks;
    private static int totalTicks = 1;
    private static int readyTicks;

    private HeavenWrathHud() {}

    public static void acceptCooldown(HeavenWrathCooldownPayload payload) {
        totalTicks = Math.max(1, payload.totalTicks());
        remainingTicks = Math.max(0, Math.min(totalTicks, payload.remainingTicks()));
        if (remainingTicks == 0) readyTicks = 50;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (remainingTicks > 0) {
            remainingTicks--;
            if (remainingTicks == 0) readyTicks = 50;
        } else if (readyTicks > 0) {
            readyTicks--;
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || remainingTicks <= 0 && readyTicks <= 0) return;

        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        int width = 142;
        int height = 34;
        int x = graphics.guiWidth() - width - 10;
        int y = graphics.guiHeight() / 2 - 18;
        graphics.fill(x, y, x + width, y + height, 0xB5101726);
        graphics.outline(x, y, width, height, 0xFF83CFFF);

        if (remainingTicks > 0) {
            double seconds = remainingTicks / 20.0D;
            double progress = 1.0D - remainingTicks / (double) totalTicks;
            graphics.text(minecraft.font, "HEAVEN'S WRATH", x + 8, y + 5, 0xFFE9F6FF);
            graphics.text(minecraft.font, String.format(java.util.Locale.ROOT, "%.1fs", seconds),
                    x + width - 38, y + 5, 0xFFFFFFFF);
            graphics.fill(x + 8, y + 21, x + width - 8, y + 27, 0xFF27364A);
            graphics.fill(x + 8, y + 21, x + 8 + (int) ((width - 16) * progress), y + 27, 0xFF67C8FF);
        } else {
            graphics.text(minecraft.font, "HEAVEN'S WRATH", x + 8, y + 5, 0xFFE9F6FF);
            graphics.text(minecraft.font, "READY", x + 8, y + 19, 0xFF8DFFC5);
        }
    }
}
