package net.p3pp3rf1y.sophisticatedcore.port.extension;

/**
 * NeoForge IMenuProviderExtension. MixinServerPlayer honours it in ServerPlayer#openMenu(MenuProvider): when false, the open menu is only
 * closed on the server so the client keeps its mouse position and does not flicker.
 */
public interface IMenuProviderExtension {
	boolean shouldTriggerClientSideContainerClosingOnOpen();
}
