package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.SwingAnimation;

/**
 * KillAura: бьёт ближайшую живую сущность в радиусе 4 блоков каждые 4 тика.
 */
public class KillAura extends Module {
	private static final double RANGE = 4.0;
	private int cooldown;

	public KillAura() {
		super("KillAura", NexUICategory.COMBAT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || mc.gameMode == null) {
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		Entity target = CombatTarget.closest(mc, player, RANGE);
		if (target == null) {
			return;
		}
		mc.gameMode.attack(player, target);
		player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
		cooldown = 4;
	}

	@Override
	protected void onDisable() {
		cooldown = 0;
	}
}
