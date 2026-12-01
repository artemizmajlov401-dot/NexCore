package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.TickRateManager;

/**
 * Timer: меняет скорость игровых тиков.
 * В однопользовательской игре тики считает встроенный сервер, поэтому крутим
 * именно его ServerTickRateManager — клиентский уровень только синхронизируется с ним.
 *
 * tickrate — это абсолютное число тиков в секунду (по умолчанию 20).
 * timerSpeed = множитель относительно 20: 0.5 → 10 тиков/сек, 2.0 → 40 тиков/сек.
 */
public class Timer extends Module {
	public static final float MIN_SPEED = 0.25F;
	public static final float MAX_SPEED = 4.0F;
	public static final float STEP = 0.25F;
	/** Ванильное значение тиков в секунду (20 FPS). */
	private static final float DEFAULT_TICKS_PER_SEC = 20.0F;

	public Timer() {
		super("Timer", NexUICategory.WORLD, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.timer = true;
		apply();
	}

	@Override
	protected void onDisable() {
		NexCoreState.timer = false;
		// Сброс на ванильную скорость при выключении.
		NexCoreState.timerSpeed = 1.0F;
		apply();
	}

	@Override
	public void onTick() {
		apply();
	}

	@Override
	public boolean hasValue() {
		return true;
	}

	@Override
	public String getValueText() {
		return String.format(java.util.Locale.ROOT, "x%.2f", NexCoreState.timerSpeed);
	}

	@Override
	public void stepUp() {
		step(true);
	}

	@Override
	public void stepDown() {
		step(false);
	}

	public static void step(boolean up) {
		float speed = NexCoreState.timerSpeed + (up ? STEP : -STEP);
		NexCoreState.timerSpeed = Math.max(MIN_SPEED, Math.min(MAX_SPEED, speed));
	}

	private static void apply() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			return;
		}
		// Абсолютное число тиков/сек = множитель * ванильная скорость.
		float rate = DEFAULT_TICKS_PER_SEC * NexCoreState.timerSpeed;

		TickRateManager manager = mc.level.tickRateManager();
		manager.setTickRate(rate);

		if (mc.hasSingleplayerServer()) {
			MinecraftServer server = mc.getSingleplayerServer();
			if (server != null) {
				server.tickRateManager().setTickRate(rate);
			}
		}
	}
}
