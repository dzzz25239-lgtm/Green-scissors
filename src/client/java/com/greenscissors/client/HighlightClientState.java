package com.greenscissors.client;

import com.greenscissors.AbilityConfig;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * Client-side mob highlighting. Mobs are found and outlined locally for the configured duration,
 * with a local cooldown, so the ability works in singleplayer and on servers without any server-side mod.
 */
public final class HighlightClientState {
	private static final Set<Integer> highlightedMobs = new HashSet<>();
	private static int highlightTicksRemaining;
	private static int cooldownTicksRemaining;

	private HighlightClientState() {
	}

	public static void tick() {
		if (cooldownTicksRemaining > 0) {
			cooldownTicksRemaining--;
		}
		if (highlightTicksRemaining > 0) {
			highlightTicksRemaining--;
			if (highlightTicksRemaining == 0) {
				highlightedMobs.clear();
			}
		}
	}

	public static void reset() {
		highlightedMobs.clear();
		highlightTicksRemaining = 0;
		cooldownTicksRemaining = 0;
	}

	public static boolean isHighlighted(Entity entity) {
		return highlightTicksRemaining > 0 && highlightedMobs.contains(entity.getId());
	}

	public static void activate(Minecraft client) {
		if (client.player == null || client.level == null) {
			return;
		}

		if (cooldownTicksRemaining > 0) {
			ClientFeedback.overlay(
				ClientFeedback.accent(
					"message.greenscissors.highlight.cooldown",
					ClientFeedback.seconds(cooldownTicksRemaining)
				)
			);
			return;
		}

		double radiusSquared = AbilityConfig.highlightRadiusSquared();
		List<Mob> mobs = client.level.getEntitiesOfClass(
			Mob.class,
			client.player.getBoundingBox().inflate(AbilityConfig.HIGHLIGHT_RADIUS),
			mob -> mob.isAlive() && mob.distanceToSqr(client.player) <= radiusSquared
		);

		if (mobs.isEmpty()) {
			ClientFeedback.overlay(
				ClientFeedback.accent(
					"message.greenscissors.highlight.no_mobs",
					(int) AbilityConfig.HIGHLIGHT_RADIUS
				)
			);
			return;
		}

		highlightedMobs.clear();
		for (Mob mob : mobs) {
			highlightedMobs.add(mob.getId());
		}
		highlightTicksRemaining = AbilityConfig.HIGHLIGHT_DURATION_TICKS;
		cooldownTicksRemaining = AbilityConfig.HIGHLIGHT_COOLDOWN_TICKS;

		ClientFeedback.overlay(
			ClientFeedback.accent(
				"message.greenscissors.highlight.activated",
				mobs.size(),
				ClientFeedback.seconds(AbilityConfig.HIGHLIGHT_DURATION_TICKS)
			)
		);
		ClientFeedback.playChime(1.35F, 0.7F);
	}
}
