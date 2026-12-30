package com.greenscissors.client;

import com.greenscissors.GreenscissorsMod;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/**
 * Optional compatibility with the Punchy mod's public API. Punchy has its own first-person hand renderer,
 * so instead of fighting its mixins we ask it (via reflection, without a compile-time dependency) to use our
 * emerald arm texture and tint for the local player's left arm.
 */
public final class PunchyCompat {
	private static final String ARM_TEXTURE_ID = GreenscissorsMod.id("textures/entity/emerald_arm.png").toString();
	private static boolean loaded;

	private PunchyCompat() {
	}

	/**
	 * @return true when Punchy is installed and drives first-person hand rendering itself
	 */
	public static boolean isLoaded() {
		return loaded;
	}

	public static void registerIfPresent() {
		if (!FabricLoader.getInstance().isModLoaded("punchy")) {
			return;
		}

		try {
			Class<?> apiClass = Class.forName("punchy.api.PunchyApi");
			Class<?> lookClass = Class.forName("punchy.api.PunchyApi$ArmTextureLook");
			Class<?> textureClass = Class.forName("punchy.api.PunchyApi$ArmTexture");

			Method registerArmTexture = apiClass.getMethod("armTexture", String.class, lookClass);
			Method textureOf = textureClass.getMethod("of", String.class);
			Method textureSkin = textureClass.getMethod("skin");
			Method textureTint = textureClass.getMethod("tint", int.class);
			Method textureFullBright = textureClass.getMethod("fullBright", boolean.class);

			Object emeraldTexture = textureOf.invoke(null, ARM_TEXTURE_ID);
			Object emeraldReady = textureFullBright.invoke(textureTint.invoke(emeraldTexture, GreenHandClientState.getArgbTint()), true);
			Object defaultSkin = textureSkin.invoke(null);

			Object look = Proxy.newProxyInstance(
				lookClass.getClassLoader(),
				new Class<?>[]{lookClass},
				(proxy, method, args) -> {
					switch (method.getName()) {
						case "look" -> {
							if (args != null && args.length == 2) {
								Object player = args[0];
								boolean leftArm = Boolean.TRUE.equals(args[1]);
								if (leftArm && player == Minecraft.getInstance().player && GreenHandClientState.isEnabled()) {
									return emeraldReady;
								}
							}
							return defaultSkin;
						}
						case "toString" -> {
							return "greenscissors:emerald_arm_look";
						}
						case "hashCode" -> {
							return System.identityHashCode(proxy);
						}
						case "equals" -> {
							return proxy == args[0];
						}
						default -> {
							return null;
						}
					}
				}
			);

			registerArmTexture.invoke(null, "greenscissors", look);
			loaded = true;
			GreenscissorsMod.LOGGER.info("Punchy detected: registered emerald arm texture ({})", ARM_TEXTURE_ID);
		} catch (Throwable throwable) {
			GreenscissorsMod.LOGGER.warn("Could not register Punchy compatibility; vanilla hand rendering will be used", throwable);
		}
	}
}
