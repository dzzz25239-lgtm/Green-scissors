package com.greenscissors.client;

import com.greenscissors.AbilityConfig;
import net.minecraft.util.Mth;

/**
 * Client-side state for the cosmetic emerald hand. The ability works on any server because it is rendered locally.
 */
public final class GreenHandClientState {
	private static int activeTicksRemaining;
	private static int cooldownTicksRemaining;
	private static int activeElapsedTicks;

	private GreenHandClientState() {
	}

	public static void tick() {
		if (activeTicksRemaining > 0) {
			activeTicksRemaining--;
			activeElapsedTicks++;
		}
		if (cooldownTicksRemaining > 0) {
			cooldownTicksRemaining--;
		}
	}

	public static void reset() {
		activeTicksRemaining = 0;
		cooldownTicksRemaining = 0;
		activeElapsedTicks = 0;
	}

	public static boolean isActive() {
		return activeTicksRemaining > 0;
	}

	public static boolean isOnCooldown() {
		return cooldownTicksRemaining > 0;
	}

	public static int getActiveTicksRemaining() {
		return activeTicksRemaining;
	}

	public static int getCooldownTicksRemaining() {
		return cooldownTicksRemaining;
	}

	/**
	 * @return true when the ability was activated, false when it is already active or recharging
	 */
	public static boolean tryActivate() {
		if (isActive() || cooldownTicksRemaining > 0) {
			return false;
		}
		activeTicksRemaining = AbilityConfig.GREEN_HAND_DURATION_TICKS;
		cooldownTicksRemaining = AbilityConfig.GREEN_HAND_COOLDOWN_TICKS;
		activeElapsedTicks = 0;
		return true;
	}

	/**
	 * ARGB tint applied to the white arm texture. RGB is always #0AEFB7; alpha fades in/out and breathes slightly.
	 */
	public static int getArgbTint() {
		if (!isActive()) {
			return 0;
		}
		float fadeIn = Mth.clamp((activeElapsedTicks + 1.0F) / AbilityConfig.GREEN_HAND_FADE_IN_TICKS, 0.0F, 1.0F);
		float fadeOut = Mth.clamp((activeTicksRemaining + 1.0F) / AbilityConfig.GREEN_HAND_FADE_OUT_TICKS, 0.0F, 1.0F);
		float pulse = 1.0F + 0.08F * Mth.sin(activeElapsedTicks * 0.3F);
		float alpha = Mth.clamp(AbilityConfig.GREEN_HAND_BASE_ALPHA * Math.min(fadeIn, fadeOut) * pulse, 0.0F, 1.0F);
		return (Math.round(alpha * 255.0F) << 24) | AbilityConfig.GREEN_HAND_COLOR;
	}
}
