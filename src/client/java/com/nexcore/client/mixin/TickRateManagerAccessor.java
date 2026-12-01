package com.nexcore.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.TickRateManager;

/**
 * Ванильный setTickRate принудительно поднимает значение до 1.0 (Math.max),
 * поэтому замедлить игру через публичный API нельзя. Поля protected —
 * accessor даёт доступ к ним напрямую.
 */
@Mixin(TickRateManager.class)
public interface TickRateManagerAccessor {

	@Accessor("tickrate")
	void nexcore$setTickrate(float value);

	@Accessor("nanosecondsPerTick")
	void nexcore$setNanosecondsPerTick(long value);
}
