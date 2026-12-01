package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Тумблер настроек: состояние живёт не в модуле, а в переданных геттере/сеттере,
 * поэтому включение переключает реальный флаг HUD, а не флаг модуля.
 */
public class HudToggle extends Module {

	private final BooleanSupplier getter;
	private final Consumer<Boolean> setter;

	public HudToggle(String name, BooleanSupplier getter, Consumer<Boolean> setter) {
		super(name, NexUICategory.SETTINGS, InputConstants.UNKNOWN.getValue());
		this.getter = getter;
		this.setter = setter;
	}

	@Override
	public boolean isEnabled() {
		return getter.getAsBoolean();
	}

	@Override
	public void setEnabled(boolean value) {
		if (isEnabled() != value) {
			setter.accept(value);
		}
	}
}
