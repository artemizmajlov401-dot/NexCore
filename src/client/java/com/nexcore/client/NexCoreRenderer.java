package com.nexcore.client;

import com.nexcore.client.modules.CombatTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class NexCoreRenderer {
	private static final int RED = 0xffff0000;
	private static final int GREEN = 0xff00ff00;
	private static final int CYAN = 0xff00ffff;
	private static final int GOLD = 0xffffff00;

	private NexCoreRenderer() {}

	/** Формат HP: "18/20" — компактно, без десятичных. */
	private static String hp(LivingEntity e) {
		float cur = e.getHealth();
		float max = e.getMaxHealth();
		return (int) cur + "/" + (int) max;
	}

	/** Цвет HP: зелёный (>50 %), жёлтый (20-50 %), красный (<20 %). */
	private static int healthColor(LivingEntity e) {
		float ratio = e.getHealth() / e.getMaxHealth();
		if (ratio > 0.5f) return 0xff00ff00;
		if (ratio > 0.2f) return 0xffffff00;
		return 0xffff0000;
	}

	public static void emit(LevelRenderer renderer) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		boolean hasGizmos = NexCoreState.esp || NexCoreState.hitboxes || NexCoreState.itemEsp
				|| NexCoreState.targetHud || NexCoreState.chunkBorders || NexCoreState.nameTags;
		if (!hasGizmos) return;

		try (Gizmos.TemporaryCollection col = renderer.collectPerFrameRenderThreadGizmos()) {
			// ESP: красные боксы на чужих живых сущностях. setAlwaysOnTop пробивает
			// глубину, поэтому контур видно даже сквозь блоки; себя не подсвечиваем.
			if (NexCoreState.esp) {
				for (Entity e : mc.level.entitiesForRendering()) {
					if (e == mc.player || e.isRemoved() || e.isInvisible()) continue;
					if (!(e instanceof LivingEntity)) continue;
					AABB bb = e.getBoundingBox().move(e.getPosition(partial).subtract(e.position()));
					Gizmos.cuboid(bb, GizmoStyle.stroke(RED)).setAlwaysOnTop();
				}
			}
			// Hitboxes: зелёный бокс = фактически увеличенная зона поражения
			// (тот же AABB, что пересчитывает EntityHitboxMixin). На себе не рисуем.
			if (NexCoreState.hitboxes) {
				for (Entity e : mc.level.entitiesForRendering()) {
					if (e == mc.player || e.isRemoved()) continue;
					AABB bb = e.getBoundingBox().move(e.getPosition(partial).subtract(e.position()));
					Gizmos.cuboid(bb, GizmoStyle.stroke(GREEN));
				}
			}
			// ItemESP
			if (NexCoreState.itemEsp) {
				for (Entity e : mc.level.entitiesForRendering()) {
					if (e.isRemoved() || !(e instanceof ItemEntity)) continue;
					AABB bb = e.getBoundingBox().move(e.getPosition(partial).subtract(e.position()));
					Gizmos.cuboid(bb, GizmoStyle.stroke(GOLD));
				}
			}
			// NameTags: имя + HP над головой. billboardTextOverMob сам следует за
			// сущностью и разворачивается к камере, поэтому подпись не «отстаёт».
			if (NexCoreState.nameTags && mc.player != null) {
				for (Entity e : mc.level.entitiesForRendering()) {
					if (e == mc.player || e.isRemoved() || !(e instanceof LivingEntity living)) continue;
					if (e.distanceToSqr(mc.player) > 64.0 * 64.0) continue;
					String tag = e.getName().getString() + "  " + hp(living);
					int color = healthColor(living);
					Gizmos.billboardTextOverMob(e, 0, tag, color, 1.0F).setAlwaysOnTop();
				}
			}
			// TargetHUD orbit
			if (NexCoreState.targetHud) {
				double angle = System.nanoTime() / 50_000_000.0;
				Entity target = CombatTarget.closest(mc, mc.player, 4.0);
				if (target != null) {
					double r = 2.0;
					double py = target.position().y + target.getDimensions(target.getPose()).height() / 2.0;
					Vec3 from = new Vec3(
							target.position().x + Math.cos(angle) * r,
							py,
							target.position().z + Math.sin(angle) * r);
					Vec3 to = new Vec3(
							target.position().x + Math.cos(angle + Math.PI) * r,
							py,
							target.position().z + Math.sin(angle + Math.PI) * r);
					Gizmos.line(from, to, 0xff00ff00);
				}
			}
			// ChunkBorders
			if (NexCoreState.chunkBorders && mc.player != null) {
				double px = mc.player.position().x;
				double pz = mc.player.position().z;
				double chunkX = Math.floor(px / 16.0) * 16.0;
				double chunkZ = Math.floor(pz / 16.0) * 16.0;
				double minY = mc.level.getMinY();
				double maxY = mc.level.getMaxY();
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						double cx = chunkX + dx * 16.0;
						double cz = chunkZ + dz * 16.0;
						AABB bb = new AABB(cx, minY, cz, cx + 16, maxY, cz + 16);
						Gizmos.cuboid(bb, GizmoStyle.stroke(CYAN));
					}
				}
			}
		}
	}
}
