package net.p3pp3rf1y.sophisticatedcore.port.client.settings;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** NeoForge KeyModifier (the modifier key that has to be held for a key mapping). */
public enum KeyModifier {
	CONTROL {
		@Override
		public boolean matches(InputConstants.Key key) {
			return key.getValue() == GLFW.GLFW_KEY_LEFT_CONTROL || key.getValue() == GLFW.GLFW_KEY_RIGHT_CONTROL;
		}

		@Override
		public boolean isActive() {
			return Minecraft.getInstance().hasControlDown();
		}
	},
	SHIFT {
		@Override
		public boolean matches(InputConstants.Key key) {
			return key.getValue() == GLFW.GLFW_KEY_LEFT_SHIFT || key.getValue() == GLFW.GLFW_KEY_RIGHT_SHIFT;
		}

		@Override
		public boolean isActive() {
			return Minecraft.getInstance().hasShiftDown();
		}
	},
	ALT {
		@Override
		public boolean matches(InputConstants.Key key) {
			return key.getValue() == GLFW.GLFW_KEY_LEFT_ALT || key.getValue() == GLFW.GLFW_KEY_RIGHT_ALT;
		}

		@Override
		public boolean isActive() {
			return Minecraft.getInstance().hasAltDown();
		}
	},
	NONE {
		@Override
		public boolean matches(InputConstants.Key key) {
			return false;
		}

		@Override
		public boolean isActive() {
			return true;
		}

		@Override
		public boolean isActive(IKeyConflictContext conflictContext) {
			if (conflictContext != null && !conflictContext.conflicts(KeyConflictContext.IN_GAME)) {
				for (KeyModifier keyModifier : new KeyModifier[] {CONTROL, SHIFT, ALT}) {
					if (keyModifier.isActive(conflictContext)) {
						return false;
					}
				}
			}
			return true;
		}
	};

	public abstract boolean matches(InputConstants.Key key);

	public abstract boolean isActive();

	public boolean isActive(IKeyConflictContext conflictContext) {
		return this.isActive();
	}
}
