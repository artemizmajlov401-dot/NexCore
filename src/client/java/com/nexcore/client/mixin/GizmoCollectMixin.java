package com.nexcore.client.mixin;

import com.nexcore.client.NexCoreRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class GizmoCollectMixin {

	@Inject(method = "finalizeGizmoCollection()V", at = @At("HEAD"))
	private void nexcore$emitGizmos(CallbackInfo ci) {
		NexCoreRenderer.emit((LevelRenderer) (Object) this);
	}
}
