package com.nexcore.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/** Утилита для поиска ближайшей цели среди живых сущностей. */
public final class CombatTarget {

	private CombatTarget() {}

	public static Entity closest(Minecraft mc, LocalPlayer player, double range) {
		if (mc.level == null) return null;
		var pos = player.position();
		var box = new AABB(pos.x - range, pos.y - range, pos.z - range,
				pos.x + range, pos.y + range, pos.z + range);
		var cands = mc.level.getEntities(player, box,
				e -> e instanceof LivingEntity && e.isAlive() && !e.isInvisibleTo(player));
		Entity best = null; double bestD = range * range;
		for (Entity e : cands) {
			double d = player.distanceToSqr(e);
			if (d <= bestD) { bestD = d; best = e; }
		}
		return best;
	}
}
