package net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.jei;

import net.p3pp3rf1y.sophisticatedcore.compat.ICompat;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.common.CommonPayloads;
import net.p3pp3rf1y.sophisticatedcore.port.net.PayloadRegistrar;

public class JeiCompat implements ICompat {
	@Override
	public void init() {
		registerPackets();
	}

	@Override
	public void setup() {
		// noop
	}

	private void registerPackets() {
		PayloadRegistrar.playToServer(JeiTransferRecipePayload.TYPE, JeiTransferRecipePayload.STREAM_CODEC, JeiTransferRecipePayload::handlePayload);

		CommonPayloads.registerPackets();
	}
}
