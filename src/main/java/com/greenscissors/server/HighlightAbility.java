package com.greenscissors.server;

import com.greenscissors.AbilityConfig;
import com.greenscissors.network.HighlightResultPayload;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;

/**
 * Server-side mob highlighting. Cooldowns live for the lifetime of the server process and are measured in world ticks,
 * so they automatically pause with singleplayer and cannot be skipped by rejoining.
 */
public final class HighlightAbility {
	private static final Map<UUID, Long> READY_AT_TICK = new HashMap<>();

	private HighlightAbility() {
	}

	public static void handleRequest(ServerPlayer player, MinecraftServer server) {
		long now = server.overworld().getGameTime();
		long readyAt = READY_AT_TICK.getOrDefault(player.getUUID(), 0L);

		if (now < readyAt) {
			int remaining = (int) Math.min(Integer.MAX_VALUE, readyAt - now);
			sendResult(player, new HighlightResultPayload(HighlightResultPayload.Result.ON_COOLDOWN, 0, remaining));
			return;
		}

		double radiusSquared = AbilityConfig.highlightRadiusSquared();
		List<Mob> mobs = player.level().getEntitiesOfClass(
			Mob.class,
			player.getBoundingBox().inflate(AbilityConfig.HIGHLIGHT_RADIUS),
			mob -> mob.isAlive() && mob.distanceToSqr(player) <= radiusSquared
		);

		int highlighted = 0;
		for (Mob mob : mobs) {
			// A fresh instance is required for every mob because the effect ticks down independently per entity.
			MobEffectInstance glowing = new MobEffectInstance(
				MobEffects.GLOWING,
				AbilityConfig.HIGHLIGHT_DURATION_TICKS,
				0,
				false,
				false,
				false
			);
			if (mob.addEffect(glowing)) {
				highlighted++;
			}
		}

		if (highlighted == 0) {
			sendResult(player, new HighlightResultPayload(HighlightResultPayload.Result.NO_MOBS, 0, 0));
			return;
		}

		READY_AT_TICK.put(player.getUUID(), now + AbilityConfig.HIGHLIGHT_COOLDOWN_TICKS);
		player.level().playSound(
			null,
			player.getX(),
			player.getY(),
			player.getZ(),
			SoundEvents.AMETHYST_BLOCK_CHIME,
			SoundSource.PLAYERS,
			0.9F,
			1.35F
		);
		sendResult(
			player,
			new HighlightResultPayload(
				HighlightResultPayload.Result.ACTIVATED,
				highlighted,
				AbilityConfig.HIGHLIGHT_COOLDOWN_TICKS
			)
		);
	}

	private static void sendResult(ServerPlayer player, HighlightResultPayload payload) {
		if (ServerPlayNetworking.canSend(player, HighlightResultPayload.TYPE)) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	public static void clearCooldowns() {
		READY_AT_TICK.clear();
	}
}
