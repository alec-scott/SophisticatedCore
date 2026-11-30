package net.p3pp3rf1y.sophisticatedcore.port.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.Nullable;

/** NeoForge adds these two methods to GuiGraphicsExtractor. */
public final class GuiGraphicsHelper {
	private GuiGraphicsHelper() {
	}

	public static void submitPictureInPictureRenderState(GuiGraphicsExtractor graphics, PictureInPictureRenderState state) {
		graphics.guiRenderState.addPicturesInPictureState(state);
	}

	@Nullable
	public static ScreenRectangle peekScissorStack(GuiGraphicsExtractor graphics) {
		return graphics.scissorStack.peek();
	}
}
