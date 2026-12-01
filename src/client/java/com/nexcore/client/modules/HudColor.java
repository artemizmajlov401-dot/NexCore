package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

/** Палитра строки HUD. Листается стрелками -/+ в окне Settings. */
public class HudColor extends Module {

	/** RGB-пресеты без альфы — альфу подставляет HUD. */
	public static final int[] PALETTE = {
			0xff5a1e, // оранжевый (по умолчанию)
			0xff4a4a, // красный
			0x4ade80, // зелёный
			0x38bdf8, // голубой
			0xa78bfa, // фиолетовый
			0xfacc15, // жёлтый
			0xe5e7eb, // белый
	};
	public static final String[] NAMES = { "Orange", "Red", "Green", "Cyan", "Purple", "Yellow", "White" };

	public HudColor() {
		super("HudColor", NexUICategory.SETTINGS, InputConstants.UNKNOWN.getValue());
	}

	/** Не тумблер: цвета не «включаются», а выбираются. */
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
		int i = NexCoreState.hudColorIndex;
		return i >= 0 && i < NAMES.length ? NAMES[i] : "?";
	}

	@Override
	public void stepUp() {
		NexCoreState.hudColorIndex = (NexCoreState.hudColorIndex + 1) % PALETTE.length;
	}

	@Override
	public void stepDown() {
		int n = PALETTE.length;
		NexCoreState.hudColorIndex = (NexCoreState.hudColorIndex - 1 + n) % n;
	}
}
