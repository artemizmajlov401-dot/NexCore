package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import net.minecraft.client.Minecraft;

/**
 * Weather: глушит дождь и грозу на клиенте. Уровни осадков — плавные,
 * поэтому обнуляем их каждый тик, пока модуль включён.
 */
public class Weather extends Module {

	public Weather() {
		super("Weather", NexUICategory.WORLD, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.weather = true;
		apply();
	}

	@Override
	protected void onDisable() {
		NexCoreState.weather = false;
	}

	@Override
	public void onTick() {
		apply();
	}

	private static void apply() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			return;
		}
		mc.level.setRainLevel(0.0F);
		mc.level.setThunderLevel(0.0F);
	}
}
