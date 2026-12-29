package com.cloverfield.core.client;

import com.cloverfield.core.CloverfieldCore;
import com.cloverfield.core.network.HeavenWrathCooldownPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = CloverfieldCore.MOD_ID, value = Dist.CLIENT)
public final class HeavenWrathClientNetworking {
    private HeavenWrathClientNetworking() {}

    @SubscribeEvent
    public static void registerClientPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
                HeavenWrathCooldownPayload.TYPE,
                HeavenWrathCooldownPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> HeavenWrathHud.acceptCooldown(payload)));
    }
}
