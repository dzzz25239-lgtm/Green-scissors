package com.greenscissors;

import com.greenscissors.network.HighlightRequestPayload;
import com.greenscissors.network.HighlightResultPayload;
import com.greenscissors.server.HighlightAbility;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GreenscissorsMod implements ModInitializer {
	public static final String MOD_ID = "greenscissors";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(HighlightRequestPayload.TYPE, HighlightRequestPayload.STREAM_CODEC);
		PayloadTypeRegistry.playS2C().register(HighlightResultPayload.TYPE, HighlightResultPayload.STREAM_CODEC);

		ServerPlayNetworking.registerGlobalReceiver(
			HighlightRequestPayload.TYPE,
			(payload, context) -> HighlightAbility.handleRequest(context.player(), context.server())
		);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> HighlightAbility.clearCooldowns());

		LOGGER.info("Green Scissors initialized");
	}
}
