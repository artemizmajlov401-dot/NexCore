package com.nexcore.client.mixin;

import com.nexcore.client.NexCoreState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * AntiKnockback: ванильный LivingEntity#knockback вызывается при любом уроне,
 * достаточно не пускать в него игрока — отбрасывания не будет.
 */
@Mixin(LivingEntity.class)
public abstract class EntityKnockbackMixin {

	@Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V",
			at = @At("HEAD"), cancellable = true)
	private void nexcore$onKnockback(double strength, double x, double z,
			net.minecraft.world.damagesource.DamageSource source, float amount, boolean fall,
			CallbackInfo ci) {
		if (!NexCoreState.antiKnockback) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		if (self == net.minecraft.client.Minecraft.getInstance().player) {
			ci.cancel();
		}
	}
}
