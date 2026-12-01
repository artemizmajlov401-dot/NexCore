package com.nexcore.client.mixin;

import com.nexcore.client.NexCoreState;
import com.nexcore.client.modules.CustomSky;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * CustomSky: перехватывает цвет неба в SkyRenderState и подменяет его.
 */
@Mixin(SkyRenderer.class)
public class CustomSkyMixin {

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void onExtractRenderState(net.minecraft.client.multiplayer.ClientLevel level, float delta,
									  net.minecraft.client.Camera camera, SkyRenderState state, CallbackInfo ci) {
		int idx = NexCoreState.customSkyIndex;
		if (idx <= 0 || idx >= CustomSky.SKY_COLORS.length) {
			return;
		}

		int color = CustomSky.SKY_COLORS[idx];
		int r = (color >> 16) & 0xFF;
		int g = (color >> 8) & 0xFF;
		int b = color & 0xFF;

		// Подменяем skyColor на кастомный
		Vector3f custom = new Vector3f(r / 255f, g / 255f, b / 255f);
		state.skyColor = custom;
	}
}
