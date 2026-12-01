package com.nexcore.client.module;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

/**
 * Базовый модуль. Категория клавиши одна общая (NexCore),
 * а uiCategory определяет, на какой вкладке ClickGUI модуль виден.
 */
public abstract class Module {

	private final String name;
	private final NexUICategory uiCategory;
	private final int keyCode;
	private KeyMapping key;
	private boolean enabled;

	protected Module(String name, NexUICategory uiCategory, int keyCode) {
		this.name = name;
		this.uiCategory = uiCategory;
		this.keyCode = keyCode;
	}

	public void init() {
		// InputConstants.UNKNOWN (-1) — модуль без клавиши, включается только мышкой в меню.
		if (keyCode == InputConstants.UNKNOWN.getValue()) {
			return;
		}
		this.key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.nexcore." + name.toLowerCase(),
				InputConstants.Type.KEYBOARD,
				keyCode,
				NexCoreCategory.get()));
	}

	/** Дёргается раз за нажатие: consumeClick сбрасывает счётчик кликов ванили. */
	public void checkPress() {
		if (key != null && key.consumeClick()) {
			toggle();
		}
	}

	public void toggle() {
		setEnabled(!isEnabled());
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean value) {
		if (enabled == value) {
			return;
		}
		enabled = value;
		if (enabled) {
			onEnable();
		} else {
			onDisable();
		}
	}

	public String getName() {
		return name;
	}

	public NexUICategory getUICategory() {
		return uiCategory;
	}

	public String getKeyBindText() {
		return key == null ? "?" : key.getTranslatedKeyMessage().getString();
	}

	/** Модули с настраиваемым числом (Timer) показывают в GUI стрелки -/+. */
	public boolean hasValue() {
		return false;
	}

	public String getValueText() {
		return "";
	}

	public void stepUp() {}

	public void stepDown() {}

	/** Модули-действия (спавн сущности) показывают в GUI кнопку «>». */
	public boolean hasAction() {
		return false;
	}

	public void onAction() {}

	/** False — модуль не включается/выключается, а только выполняет действие (смена цвета). */
	public boolean isToggleButton() {
		return true;
	}

	protected void onEnable() {}

	protected void onDisable() {}

	public void onTick() {}
}
