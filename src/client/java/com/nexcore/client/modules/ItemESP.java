package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

public class ItemESP extends Module {

	public ItemESP() {
		super("ItemESP", NexUICategory.RENDER, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.itemEsp = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.itemEsp = false;
	}
}
