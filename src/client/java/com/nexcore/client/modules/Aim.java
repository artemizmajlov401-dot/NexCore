package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Aim: камера плавно доворачивается к ближайшему врагу.
 *
 * Поворот не «щёлкает» на целевой угол, а за каждый тик проходит только часть
 * расстояния (и не больше MAX_STEP градусов) — отсюда плавность. Углы считаются
 * так же, как их хранит игра: yaw от -180 до 180, pitch вниз отрицательный.
 */
public class Aim extends Module {

	private static final double RANGE = 6.0;
	/** Доля угла, проходимая за тик: 0.25 = примерно 4 тика на разворот. */
	private static final float SMOOTH = 0.25F;
	/** Потолок шага в градусах за тик — не даёт «телепортировать» взгляд при резком развороте. */
	private static final float MAX_STEP = 12.0F;

	public Aim() {
		super("Aim", NexUICategory.COMBAT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.aim = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.aim = false;
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null) {
			return;
		}
		Entity target = CombatTarget.closest(mc, player, RANGE);
		if (target == null) {
			return;
		}

		Vec3 eye = player.getEyePosition();
		// Целься в середину модели, а не в ноги.
		Vec3 look = target.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false))
				.add(0.0, target.getBbHeight() * 0.5, 0.0);
		double dx = look.x - eye.x;
		double dy = look.y - eye.y;
		double dz = look.z - eye.z;
		double horizontal = Math.sqrt(dx * dx + dz * dz);

		float desiredYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float desiredPitch = (float) (-Math.toDegrees(Math.atan2(dy, horizontal)));

		float step = Math.max(MAX_STEP, Math.abs(Mth.wrapDegrees(desiredYaw - player.getYRot())) * SMOOTH);
		player.setYRot(Mth.approachDegrees(player.getYRot(), desiredYaw, step));
		float vPitch = Math.max(MAX_STEP, Math.abs(Mth.wrapDegrees(desiredPitch - player.getXRot())) * SMOOTH);
		player.setXRot(Mth.clamp(Mth.approachDegrees(player.getXRot(), desiredPitch, vPitch), -90.0F, 90.0F));
	}
}
