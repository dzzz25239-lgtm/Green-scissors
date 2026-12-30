package com.greenscissors.client;

import com.greenscissors.AbilityConfig;

/**
 * Client-side state for the cosmetic emerald hand. The ability is a simple toggle: it starts enabled,
 * has no duration or cooldown and stays in the chosen state until the player presses the key again.
 * It works on any server because it is rendered locally.
 */
public final class GreenHandClientState {
	private static boolean enabled = true;

	private GreenHandClientState() {
	}

	/**
	 * @return the new state: true when the emerald hand is now enabled, false when it was disabled
	 */
	public static boolean toggle() {
		enabled = !enabled;
		return enabled;
	}

	public static boolean isEnabled() {
		return enabled;
	}

	/**
	 * ARGB tint applied to the white arm texture. RGB is always #0AEFB7; alpha stays constant so the
	 * translucent emerald arm is always equally visible while enabled.
	 */
	public static int getArgbTint() {
		if (!enabled) {
			return 0;
		}
		int alpha = Math.round(AbilityConfig.GREEN_HAND_BASE_ALPHA * 255.0F);
		return (alpha << 24) | AbilityConfig.GREEN_HAND_COLOR;
	}
}
