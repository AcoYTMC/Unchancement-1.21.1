package net.acoyt.unchancement.impl.util.slib;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.math.Vec3d;

public record ParticleVelocity(Vec3d velocity, double randomMultiplier) {
	public static final PacketCodec<ByteBuf, ParticleVelocity> PACKET_CODEC = new PacketCodec<>() {
		public ParticleVelocity decode(ByteBuf byteBuf) {
            Vec3d vec3d = new Vec3d(byteBuf.readDouble(), byteBuf.readDouble(), byteBuf.readDouble());
			return new ParticleVelocity(vec3d, byteBuf.readDouble());
		}

		public void encode(ByteBuf byteBuf, ParticleVelocity velocity) {
            byteBuf.writeDouble(velocity.velocity.x);
            byteBuf.writeDouble(velocity.velocity.y);
            byteBuf.writeDouble(velocity.velocity.z);
			byteBuf.writeDouble(velocity.randomMultiplier());
		}
	};

	public static final ParticleVelocity ZERO = new ParticleVelocity(Vec3d.ZERO, 0);

	public static ParticleVelocity of(Vec3d velocity, double randomMultiplier) {
		return new ParticleVelocity(velocity, randomMultiplier);
	}

	public static ParticleVelocity of(Vec3d velocity) {
		return of(velocity, 0);
	}

	public static ParticleVelocity of(double randomMultiplier) {
		return of(Vec3d.ZERO, randomMultiplier);
	}
}
