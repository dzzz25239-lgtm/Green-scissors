package com.greenscissors.client;

import com.greenscissors.GreenscissorsMod;
import com.greenscissors.network.HighlightRequestPayload;
import com.greenscissors.network.HighlightResultPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class GreenscissorsClient implements ClientModInitializer {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(GreenscissorsMod.id("main"));

	private static KeyMapping greenHandKey;
	private static KeyMapping highlightMobsKey;

	@Override
	public void onInitializeClient() {
		greenHandKey = KeyBindingHelper.registerKeyBinding(
			new KeyMapping(
				"key.greenscissors.green_hand",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_V,
				KEY_CATEGORY
			)
		);
		highlightMobsKey = KeyBindingHelper.registerKeyBinding(
			new KeyMapping(
				"key.greenscissors.highlight_mobs",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_Z,
				KEY_CATEGORY
			)
		);

		ClientPlayNetworking.registerGlobalReceiver(
			HighlightResultPayload.TYPE,
			(payload, context) -> HighlightClientState.handleResult(payload)
		);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> HighlightClientState.reset());
		ClientTickEvents.END_CLIENT_TICK.register(GreenscissorsClient::onEndClientTick);
	}

	private static void onEndClientTick(Minecraft client) {
		// In singleplayer the pause menu stops the integrated server, so freeze the highlight cooldown there as well.
		if (client.isPaused()) {
			return;
		}

		HighlightClientState.tick();

		while (greenHandKey.consumeClick()) {
			if (client.player != null) {
				handleGreenHandKey();
			}
		}
		while (highlightMobsKey.consumeClick()) {
			if (client.player != null) {
				handleHighlightKey(client);
			}
		}
	}

	private static void handleGreenHandKey() {
		boolean enabled = GreenHandClientState.toggle();
		if (enabled) {
			ClientFeedback.overlay(ClientFeedback.accent("message.greenscissors.green_hand.enabled"));
			ClientFeedback.playChime(1.45F, 0.6F);
		} else {
			ClientFeedback.overlay(ClientFeedback.accent("message.greenscissors.green_hand.disabled"));
			ClientFeedback.playChime(0.95F, 0.5F);
		}
	}

	private static void handleHighlightKey(Minecraft client) {
		if (client.getConnection() != null && ClientPlayNetworking.canSend(HighlightRequestPayload.TYPE)) {
			ClientPlayNetworking.send(HighlightRequestPayload.INSTANCE);
		} else {
			ClientFeedback.overlay(ClientFeedback.accent("message.greenscissors.highlight.server_unavailable"));
		}
	}
}
