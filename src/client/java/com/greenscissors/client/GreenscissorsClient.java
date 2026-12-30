package com.greenscissors.client;

import com.greenscissors.GreenscissorsMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class GreenscissorsClient implements ClientModInitializer {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(GreenscissorsMod.id("main"));

	private static KeyMapping greenHandKey;
	private static KeyMapping highlightMobsKey;
	private static KeyMapping playerGlowKey;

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
		playerGlowKey = KeyBindingHelper.registerKeyBinding(
			new KeyMapping(
				"key.greenscissors.player_glow",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_R,
				KEY_CATEGORY
			)
		);

		PunchyCompat.registerIfPresent();

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> HighlightClientState.reset());
		ClientTickEvents.END_CLIENT_TICK.register(GreenscissorsClient::onEndClientTick);
	}

	private static void onEndClientTick(Minecraft client) {
		// In singleplayer the pause menu stops the integrated server, so freeze timers there as well.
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
				HighlightClientState.activate(client);
			}
		}
		while (playerGlowKey.consumeClick()) {
			if (client.player != null) {
				handlePlayerGlowKey();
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

	private static void handlePlayerGlowKey() {
		boolean enabled = PlayerGlowClientState.toggle();
		if (enabled) {
			ClientFeedback.overlay(ClientFeedback.accent("message.greenscissors.player_glow.enabled"));
			ClientFeedback.playChime(1.25F, 0.55F);
		} else {
			ClientFeedback.overlay(ClientFeedback.accent("message.greenscissors.player_glow.disabled"));
			ClientFeedback.playChime(0.85F, 0.45F);
		}
	}
}
