package net.acoyt.unchancement.impl.util.slib;

import io.netty.buffer.ByteBuf;
import net.acoyt.unchancement.impl.util.UnUtil;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.function.ValueLists;

import java.util.function.IntFunction;

public enum ParticleAnchor {
	BASE, BODY, EYES, CHEST, FEET;

	private static final IntFunction<ParticleAnchor> INDEX_MAPPER = UnUtil.createIndexToValueFunction(ParticleAnchor::ordinal, values(), ValueLists.OutOfBoundsHandling.ZERO);
	public static final PacketCodec<ByteBuf, ParticleAnchor> PACKET_CODEC = PacketCodecs.indexed(INDEX_MAPPER, ParticleAnchor::ordinal);
}
