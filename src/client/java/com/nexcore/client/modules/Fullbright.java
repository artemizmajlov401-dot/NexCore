package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import com.nexcore.client.util.ServerSide;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Fullbright: в 26.3 gamma — это слайдер 0..1, значения выше обрезаются,
 * поэтому яркость делаем честным эффектом Night Vision (он не зависит от света).
 * Эффект вешаем на серверного игрока, иначе клиентское состояние затирается синхронизацией.
 * Gamma при этом тоже поднимаем до максимума — это дополнительный буст без эффекта для мобов.
 */
public class Fullbright extends Module {

	private double savedGamma = 0.5;

	public Fullbright() {
		super("Fullbright", NexUICategory.RENDER, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		Minecraft mc = Minecraft.getInstance();
		savedGamma = mc.options.gamma().get();
		mc.options.gamma().set(1.0);
		apply(mc);
	}

	@Override
	protected void onDisable() {
		Minecraft mc = Minecraft.getInstance();
		mc.options.gamma().set(savedGamma);
		ServerPlayer serverPlayer = ServerSide.player(mc);
		if (serverPlayer != null) {
			serverPlayer.removeEffect(MobEffects.NIGHT_VISION);
		}
		if (mc.player != null) {
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
		}
	}

	@Override
	public void onTick() {
		// После смерти/респауна/смены мира эффекты слетают — возвращаем.
		apply(Minecraft.getInstance());
	}

	private void apply(Minecraft mc) {
		ServerPlayer serverPlayer = ServerSide.player(mc);
		if (serverPlayer != null) {
			if (!serverPlayer.hasEffect(MobEffects.NIGHT_VISION)) {
				serverPlayer.addEffect(nightVision());
			}
		} else if (mc.player != null && !mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
			mc.player.addEffect(nightVision());
		}
	}

	/** Бессрочный Night Vision без частиц и без затемнения HUD. */
	private static MobEffectInstance nightVision() {
		return new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, true);
	}
}
