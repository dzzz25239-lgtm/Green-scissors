package com.greenscissors;

/**
 * Shared tuning values for the mod's abilities. Durations and cooldowns are in game ticks (20 ticks = 1 second).
 */
public final class AbilityConfig {
	private AbilityConfig() {
	}

	// Emerald left hand: toggled with a key, stays enabled until toggled off, no cooldown.
	public static final int GREEN_HAND_COLOR = 0x0AEFB7;
	public static final float GREEN_HAND_BASE_ALPHA = 0.55F;

	// Local player glow: same emerald hue, intentionally dimmed so the outline stays subtle.
	public static final float PLAYER_GLOW_BRIGHTNESS = 0.6F;
	public static final int PLAYER_GLOW_COLOR = dimColor(GREEN_HAND_COLOR, PLAYER_GLOW_BRIGHTNESS);

	// Mob highlight: 24 block radius, 10 seconds glowing, 20 seconds cooldown counted from activation.
	public static final double HIGHLIGHT_RADIUS = 24.0;
	public static final int HIGHLIGHT_DURATION_TICKS = 10 * 20;
	public static final int HIGHLIGHT_COOLDOWN_TICKS = 20 * 20;

	public static double highlightRadiusSquared() {
		return HIGHLIGHT_RADIUS * HIGHLIGHT_RADIUS;
	}

	private static int dimColor(int rgb, float factor) {
		int r = Math.round(((rgb >> 16) & 0xFF) * factor);
		int g = Math.round(((rgb >> 8) & 0xFF) * factor);
		int b = Math.round((rgb & 0xFF) * factor);
		return (clampByte(r) << 16) | (clampByte(g) << 8) | clampByte(b);
	}

	private static int clampByte(int value) {
		return Math.max(0, Math.min(255, value));
	}
}
