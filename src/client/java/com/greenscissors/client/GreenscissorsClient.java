package com.greenscissors.client;

import com.greenscissors.AbilityConfig;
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
				InputConstants.KEY_G,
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
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			GreenHandClientState.reset();
			HighlightClientState.reset();
		});
		ClientTickEvents.END_CLIENT_TICK.register(GreenscissorsClient::onEndClientTick);
	}

	private static void onEndClientTick(Minecraft client) {
		// In singleplayer the pause menu stops the integrated server, so freeze ability timers there as well.
		if (client.isPaused()) {
			return;
		}

		GreenHandClientState.tick();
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
		if (GreenHandClientState.tryActivate()) {
			ClientFeedback.overlay(
				ClientFeedback.accent(
					"message.greenscissors.green_hand.activated",
					ClientFeedback.seconds(AbilityConfig.GREEN_HAND_DURATION_TICKS)
				)
			);
			ClientFeedback.playChime(1.45F, 0.6F);
		} else if (GreenHandClientState.isActive()) {
			ClientFeedback.overlay(
				ClientFeedback.accent(
					"message.greenscissors.green_hand.active",
					ClientFeedback.seconds(GreenHandClientState.getActiveTicksRemaining())
				)
			);
		} else if (GreenHandClientState.isOnCooldown()) {
			ClientFeedback.overlay(
				ClientFeedback.accent(
					"message.greenscissors.green_hand.cooldown",
					ClientFeedback.seconds(GreenHandClientState.getCooldownTicksRemaining())
				)
			);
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
