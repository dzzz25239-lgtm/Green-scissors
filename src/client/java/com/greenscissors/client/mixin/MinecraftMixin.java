package com.greenscissors.client.mixin;

import com.greenscissors.client.ClientFeedback;
import com.greenscissors.client.GreenHandClientState;
import com.greenscissors.client.OffhandGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * While the emerald hand is active, F must not swap a torch from the main hand into the off-hand.
 * Other items are still allowed in the off-hand.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Shadow
	@Final
	public Options options;

	@Inject(method = "handleKeybinds", at = @At("HEAD"))
	private void greenscissors$blockTorchOffhandSwap(CallbackInfo ci) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!GreenHandClientState.isEnabled()
			|| minecraft.player == null
			|| !OffhandGuard.isTorch(minecraft.player.getMainHandItem())) {
			return;
		}
		boolean blocked = false;
		while (this.options.keySwapOffhand.consumeClick()) {
			blocked = true;
		}
		if (blocked) {
			ClientFeedback.overlay(ClientFeedback.accent("message.greenscissors.offhand.locked"));
		}
	}
}
