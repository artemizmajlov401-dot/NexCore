package com.nexcore.client.mixin;

import com.nexcore.client.NexCoreState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * X-Ray: только миксин на Block.shouldRenderFace — никакого пересборщика чанков.
 * Меняем исключительно решение «рисовать грань или нет», поэтому коллизия, свет и
 * физика остаются ванильными: блок твёрдый, но невидимый.
 *
 * Прячем породу-«шум» (камень, земля, песок, глина, дерево) и принудительно показываем
 * ценное: руды, сундуки, obsidian, спawner. Прочие блоки решает ваниль.
 *
 * Решение по каждому Block кэшируется: shouldRenderFace вызывается на каждую грань
 * каждого блока в чанке, а повторный поиск по реестру и разбор строки на таком
 * объёме как раз и дают лаги. Кэш рассчитан один раз на блок.
 */
@Mixin(Block.class)
public class BlockRenderFaceMixin {

	/** Природный «шум»: мешает смотреть сквозь мир. */
	private static final Set<String> HIDDEN = Set.of(
			"stone", "cobblestone", "granite", "diorite", "andesite",
			"deepslate", "cobbled_deepslate", "tuff", "calcite", "dripstone_block",
			"dirt", "coarse_dirt", "rooted_dirt", "grass_block", "mycelium", "podzol", "mud",
			"clay", "gravel", "sand", "red_sand", "sandstone", "red_sandstone", "terracotta",
			"netherrack", "basalt", "blackstone", "end_stone", "glowstone",
			"packed_mud", "moss_block", "moss_carpet", "big_dripleaf", "small_dripleaf",
			"grass", "tall_grass", "fern", "large_fern", "dead_bush");

	private static final Map<Block, Decision> DECISIONS = new ConcurrentHashMap<>();

	/** Что делать с гранью блока при включённом X-Ray. */
	private enum Decision {
		/** Рисовать всегда (руда, сундук, obsidian). */
		SHOW,
		/** Не рисовать вовсе (порода, земля, дерево). */
		HIDE,
		/** Отдать решение ванили (стекло, вода, построки игрока). */
		VANILLA
	}

	@Inject(method = "shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
			at = @At("HEAD"), cancellable = true)
	private static void nexcore$onShouldRenderFace(BlockState state, BlockState neighbor, net.minecraft.core.Direction direction,
			CallbackInfoReturnable<Boolean> cir) {
		if (!NexCoreState.xray) {
			return;
		}
		Block block = state.getBlock();
		Decision decision = DECISIONS.get(block);
		if (decision == null) {
			decision = classify(block);
			DECISIONS.put(block, decision);
		}
		// if/else вместо switch: enum-компиляция создаёт синтетический $SwitchMap,
		// который в mixin-классе ломает трансформацию.
		if (decision == Decision.SHOW) {
			cir.setReturnValue(true);
		} else if (decision == Decision.HIDE) {
			cir.setReturnValue(false);
		}
		// VANILLA — решение остаётся за оригинальным методом
	}

	/**
	 * Определяет судьбу блока по его идентификатору. Вызывается один раз на Block,
	 * поэтому поиск по реестру и разбор строки не попадают в горячий путь.
	 */
	private static Decision classify(Block block) {
		Identifier id = BuiltInRegistries.BLOCK.getKey(block);
		if (id == null) {
			return Decision.VANILLA;
		}
		String path = id.getPath();
		if (isValuable(path)) {
			return Decision.SHOW;
		}
		if (HIDDEN.contains(path) || isWood(path)) {
			return Decision.HIDE;
		}
		return Decision.VANILLA;
	}

	/** Всё, что стоит искать под землёй: руды, ларцы, порталы, полезная обвязка. */
	private static boolean isValuable(String path) {
		return path.contains("ore")
				|| path.contains("ancient_debris")
				|| path.contains("spawner")
				|| path.contains("chest")
				|| path.contains("barrel")
				|| path.contains("obsidian")
				|| path.contains("beacon")
				|| path.contains("anvil")
				|| path.contains("enchanting")
				|| path.contains("grindstone")
				|| path.contains("stonecutter")
				|| path.contains("brewing")
				|| path.equals("crafting_table")
				|| path.equals("respawn_anchor")
				|| path.equals("lodestone");
	}

	/** Древесина всех пород: брёвна, доски, стебли, обтёсанные варианты. */
	private static boolean isWood(String path) {
		return path.contains("_log") || path.contains("_planks") || path.contains("_stem")
				|| path.contains("_wood") || path.startsWith("stripped_") || path.equals("bamboo_block");
	}
}
