package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

/**
 * CustomSky: меняет цвет неба через SkyRenderState.skyColor.
 * Переключает между ванильным, красным и фиолетовым.
 */
public class CustomSky extends Module {

	/** Цвета неба: ARGB, без альфы (подставляется 0xff). */
	public static final int[] SKY_COLORS = {
			0xff000000, // ванильный (0 = сброс)
			0xffff3333, // красный
			0xff9933ff, // фиолетовый
			0xff3333ff, // синий
			0xffffcc00, // золотой
	};
	private static final String[] NAMES = { "Vanilla", "Red", "Purple", "Blue", "Gold" };

	public CustomSky() {
		super("CustomSky", NexUICategory.RENDER, InputConstants.UNKNOWN.getValue());
	}

	@Override
	public boolean isToggleButton() {
		return false;
	}

	@Override
	public boolean hasValue() {
		return true;
	}

	@Override
	public String getValueText() {
		int idx = NexCoreState.customSkyIndex;
		return idx >= 0 && idx < NAMES.length ? NAMES[idx] : "Vanilla";
	}

	@Override
	public void stepUp() {
		int next = (NexCoreState.customSkyIndex + 1) % SKY_COLORS.length;
		NexCoreState.customSkyIndex = next;
	}

	@Override
	public void stepDown() {
		int next = (NexCoreState.customSkyIndex - 1 + SKY_COLORS.length) % SKY_COLORS.length;
		NexCoreState.customSkyIndex = next;
	}

	@Override
	public void onEnable() {
		// Применяем первый цвет сразу
	}

	@Override
	public void onDisable() {
		NexCoreState.customSkyIndex = 0;
	}
}
