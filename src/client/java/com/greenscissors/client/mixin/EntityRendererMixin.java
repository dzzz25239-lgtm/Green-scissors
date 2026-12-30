package com.greenscissors.client.mixin;

import com.greenscissors.AbilityConfig;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Recolors the glowing outline of highlighted mobs to the same emerald tone as the left hand.
 * Vanilla derives the outline color from the entity's scoreboard team (white when there is none);
 * overriding the render state after extraction applies the custom color to every glowing mob.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void greenscissors$emeraldMobOutline(T entity, S state, float partialTick, CallbackInfo ci) {
		if (entity instanceof Mob && state.outlineColor != 0) {
			state.outlineColor = 0xFF000000 | AbilityConfig.GREEN_HAND_COLOR;
		}
	}
}
