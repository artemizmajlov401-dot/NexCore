package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import com.nexcore.client.util.ServerSide;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * EntitySpawner: спавнит выбранную сущность в двух блоках перед игроком.
 * Список строится из реестра типов сущностей, листается стрелками -/+,
 * спавн — кнопка «>». Создание идёт на треде встроенного сервера.
 */
public class EntitySpawner extends Module {

	private static List<Identifier> ids;
	private static int index;

	public EntitySpawner() {
		super("EntitySpawner", NexUICategory.CREATE, InputConstants.UNKNOWN.getValue());
	}

	/** Реестр к моменту открытия GUI уже готов, поэтому список строим лениво. */
	private static List<Identifier> ids() {
		if (ids == null) {
			ids = new ArrayList<>(BuiltInRegistries.ENTITY_TYPE.keySet());
			ids.sort(Comparator.comparing(Identifier::getPath));
		}
		return ids;
	}

	@Override
	public boolean hasValue() {
		return true;
	}

	/** Кнопка «>» — заспавнить выбранное. */
	@Override
	public boolean hasAction() {
		return true;
	}

	@Override
	public String getValueText() {
		return shortName(current());
	}

	@Override
	public void stepUp() {
		List<Identifier> list = ids();
		index = (index + 1) % list.size();
	}

	@Override
	public void stepDown() {
		List<Identifier> list = ids();
		index = (index - 1 + list.size()) % list.size();
	}

	@Override
	public void onAction() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !mc.hasSingleplayerServer()) {
			return;
		}
		MinecraftServer server = mc.getSingleplayerServer();
		Identifier id = current();
		if (server == null || id == null) {
			return;
		}
		double px = mc.player.getX() - Math.sin(Math.toRadians(mc.player.getYRot())) * 2.0;
		double pz = mc.player.getZ() + Math.cos(Math.toRadians(mc.player.getYRot())) * 2.0;
		double py = mc.player.getY();
		BlockPos pos = BlockPos.containing(px, py, pz);
		ServerPlayer owner = ServerSide.player(mc);

		server.executeIfPossible(() -> {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id).map(holder -> holder.value()).orElse(null);
			if (type == null) {
				return;
			}
			ServerLevel level = server.overworld();
			spawn(level, type, owner, pos);
		});
	}

	/** Вспомогательный метод с capture-безопасными дженериками. */
	private static <T extends Entity> void spawn(ServerLevel level, EntityType<T> type, ServerPlayer owner, BlockPos pos) {
		// owner нужен, чтобы моб не считался «диким» и не был сразу удалён.
		type.spawn(level, null, owner, pos, EntitySpawnReason.TRIGGERED, false, false);
	}

	private static Identifier current() {
		List<Identifier> list = ids();
		return list.isEmpty() ? null : list.get(Math.min(index, list.size() - 1));
	}

	private static String shortName(Identifier id) {
		if (id == null) {
			return "?";
		}
		String path = id.getPath().replace("_", "");
		return path.length() > 9 ? path.substring(0, 9) : path;
	}
}
