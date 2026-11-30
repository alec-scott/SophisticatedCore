package net.p3pp3rf1y.sophisticatedcore.port.util;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** NeoForge adds a SavedDataType constructor without a data fixer type; this is the equivalent. */
public final class SavedDataTypes {
	private SavedDataTypes() {
	}

	public static <T extends SavedData> SavedDataType<T> create(Identifier id, Supplier<T> constructor, Codec<T> codec) {
		return new SavedDataType<>(id, constructor, codec, null);
	}
}
