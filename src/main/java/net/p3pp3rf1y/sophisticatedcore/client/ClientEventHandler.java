package net.p3pp3rf1y.sophisticatedcore.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.p3pp3rf1y.sophisticatedcore.port.client.ClientPortEvents;
import net.p3pp3rf1y.sophisticatedcore.port.client.ContextKeyMapping;
import net.p3pp3rf1y.sophisticatedcore.port.client.fluid.FluidTintSource;
import net.p3pp3rf1y.sophisticatedcore.port.client.settings.IKeyConflictContext;
import net.p3pp3rf1y.sophisticatedcore.port.client.settings.KeyModifier;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.p3pp3rf1y.sophisticatedcore.SophisticatedCore;
import net.p3pp3rf1y.sophisticatedcore.api.IStashStorageItem;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiSoundHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.TranslationHelper;
import net.p3pp3rf1y.sophisticatedcore.client.init.ModParticles;
import net.p3pp3rf1y.sophisticatedcore.client.render.BlockHighlightRenderHelper;
import net.p3pp3rf1y.sophisticatedcore.client.render.BlockHighlightRenderer;
import net.p3pp3rf1y.sophisticatedcore.client.render.ItemDisplayPreviewRenderState;
import net.p3pp3rf1y.sophisticatedcore.client.render.ItemDisplayPreviewRenderer;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.init.ModFluids;
import net.p3pp3rf1y.sophisticatedcore.inventory.ItemStackKey;
import net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.StorageSoundHandler;
import net.p3pp3rf1y.sophisticatedcore.util.RecipeHelper;
import org.lwjgl.glfw.GLFW;

import java.util.Collections;
import java.util.Optional;

import static net.p3pp3rf1y.sophisticatedcore.port.client.settings.KeyConflictContext.GUI;

public class ClientEventHandler {
	private ClientEventHandler() {
	}

	private static final int MIDDLE_BUTTON = 2;
	private static final KeyMapping.Category SOPHISTICATEDCORE_CATEGORY = new KeyMapping.Category(SophisticatedCore.getIdentifier("main"));
	public static final ContextKeyMapping SORT_KEYBIND = new ContextKeyMapping(TranslationHelper.INSTANCE.translKeybind("sort"),
			SophisticatedScreenKeyConflictContext.INSTANCE, InputConstants.Type.MOUSE.getOrCreate(MIDDLE_BUTTON), SOPHISTICATEDCORE_CATEGORY);
	public static final ContextKeyMapping TRANSFER_TO_STORAGE_KEYBIND = new ContextKeyMapping(TranslationHelper.INSTANCE.translKeybind("transfer_to_storage"),
			ContainerScreenKeyConflictContext.INSTANCE, InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_LEFT_BRACKET), SOPHISTICATEDCORE_CATEGORY);
	public static final ContextKeyMapping TRANSFER_TO_INVENTORY_KEYBIND = new ContextKeyMapping(TranslationHelper.INSTANCE.translKeybind("transfer_to_inventory"),
			ContainerScreenKeyConflictContext.INSTANCE, InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_RIGHT_BRACKET), SOPHISTICATEDCORE_CATEGORY);

	public static void registerHandlers() {
		ModParticles.registerFactories();
		registerConditionalItemModelProperties();
		registerFluidModels();
		registerKeyMappings();
		registerRenderPipelines();
		registerPictureInPictureRenderers();

		ClientTickEvents.END_LEVEL_TICK.register(StorageSoundHandler::tick);
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> StorageSoundHandler.onWorldUnload());
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> SophisticatedCore.levelLoaded(level));
		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			ScreenEvents.afterExtract(screen).register((s, graphics, mouseX, mouseY, tickDelta) -> onDrawScreen(s, graphics, mouseX, mouseY));
			ScreenKeyboardEvents.allowKeyPress(screen).register(ClientEventHandler::allowKeyPress);
			ScreenMouseEvents.allowMouseClick(screen).register(ClientEventHandler::allowMouseClick);
		});
		ClientPortEvents.CONTAINER_SCREEN_FOREGROUND.register(ClientEventHandler::onContainerScreenForeground);
		ClientRecipeSynchronizedEvent.EVENT.register((client, recipes) -> recipesReceived(recipes.recipes()));
		ItemTooltipCallback.EVENT.register(ClientEventHandler::onItemTooltip);
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientEventHandler::submitCustomGeometry);
		ClientTickEvents.END_CLIENT_TICK.register(client -> onTickEnd());
		ClientTickEvents.END_CLIENT_TICK.register(client -> net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction.runQueuedAfterRootClose());
	}

	private static void registerConditionalItemModelProperties() {
		ConditionalItemModelProperties.ID_MAPPER.put(SophisticatedCore.getIdentifier("ender_linker_bound"), EnderLinkerBound.MAP_CODEC);
	}

	private static void onTickEnd() {
		ItemStackKey.clearCache();
	}

	private static void submitCustomGeometry(net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext context) {
		float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		BlockHighlightRenderer.submit(context.submitNodeCollector(), context.poseStack(), partialTick, context.levelState().cameraRenderState.pos);
	}

	private static void registerRenderPipelines() {
		RenderPipelines.register(BlockHighlightRenderHelper.THICK_HIGHLIGHT_PIPELINE);
	}

	private static void registerPictureInPictureRenderers() {
		PictureInPictureRendererRegistry.register(context -> new ItemDisplayPreviewRenderer(context.bufferSource()));
	}

	private static void registerKeyMappings() {
		KeyMappingHelper.registerKeyMapping(SORT_KEYBIND);
		KeyMappingHelper.registerKeyMapping(TRANSFER_TO_STORAGE_KEYBIND);
		KeyMappingHelper.registerKeyMapping(TRANSFER_TO_INVENTORY_KEYBIND);
	}

	/** NeoForge ScreenEvent.KeyPressed.Pre: returns false to cancel (consume) the key press. */
	public static boolean allowKeyPress(Screen screen, KeyEvent event) {
		InputConstants.Key key = InputConstants.getKey(event);
		boolean shiftDown = Minecraft.getInstance().hasShiftDown() || (event.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0;
		if (SORT_KEYBIND.isActiveAndMatches(key) && tryCallSort(screen)) {
			GuiSoundHelper.playButtonClickSound();
			return false;
		} else if (isActiveAndMatchesIgnoringShift(TRANSFER_TO_STORAGE_KEYBIND, key) && tryCallTransferToStorage(screen, !shiftDown)) {
			GuiSoundHelper.playButtonClickSound();
			return false;
		} else if (isActiveAndMatchesIgnoringShift(TRANSFER_TO_INVENTORY_KEYBIND, key) && tryCallTransferToInventory(screen, !shiftDown)) {
			GuiSoundHelper.playButtonClickSound();
			return false;
		}
		return true;
	}

	/** NeoForge ScreenEvent.MouseButtonPressed.Pre: returns false to cancel (consume) the click. */
	public static boolean allowMouseClick(Screen screen, MouseButtonEvent event) {
		InputConstants.Key input = InputConstants.Type.MOUSE.getOrCreate(event.button());
		if (SORT_KEYBIND.isActiveAndMatches(input) && tryCallSort(screen)) {
			GuiSoundHelper.playButtonClickSound();
			return false;
		} else if (isActiveAndMatchesIgnoringShift(TRANSFER_TO_STORAGE_KEYBIND, input)
				&& tryCallTransferToStorage(screen, !Minecraft.getInstance().hasShiftDown())) {
			GuiSoundHelper.playButtonClickSound();
			return false;
		} else if (isActiveAndMatchesIgnoringShift(TRANSFER_TO_INVENTORY_KEYBIND, input)
				&& tryCallTransferToInventory(screen, !Minecraft.getInstance().hasShiftDown())) {
			GuiSoundHelper.playButtonClickSound();
			return false;
		}
		return true;
	}

	public static boolean isActiveAndMatchesIgnoringShift(ContextKeyMapping keyMapping, InputConstants.Key key) {
		Minecraft mc = Minecraft.getInstance();
		return keyMapping.isActiveAndMatches(key)
				|| key != InputConstants.UNKNOWN && key.equals(keyMapping.getKey()) && keyMapping.getKeyConflictContext().isActive()
						&& keyMapping.getKeyModifier() == KeyModifier.NONE && mc.hasShiftDown() && !mc.hasControlDown() && !mc.hasAltDown();
	}

	private static boolean tryCallTransferToStorage(Screen gui, boolean transferAll) {
		if (gui instanceof StorageScreenBase<?> screen) {
			screen.getMenu().transferItemsToStorage(transferAll);
			return true;
		}
		return false;
	}

	private static boolean tryCallTransferToInventory(Screen gui, boolean transferAll) {
		if (gui instanceof StorageScreenBase<?> screen) {
			screen.getMenu().transferItemsToPlayerInventory(transferAll);
			return true;
		}
		return false;
	}

	private static boolean tryCallSort(Screen gui) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && mc.player.containerMenu instanceof StorageContainerMenuBase<?> container && gui instanceof StorageScreenBase<?> screen) {
			MouseHandler mh = mc.mouseHandler;
			double mouseX = mh.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth();
			double mouseY = mh.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight();
			Slot selectedSlot = screen.getHoveredSlot(mouseX, mouseY);
			if (selectedSlot == null || container.isNotPlayersInventorySlot(selectedSlot.index)) {
				container.sort();
				return true;
			}
		}
		return false;
	}

	private static void recipesReceived(java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<?>> recipes) {
		RecipeHelper.setRecipes(net.minecraft.world.item.crafting.RecipeMap.create(recipes));
		RecipeHelper.onRecipesUpdated();
	}

	private static void onDrawScreen(Screen gui, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
		Minecraft mc = Minecraft.getInstance();
		if (!(gui instanceof AbstractContainerScreen<?> containerGui) || gui instanceof CreativeModeInventoryScreen || mc.player == null) {
			return;
		}
		ItemStack held = containerGui.getMenu().getCarried();
		if (!held.isEmpty()) {
			renderStashTooltip(gui, guiGraphics, mouseX, mouseY, containerGui, held);
		}
	}

	private static void onContainerScreenForeground(AbstractContainerScreen<?> containerGui, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
		Minecraft mc = Minecraft.getInstance();
		if (containerGui instanceof CreativeModeInventoryScreen || mc.player == null) {
			return;
		}
		AbstractContainerMenu menu = containerGui.getMenu();
		LinkerCraftingDiagnostics.requestIfChanged(menu);
		renderLinkerCraftingDiagnostics(guiGraphics, menu);
		ItemStack held = menu.getCarried();
		if (held.isEmpty()) {
			return;
		}

		Slot under = containerGui.hoveredSlot;
		for (Slot s : menu.slots) {
			ItemStack stack = s.getItem();
			if (s == under || stack.isEmpty()) {
				continue;
			}
			getStashResult(stack, held).filter(stashResult -> s.mayPickup(mc.player))
					.ifPresent(stashResult -> renderStashSign(mc, guiGraphics, s, stack, stashResult));
		}
	}

	private static void renderLinkerCraftingDiagnostics(GuiGraphicsExtractor guiGraphics, AbstractContainerMenu menu) {
		for (Slot slot : menu.slots) {
			renderLinkerCraftingDiagnostic(guiGraphics, slot);
		}
		if (menu instanceof StorageContainerMenuBase<?> storageContainer) {
			storageContainer.upgradeSlots.forEach(slot -> renderLinkerCraftingDiagnostic(guiGraphics, slot));
		}
	}

	private static void renderLinkerCraftingDiagnostic(GuiGraphicsExtractor guiGraphics, Slot slot) {
		if (LinkerCraftingDiagnostics.getStatusMessage(slot.index) != null) {
			guiGraphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x80FF0000);
		}
	}

	private static void onItemTooltip(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, java.util.List<Component> tooltip) {
		if (!(Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen)) {
			return;
		}
		Slot slot = screen.hoveredSlot;
		if (slot == null || slot.getItem() != stack) {
			return;
		}
		String statusMessage = LinkerCraftingDiagnostics.getStatusMessage(slot.index);
		if (statusMessage != null) {
			tooltip.add(TranslationHelper.INSTANCE.translStatusMessage(statusMessage).withStyle(ChatFormatting.RED));
		}
	}

	private static void renderStashTooltip(Screen screen, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, AbstractContainerScreen<?> containerGui, ItemStack held) {
		Slot under = containerGui.hoveredSlot;
		if (under != null) {
			ItemStack inInventory = under.getItem();
			if (inInventory.getCount() == 1 && inInventory.getItem() instanceof IStashStorageItem stashStorageItem) {
				renderSpecialTooltip(screen, guiGraphics, mouseX, mouseY, held, getStashTooltip(inInventory, held, stashStorageItem));
			} else if (held.getItem() instanceof IStashStorageItem stashStorageItem) {
				renderSpecialTooltip(screen, guiGraphics, mouseX, mouseY, inInventory, getStashTooltip(held, inInventory, stashStorageItem));
			}
		}
	}

	private static void renderStashSign(Minecraft mc, GuiGraphicsExtractor guiGraphics, Slot s, ItemStack stack, IStashStorageItem.StashResult stashResult) {
		int x = s.x;
		int y = s.y;

		int color = ARGB.opaque(stashResult == IStashStorageItem.StashResult.MATCH_AND_SPACE ? ChatFormatting.GREEN.getColor() : 0xFFFF00);
		if (stack.getItem() instanceof IStashStorageItem) {
			guiGraphics.text(mc.font, "+", x + 10, y + 8, color);
		} else {
			guiGraphics.text(mc.font, "-", x + 1, y, color);
		}
	}

	private static void renderSpecialTooltip(Screen screen, GuiGraphicsExtractor guiGraphics, int x, int y, ItemStack stack,
			Optional<TooltipComponent> tooltipComponent) {
		GuiHelper.extractTooltip(screen, guiGraphics, stack,
				Collections.singletonList(Component.translatable(TranslationHelper.INSTANCE.translItemTooltip("storage") + ".right_click_to_add_to_storage")),
				tooltipComponent, x, y);
	}

	private static Optional<IStashStorageItem.StashResult> getStashResult(ItemStack inInventory, ItemStack held) {
		if (inInventory.getCount() == 1 && inInventory.getItem() instanceof IStashStorageItem stashStorageItem) {
			return getStashResult(inInventory, held, stashStorageItem);
		}

		if (held.getItem() instanceof IStashStorageItem stashStorageItem) {
			return getStashResult(held, inInventory, stashStorageItem);
		}
		return Optional.empty();
	}

	private static Optional<IStashStorageItem.StashResult> getStashResult(ItemStack potentialStashStorage, ItemStack potentiallyStashable,
			IStashStorageItem stashStorageItem) {
		IStashStorageItem.StashResult stashResult = stashStorageItem.getItemStashable(Minecraft.getInstance().level.registryAccess(), potentialStashStorage,
				potentiallyStashable);
		if (stashResult == IStashStorageItem.StashResult.NO_SPACE) {
			return Optional.empty();
		}
		return Optional.of(stashResult);
	}

	private static Optional<TooltipComponent> getStashTooltip(ItemStack potentialStashStorage, ItemStack potentiallyStashable,
			IStashStorageItem stashStorageItem) {
		if (stashStorageItem.getItemStashable(Minecraft.getInstance().level.registryAccess(), potentialStashStorage,
				potentiallyStashable) == IStashStorageItem.StashResult.NO_SPACE) {
			return Optional.empty();
		}
		return stashStorageItem.getInventoryTooltip(potentialStashStorage);
	}

	private static void registerFluidModels() {
		FluidRenderingRegistry.register(ModFluids.XP_STILL.get(), ModFluids.XP_FLOWING.get(),
				new FluidModel.Unbaked(
						new net.minecraft.client.resources.model.sprite.Material(Identifier.fromNamespaceAndPath(SophisticatedCore.MOD_ID, "block/xp_still")),
						new net.minecraft.client.resources.model.sprite.Material(Identifier.fromNamespaceAndPath(SophisticatedCore.MOD_ID, "block/xp_flowing")),
						null, (FluidTintSource) fluidState -> 0xD9FFFFFF));
	}

	private static class SophisticatedScreenKeyConflictContext implements IKeyConflictContext {
		public static final SophisticatedScreenKeyConflictContext INSTANCE = new SophisticatedScreenKeyConflictContext();

		@Override
		public boolean isActive() {
			return GUI.isActive() && Minecraft.getInstance().screen instanceof StorageScreenBase<?>;
		}

		@Override
		public boolean conflicts(IKeyConflictContext other) {
			return this == other;
		}
	}

	private static class ContainerScreenKeyConflictContext implements IKeyConflictContext {
		public static final ContainerScreenKeyConflictContext INSTANCE = new ContainerScreenKeyConflictContext();

		@Override
		public boolean isActive() {
			return GUI.isActive() && Minecraft.getInstance().screen instanceof AbstractContainerScreen<?>;
		}

		@Override
		public boolean conflicts(IKeyConflictContext other) {
			return this == other;
		}
	}
}
