package com.greenscissors;

/**
 * Shared tuning values for both abilities. Durations and cooldowns are in game ticks (20 ticks = 1 second).
 */
public final class AbilityConfig {
	private AbilityConfig() {
	}

	// Emerald left hand: toggled with a key, stays enabled until toggled off, no cooldown.
	public static final int GREEN_HAND_COLOR = 0x0AEFB7;
	public static final float GREEN_HAND_BASE_ALPHA = 0.55F;

	// Mob highlight: 24 block radius, 10 seconds glowing, 20 seconds cooldown counted from activation.
	public static final double HIGHLIGHT_RADIUS = 24.0;
	public static final int HIGHLIGHT_DURATION_TICKS = 10 * 20;
	public static final int HIGHLIGHT_COOLDOWN_TICKS = 20 * 20;

	public static double highlightRadiusSquared() {
		return HIGHLIGHT_RADIUS * HIGHLIGHT_RADIUS;
	}
}
