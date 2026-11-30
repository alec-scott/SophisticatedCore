package net.p3pp3rf1y.sophisticatedcore.port.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.p3pp3rf1y.sophisticatedcore.port.client.settings.IKeyConflictContext;
import net.p3pp3rf1y.sophisticatedcore.port.client.settings.KeyConflictContext;
import net.p3pp3rf1y.sophisticatedcore.port.client.settings.KeyModifier;

/**
 * A KeyMapping that knows the NeoForge key conflict context and key modifier. Vanilla only uses it for the controls screen and for
 * its key lookup (26.1 supports several mappings per key), the context is applied by {@link #isActiveAndMatches}.
 */
public class ContextKeyMapping extends KeyMapping {
	private IKeyConflictContext conflictContext;
	private final KeyModifier keyModifier;

	public ContextKeyMapping(String name, IKeyConflictContext conflictContext, InputConstants.Key key, Category category) {
		this(name, conflictContext, KeyModifier.NONE, key, category);
	}

	public ContextKeyMapping(String name, IKeyConflictContext conflictContext, KeyModifier keyModifier, InputConstants.Key key, Category category) {
		super(name, key.getType(), key.getValue(), category);
		this.conflictContext = conflictContext;
		this.keyModifier = keyModifier;
	}

	public ContextKeyMapping(String name, InputConstants.Type type, int keyCode, Category category) {
		this(name, KeyConflictContext.UNIVERSAL, KeyModifier.NONE, type.getOrCreate(keyCode), category);
	}

	public IKeyConflictContext getKeyConflictContext() {
		return conflictContext;
	}

	public void setKeyConflictContext(IKeyConflictContext conflictContext) {
		this.conflictContext = conflictContext;
	}

	public KeyModifier getKeyModifier() {
		return keyModifier;
	}

	public InputConstants.Key getKey() {
		return this.key;
	}

	/** NeoForge KeyMapping#isActiveAndMatches for any mapping: vanilla mappings are always in the universal context. */
	public static boolean isActiveAndMatches(KeyMapping mapping, InputConstants.Key keyCode) {
		if (mapping instanceof ContextKeyMapping contextMapping) {
			return contextMapping.isActiveAndMatches(keyCode);
		}
		return keyCode != InputConstants.UNKNOWN && keyCode.equals(net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.getBoundKeyOf(mapping));
	}

	/** Whether the conflict context and the modifier of this mapping are active right now. */
	public boolean isContextAndModifierActive() {
		return getKeyConflictContext().isActive() && getKeyModifier().isActive(getKeyConflictContext());
	}

	/**
	 * NeoForge KeyMapping#consumeClick for mappings polled each tick: vanilla counts the clicks regardless of context and modifier here, so all pending
	 * clicks are consumed and the click only counts when the context and modifier are active.
	 */
	public boolean consumeContextClick() {
		boolean clicked = false;
		while (consumeClick()) {
			clicked = true;
		}
		return clicked && isContextAndModifierActive();
	}

	public boolean isActiveAndMatches(InputConstants.Key keyCode) {
		return keyCode != InputConstants.UNKNOWN && keyCode.equals(getKey()) && getKeyConflictContext().isActive()
				&& getKeyModifier().isActive(getKeyConflictContext());
	}
}
