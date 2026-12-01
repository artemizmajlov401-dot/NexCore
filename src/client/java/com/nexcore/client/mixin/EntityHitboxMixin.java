package com.nexcore.client.mixin;

import com.nexcore.client.NexCoreState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hitboxes: увеличивает хитбокс всех сущностей, кроме самого игрока.
 * makeBoundingBox вызывается каждый тик, поэтому размер пересчитывается
 * из актуальных dimensions() и сам возвращается в норму при выключении.
 */
@Mixin(Entity.class)
public abstract class EntityHitboxMixin {

	private static final float SCALE = 1.5f;

	@Inject(method = "makeBoundingBox(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/AABB;",
			at = @At("HEAD"), cancellable = true)
	private void nexcore$growBoundingBox(Vec3 pos, CallbackInfoReturnable<AABB> cir) {
		Entity self = (Entity) (Object) this;
		if (!NexCoreState.hitboxes || self == Minecraft.getInstance().player) {
			return;
		}
		cir.setReturnValue(self.getDimensions(self.getPose()).scale(SCALE).makeBoundingBox(pos));
	}

	@Inject(method = "getPickRadius", at = @At("HEAD"), cancellable = true)
	private void nexcore$widenPickRadius(CallbackInfoReturnable<Float> cir) {
		Entity self = (Entity) (Object) this;
		if (NexCoreState.hitboxes && self != Minecraft.getInstance().player) {
			cir.setReturnValue(3.0f);
		}
	}
}
