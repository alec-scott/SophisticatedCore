package net.p3pp3rf1y.sophisticatedcore.port.client.settings;

/** NeoForge IKeyConflictContext: where a key mapping is active. Only evaluated by {@link ContextKeyMapping}; vanilla does not know about it. */
public interface IKeyConflictContext {
	boolean isActive();

	boolean conflicts(IKeyConflictContext other);
}
