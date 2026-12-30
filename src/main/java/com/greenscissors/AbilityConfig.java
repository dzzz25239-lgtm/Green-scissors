package com.greenscissors;

/**
 * Shared tuning values for both abilities. Durations and cooldowns are in game ticks (20 ticks = 1 second).
 */
public final class AbilityConfig {
	private AbilityConfig() {
	}

	// Emerald left hand: 15 seconds active, 25 seconds cooldown counted from activation (10 seconds after it ends).
	public static final int GREEN_HAND_DURATION_TICKS = 15 * 20;
	public static final int GREEN_HAND_COOLDOWN_TICKS = 25 * 20;
	public static final int GREEN_HAND_FADE_IN_TICKS = 6;
	public static final int GREEN_HAND_FADE_OUT_TICKS = 12;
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
