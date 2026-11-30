package net.p3pp3rf1y.sophisticatedcore.port.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** The parts of NeoForge NeoForgeStreamCodecs this mod uses. */
public final class NeoForgeStreamCodecs {
	private NeoForgeStreamCodecs() {
	}

	public static <B extends FriendlyByteBuf, V extends Enum<V>> StreamCodec<B, V> enumCodec(Class<V> enumClass) {
		return new StreamCodec<>() {
			@Override
			public V decode(B buf) {
				return buf.readEnum(enumClass);
			}

			@Override
			public void encode(B buf, V value) {
				buf.writeEnum(value);
			}
		};
	}
}
