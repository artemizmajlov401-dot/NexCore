package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Пасхалка: по клавише P в чат выходит сообщение от Riddle Hacker,
 * а в углу HUD на несколько секунд загорается красное предупреждение.
 * Модуль не переключается — он только выполняет действие.
 */
public class Scare extends Module {

	/** Сколько секунд висит надпись в HUD. */
	private static final long SCARED_MS = 3000L;

	public Scare() {
		super("Scare", NexUICategory.SETTINGS, InputConstants.KEY_P);
	}

	/** False — модуль не включается и не выключается, только срабатывает. */
	@Override
	public boolean isToggleButton() {
		return false;
	}

	/**
	 * Клавиша в базовом модуле зовёт toggle(), а он требует ключа и менял бы
	 * состояние. Для пасхалки состояние не нужно — сразу идём в onAction().
	 */
	@Override
	public void toggle() {
		onAction();
	}

	@Override
	public void onAction() {
		Minecraft mc = Minecraft.getInstance();
		NexCoreState.scaredUntil = System.currentTimeMillis() + SCARED_MS;
		if (mc.player == null) {
			return;
		}
		mc.gui.chatListener().handleSystemMessage(
				Component.literal("Ты совершил ошибку. Riddle Hacker уже в твоей системе. 🦆"), false);
		System.out.println("NexCore: [SCARE] triggered");
	}
}
