package com.cloverfield.core.network;

import com.cloverfield.core.CloverfieldCore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record HeavenWrathResetPayload() implements CustomPacketPayload {
    public static final Type<HeavenWrathResetPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(CloverfieldCore.MOD_ID, "heaven_wrath_reset"));
    public static final StreamCodec<ByteBuf, HeavenWrathResetPayload> STREAM_CODEC =
            StreamCodec.unit(new HeavenWrathResetPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
