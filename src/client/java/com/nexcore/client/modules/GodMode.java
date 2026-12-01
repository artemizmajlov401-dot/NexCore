package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

/**
 * GodMode: урон по игроку отсекает GodModeMixin на серверной стороне,
 * здесь только флаг состояния.
 */
public class GodMode extends Module {

	public GodMode() {
		super("GodMode", NexUICategory.COMBAT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.godMode = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.godMode = false;
	}
}
