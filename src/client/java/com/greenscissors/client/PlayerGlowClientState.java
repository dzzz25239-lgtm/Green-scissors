package com.greenscissors.client;

/**
 * Client-side state for the subtle emerald glow around the local player.
 * Rendered entirely locally, so it works on singleplayer and on any multiplayer server.
 */
public final class PlayerGlowClientState {
	private static boolean enabled = false;

	private PlayerGlowClientState() {
	}

	/**
	 * @return the new state: true when the glow is now enabled, false when it was disabled
	 */
	public static boolean toggle() {
		enabled = !enabled;
		return enabled;
	}

	public static boolean isEnabled() {
		return enabled;
	}
}
