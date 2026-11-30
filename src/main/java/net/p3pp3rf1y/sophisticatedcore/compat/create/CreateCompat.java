package net.p3pp3rf1y.sophisticatedcore.compat.create;

import net.p3pp3rf1y.sophisticatedcore.compat.ICompat;
import net.p3pp3rf1y.sophisticatedcore.port.net.PayloadRegistrar;

public class CreateCompat implements ICompat {
	@Override
	public void init() {
		registerPayloads();
	}

	@Override
	public void setup() {

	}

	public void registerPayloads() {
		PayloadRegistrar.playToClient(MountedStorageContentsPayload.TYPE, MountedStorageContentsPayload.STREAM_CODEC, MountedStorageContentsPayload::handlePayload);
		PayloadRegistrar.playToClient(MountedStorageSettingsPayload.TYPE, MountedStorageSettingsPayload.STREAM_CODEC, MountedStorageSettingsPayload::handlePayload);
		PayloadRegistrar.playToClient(MountedStorageUpdatePayload.TYPE, MountedStorageUpdatePayload.STREAM_CODEC, MountedStorageUpdatePayload::handlePayload);
	}
}
