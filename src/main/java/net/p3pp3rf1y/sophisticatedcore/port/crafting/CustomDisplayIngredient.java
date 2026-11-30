package net.p3pp3rf1y.sophisticatedcore.port.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.p3pp3rf1y.sophisticatedcore.SophisticatedCore;

/** NeoForge CustomDisplayIngredient: an ingredient that matches like its base but is displayed as the given SlotDisplay. */
public record CustomDisplayIngredient(Ingredient base, SlotDisplay display) implements CustomIngredient {
	public static final MapCodec<CustomDisplayIngredient> CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(Ingredient.CODEC.fieldOf("base").forGetter(CustomDisplayIngredient::base),
					SlotDisplay.CODEC.fieldOf("display").forGetter(CustomDisplayIngredient::display)).apply(instance, CustomDisplayIngredient::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, CustomDisplayIngredient> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC,
			CustomDisplayIngredient::base, SlotDisplay.STREAM_CODEC, CustomDisplayIngredient::display, CustomDisplayIngredient::new);
	public static final CustomIngredientSerializer<CustomDisplayIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
		@Override
		public Identifier getIdentifier() {
			return SophisticatedCore.getIdentifier("custom_display");
		}

		@Override
		public MapCodec<CustomDisplayIngredient> getCodec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, CustomDisplayIngredient> getStreamCodec() {
			return STREAM_CODEC;
		}
	};

	public static Ingredient of(Ingredient base, SlotDisplay display) {
		return new CustomDisplayIngredient(base, display).toVanilla();
	}

	@Override
	public boolean test(ItemStack stack) {
		return base.test(stack);
	}

	@Override
	public Stream<Holder<Item>> items() {
		return base.items();
	}

	@Override
	public boolean requiresTesting() {
		return base.requiresTesting();
	}

	@Override
	public CustomIngredientSerializer<?> getSerializer() {
		return SERIALIZER;
	}
}
