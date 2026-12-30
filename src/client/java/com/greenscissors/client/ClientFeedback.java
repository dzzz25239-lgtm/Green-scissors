package com.greenscissors.client;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public final class ClientFeedback {
	public static final int ACCENT_COLOR = 0x0AEFB7;

	private ClientFeedback() {
	}

	public static Component accent(String translationKey, Object... args) {
		return Component.translatable(translationKey, args).withStyle(style -> style.withColor(ACCENT_COLOR));
	}

	public static void overlay(Component message) {
		Minecraft client = Minecraft.getInstance();
		if (client.player != null && client.gui != null) {
			client.gui.setOverlayMessage(message, false);
		}
	}

	public static String seconds(int ticks) {
		return String.format(Locale.ROOT, "%.1f", Math.max(0, ticks) / 20.0);
	}

	public static void playChime(float pitch, float volume) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, pitch, volume));
	}
}
