package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

public class EntitySpeed extends Module {

	public EntitySpeed() {
		super("EntitySpeed", NexUICategory.WORLD, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.entitySpeed = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.entitySpeed = false;
	}
}
