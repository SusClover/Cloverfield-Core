package com.cloverfield.core.network;

import com.cloverfield.core.CloverfieldCore;
import com.cloverfield.core.client.HeavenWrathHud;
import com.cloverfield.core.server.HeavenWrathController;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = CloverfieldCore.MOD_ID)
public final class HeavenWrathNetworking {
    private HeavenWrathNetworking() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(HeavenWrathPayload.TYPE, HeavenWrathPayload.STREAM_CODEC,
                        (payload, context) -> {
                            if (context.player() != null) {
                                HeavenWrathController.handleInput(context.player(), payload.held());
                            }
                        })
                .playToServer(HeavenWrathResetPayload.TYPE, HeavenWrathResetPayload.STREAM_CODEC,
                        (payload, context) -> {
                            if (context.player() != null) {
                                HeavenWrathController.resetCooldown(context.player());
                            }
                        })
                .playToClient(HeavenWrathCooldownPayload.TYPE, HeavenWrathCooldownPayload.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(() -> HeavenWrathHud.acceptCooldown(payload)));
    }
}
