package net.p3pp3rf1y.sophisticatedcore.port.client;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/** Client events NeoForge has but Fabric API does not; fired from mixins in the mixin.client package. */
public final class ClientPortEvents {
	private ClientPortEvents() {
	}

	@FunctionalInterface
	public interface ContainerScreenForeground {
		void onForeground(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY);
	}

	/** NeoForge ContainerScreenEvent.Render.Foreground: after the labels of a container screen, inside the translated pose. */
	public static final Event<ContainerScreenForeground> CONTAINER_SCREEN_FOREGROUND = EventFactory.createArrayBacked(ContainerScreenForeground.class,
			listeners -> (screen, graphics, mouseX, mouseY) -> {
				for (ContainerScreenForeground listener : listeners) {
					listener.onForeground(screen, graphics, mouseX, mouseY);
				}
			});
}
