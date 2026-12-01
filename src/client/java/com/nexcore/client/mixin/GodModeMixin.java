package com.nexcore.client.mixin;

import com.nexcore.client.NexCoreState;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * GodMode: игрок не получает урона.
 * Отсекаем урон на серверном игроке в одиночной игре — так не срабатывают ни
 * здоровье, ни отбрасывание, ни звук урона. Только на «нашем» ServerPlayer,
 * остальные мобы и игроки бьются как обычно.
 */
@Mixin(ServerPlayer.class)
public abstract class GodModeMixin {

	@Inject(method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
			at = @At("HEAD"), cancellable = true)
	private void nexcore$blockDamage(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> cir) {
		if (!NexCoreState.godMode) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !mc.hasSingleplayerServer()) {
			return;
		}
		ServerPlayer self = (ServerPlayer) (Object) this;
		if (self.getUUID().equals(mc.player.getUUID())) {
			cir.setReturnValue(false);
		}
	}
}
