package com.greenscissors.client.mixin;

import com.greenscissors.client.ClientFeedback;
import com.greenscissors.client.GreenHandClientState;
import com.greenscissors.client.OffhandGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents moving torches into the player's off-hand slot through inventory screens while the
 * emerald hand is active. Non-torch items can still be placed there. Client-side, so it works on servers.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
	@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	private void greenscissors$blockTorchInOffhand(
		@Nullable Slot slot,
		int slotId,
		int mouseButton,
		ClickType clickType,
		CallbackInfo ci
	) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!GreenHandClientState.isEnabled() || minecraft.player == null) {
			return;
		}
		if (OffhandGuard.wouldPutTorchInOffhand(slot, mouseButton, clickType, minecraft.player)) {
			ci.cancel();
			ClientFeedback.overlay(ClientFeedback.accent("message.greenscissors.offhand.locked"));
		}
	}
}
