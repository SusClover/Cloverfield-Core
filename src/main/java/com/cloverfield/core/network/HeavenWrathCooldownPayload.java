package com.cloverfield.core.network;

import com.cloverfield.core.CloverfieldCore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record HeavenWrathCooldownPayload(int remainingTicks, int totalTicks) implements CustomPacketPayload {
    public static final Type<HeavenWrathCooldownPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(CloverfieldCore.MOD_ID, "heaven_wrath_cooldown"));
    public static final StreamCodec<ByteBuf, HeavenWrathCooldownPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, HeavenWrathCooldownPayload::remainingTicks,
            ByteBufCodecs.VAR_INT, HeavenWrathCooldownPayload::totalTicks,
            HeavenWrathCooldownPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
