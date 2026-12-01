package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

/**
 * ESP: красные боксы вокруг живых сущностей.
 * Сама отрисовка — в NexCoreRenderer, куда игра заходит сама (GizmoCollectMixin).
 */
public class ESP extends Module {

	public ESP() {
		super("ESP", NexUICategory.RENDER, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.esp = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.esp = false;
	}
}
