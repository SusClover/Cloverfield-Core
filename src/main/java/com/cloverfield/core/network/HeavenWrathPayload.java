package com.cloverfield.core.network;

import com.cloverfield.core.CloverfieldCore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client-to-server hold/release input. The server never trusts a client target position. */
public record HeavenWrathPayload(boolean held) implements CustomPacketPayload {
    public static final Type<HeavenWrathPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(CloverfieldCore.MOD_ID, "heaven_wrath_input"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HeavenWrathPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, HeavenWrathPayload::held, HeavenWrathPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
