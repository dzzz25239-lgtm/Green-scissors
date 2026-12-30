package com.greenscissors.client;

import com.greenscissors.AbilityConfig;
import com.greenscissors.network.HighlightResultPayload;

public final class HighlightClientState {
	private static int cooldownTicksRemaining;

	private HighlightClientState() {
	}

	public static void tick() {
		if (cooldownTicksRemaining > 0) {
			cooldownTicksRemaining--;
		}
	}

	public static void reset() {
		cooldownTicksRemaining = 0;
	}

	public static void handleResult(HighlightResultPayload payload) {
		switch (payload.result()) {
			case ACTIVATED -> {
				cooldownTicksRemaining = payload.cooldownTicks();
				ClientFeedback.overlay(
					ClientFeedback.accent(
						"message.greenscissors.highlight.activated",
						payload.mobCount(),
						ClientFeedback.seconds(AbilityConfig.HIGHLIGHT_DURATION_TICKS)
					)
				);
			}
			case ON_COOLDOWN -> {
				cooldownTicksRemaining = Math.max(cooldownTicksRemaining, payload.cooldownTicks());
				ClientFeedback.overlay(
					ClientFeedback.accent(
						"message.greenscissors.highlight.cooldown",
						ClientFeedback.seconds(payload.cooldownTicks())
					)
				);
			}
			case NO_MOBS -> ClientFeedback.overlay(
				ClientFeedback.accent(
					"message.greenscissors.highlight.no_mobs",
					(int) AbilityConfig.HIGHLIGHT_RADIUS
				)
			);
		}
	}
}
