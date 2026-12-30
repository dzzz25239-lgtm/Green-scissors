package com.greenscissors.client.mixin;

import com.greenscissors.client.GreenHandClientState;
import com.greenscissors.client.PunchyCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla does not render the off-hand arm when it is empty, and only renders the held item when it is not empty.
 * While the emerald hand is active we additionally draw the left arm in the off-hand pose, so it stays visible
 * even when the main hand holds an item. Rendering itself is delegated to AvatarRenderer#renderLeftHand, which is
 * intercepted by AvatarRendererMixin and replaced with the translucent emerald model. Any off-hand item that was
 * present before enabling the hand is hidden while the emerald hand occupies that hand slot.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
	@Shadow
	private void renderPlayerArm(
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int light,
		float equipProgress,
		float swingProgress,
		HumanoidArm arm
	) {
		throw new AssertionError();
	}

	@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
	private void greenscissors$renderEmeraldOffHand(
		AbstractClientPlayer player,
		float partialTick,
		float pitch,
		InteractionHand hand,
		float swingProgress,
		ItemStack stack,
		float equipProgress,
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int light,
		CallbackInfo ci
	) {
		if (hand != InteractionHand.OFF_HAND || !GreenHandClientState.isEnabled()) {
			return;
		}
		// Punchy renders first-person arms itself (with our texture supplied through its API);
		// injecting an extra vanilla arm here would show two left hands at once.
		if (PunchyCompat.isLoaded()) {
			return;
		}
		if (player.isInvisible() || player.isScoping()) {
			return;
		}
		// The emerald tint is applied to the left arm; for left-handed players the left arm is the main arm
		// and is already handled by the vanilla path whenever it is visible.
		if (player.getMainArm().getOpposite() != HumanoidArm.LEFT) {
			return;
		}
		// Maps already draw a dedicated arm (one-handed map, or both arms for a two-handed map).
		if (stack.has(DataComponents.MAP_ID)) {
			return;
		}
		if (stack.isEmpty() && player.getMainHandItem().has(DataComponents.MAP_ID)) {
			return;
		}

		poseStack.pushPose();
		try {
			this.renderPlayerArm(poseStack, submitNodeCollector, light, equipProgress, swingProgress, HumanoidArm.LEFT);
		} finally {
			poseStack.popPose();
		}
		// Never draw an off-hand item on top of the emerald hand.
		if (!stack.isEmpty()) {
			ci.cancel();
		}
	}
}
