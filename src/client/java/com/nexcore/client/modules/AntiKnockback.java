package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

public class AntiKnockback extends Module {

	public AntiKnockback() {
		super("AntiKnockback", NexUICategory.COMBAT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.antiKnockback = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.antiKnockback = false;
	}
}
