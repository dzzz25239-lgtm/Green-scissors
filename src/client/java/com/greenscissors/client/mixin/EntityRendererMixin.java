package com.greenscissors.client.mixin;

import com.greenscissors.AbilityConfig;
import com.greenscissors.client.HighlightClientState;
import com.greenscissors.client.PlayerGlowClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies custom emerald outline colors to entity render states:
 * - locally highlighted mobs (and any mob already glowing) get the exact hand color #0AEFB7;
 * - the local player gets a dimmed emerald glow of the same hue while the glow toggle is enabled.
 * All of this is client-side, so it works on any multiplayer server.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void greenscissors$emeraldOutlines(T entity, S state, float partialTick, CallbackInfo ci) {
		if (entity instanceof Mob) {
			if (state.outlineColor != 0 || HighlightClientState.isHighlighted(entity)) {
				state.outlineColor = 0xFF000000 | AbilityConfig.GREEN_HAND_COLOR;
			}
		} else if (entity instanceof Player && entity == Minecraft.getInstance().player && PlayerGlowClientState.isEnabled()) {
			state.outlineColor = 0xFF000000 | AbilityConfig.PLAYER_GLOW_COLOR;
		}
	}
}
