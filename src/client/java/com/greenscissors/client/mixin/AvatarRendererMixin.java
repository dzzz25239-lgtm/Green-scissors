package com.greenscissors.client.mixin;

import com.greenscissors.GreenscissorsMod;
import com.greenscissors.client.GreenHandClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the first-person left arm mesh with a white-textured copy tinted #0AEFB7.
 * Tinting a white texture keeps the emerald color exact regardless of the player's skin.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
	@Unique
	private static final Identifier greenscissors$ARM_TEXTURE = GreenscissorsMod.id("textures/entity/emerald_arm.png");

	@SuppressWarnings("unchecked")
	@Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true)
	private void greenscissors$renderEmeraldLeftHand(
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int light,
		Identifier skinTexture,
		boolean showSleeve,
		CallbackInfo ci
	) {
		if (!GreenHandClientState.isEnabled()) {
			return;
		}

		// Access the inherited model through a regular remapped call instead of a Mixin @Shadow:
		// the model field/getter is declared on LivingEntityRenderer, not on AvatarRenderer itself.
		LivingEntityRenderer<?, ?, PlayerModel> renderer = (LivingEntityRenderer<?, ?, PlayerModel>) (Object) this;
		PlayerModel model = renderer.getModel();
		ModelPart leftArm = model.leftArm;
		leftArm.resetPose();
		leftArm.visible = true;
		model.leftSleeve.visible = showSleeve;
		leftArm.zRot = -0.1F;

		submitNodeCollector.submitModelPart(
			leftArm,
			poseStack,
			RenderTypes.entityTranslucentEmissive(greenscissors$ARM_TEXTURE),
			light,
			OverlayTexture.NO_OVERLAY,
			null,
			false,
			false,
			GreenHandClientState.getArgbTint(),
			null,
			0
		);
		ci.cancel();
	}
}
