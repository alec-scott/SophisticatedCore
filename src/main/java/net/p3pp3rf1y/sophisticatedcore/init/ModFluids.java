package net.p3pp3rf1y.sophisticatedcore.init;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.p3pp3rf1y.sophisticatedcore.SophisticatedCore;
import net.p3pp3rf1y.sophisticatedcore.port.registry.DeferredRegister;

import java.util.Optional;
import java.util.function.Supplier;

public class ModFluids {
	private ModFluids() {
	}

	public static final Identifier EXPERIENCE_TAG_NAME = Identifier.fromNamespaceAndPath("c", "experience");

	public static final TagKey<Fluid> EXPERIENCE_TAG = TagKey.create(Registries.FLUID, EXPERIENCE_TAG_NAME);
	public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, SophisticatedCore.MOD_ID);

	public static final Supplier<FlowingFluid> XP_STILL = FLUIDS.register("xp_still", XpFluid.Source::new);

	public static final Supplier<FlowingFluid> XP_FLOWING = FLUIDS.register("xp_flowing", XpFluid.Flowing::new);

	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SophisticatedCore.MOD_ID);
	public static final Supplier<Item> XP_BUCKET = ITEMS.registerItem("xp_bucket", properties -> new BucketItem(XP_STILL.get(), properties.stacksTo(1)));

	/** The former FluidType "experience": light level 10, density 800, viscosity 1500. */
	private static final FluidVariantAttributeHandler XP_ATTRIBUTES = new FluidVariantAttributeHandler() {
		@Override
		public Component getName(FluidVariant fluidVariant) {
			return Component.translatable("fluid_type." + SophisticatedCore.MOD_ID + ".experience");
		}

		@Override
		public int getLightEmission(FluidVariant variant) {
			return 10;
		}

		@Override
		public int getViscosity(FluidVariant variant, net.minecraft.world.level.Level world) {
			return 1500;
		}
	};

	public static void register() {
		// touching this class registers the fluids and the bucket; the attributes are registered here
		FluidVariantAttributes.register(XP_STILL.get(), XP_ATTRIBUTES);
		FluidVariantAttributes.register(XP_FLOWING.get(), XP_ATTRIBUTES);
	}

	/** Replacement for NeoForge BaseFlowingFluid with the properties this mod used (default NeoForge values, no block). */
	public abstract static class XpFluid extends FlowingFluid {
		@Override
		public Fluid getFlowing() {
			return XP_FLOWING.get();
		}

		@Override
		public Fluid getSource() {
			return XP_STILL.get();
		}

		@Override
		protected boolean canConvertToSource(ServerLevel level) {
			return false;
		}

		@Override
		protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
			BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
			Block.dropResources(state, level, pos, blockEntity);
		}

		@Override
		protected int getSlopeFindDistance(LevelReader level) {
			return 4;
		}

		@Override
		protected int getDropOff(LevelReader level) {
			return 1;
		}

		@Override
		public Item getBucket() {
			return XP_BUCKET == null ? Items.AIR : XP_BUCKET.get();
		}

		@Override
		protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
			return direction == Direction.DOWN && !isSame(fluid);
		}

		@Override
		public int getTickDelay(LevelReader level) {
			return 5;
		}

		@Override
		protected float getExplosionResistance() {
			return 1;
		}

		@Override
		protected BlockState createLegacyBlock(FluidState state) {
			return Blocks.AIR.defaultBlockState();
		}

		@Override
		public boolean isSame(Fluid fluid) {
			return fluid == XP_STILL.get() || fluid == XP_FLOWING.get();
		}

		@Override
		public Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
			return Optional.empty();
		}

		public static class Flowing extends XpFluid {
			public Flowing() {
				registerDefaultState(getStateDefinition().any().setValue(LEVEL, 7));
			}

			@Override
			protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
				super.createFluidStateDefinition(builder);
				builder.add(LEVEL);
			}

			@Override
			public int getAmount(FluidState state) {
				return state.getValue(LEVEL);
			}

			@Override
			public boolean isSource(FluidState state) {
				return false;
			}
		}

		public static class Source extends XpFluid {
			@Override
			public int getAmount(FluidState state) {
				return 8;
			}

			@Override
			public boolean isSource(FluidState state) {
				return true;
			}
		}
	}
}
