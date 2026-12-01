package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.AABB;

/**
 * Criticals: бьёт только в фазе падения, чтобы каждый удар был критическим.
 * Машина состояний: ждём прицельную цель -> подпрыгиваем -> бьём на спуске.
 */
public class Criticals extends Module {
	private static final double RANGE = 3.6;
	private static final int AIR_TICKS_BEFORE_HIT = 3;

	private int jumpTimer;

	public Criticals() {
		super("Criticals", NexUICategory.COMBAT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || mc.gameMode == null) {
			return;
		}
		Entity target = CombatTarget.closest(mc, player, RANGE);
		if (target == null) {
			jumpTimer = 0;
			return;
		}

		if (jumpTimer == 0 && player.onGround()) {
			player.setJumping(true);
			jumpTimer = 1;
			return;
		}
		if (jumpTimer > 0) {
			if (jumpTimer == 2) {
				player.setJumping(false);
			}
			jumpTimer++;
			// Удар, когда игрок уже начал падать — тогда засчитывается крит.
			if (!player.onGround() && player.getDeltaMovement().y() < 0.0 && jumpTimer >= AIR_TICKS_BEFORE_HIT) {
				mc.gameMode.attack(player, target);
				player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
				jumpTimer = 0;
			}
		}
	}

	@Override
	protected void onEnable() {
		NexCoreState.criticals = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.criticals = false;
		jumpTimer = 0;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) {
			mc.player.setJumping(false);
		}
	}
}
