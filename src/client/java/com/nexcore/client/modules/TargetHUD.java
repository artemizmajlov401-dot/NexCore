package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

/**
 * TargetHUD: орбита вокруг текущей цели. Линия рисуется в NexCoreRenderer,
 * потому что Gizmos-коллектор живёт только внутри finalizeGizmoCollection.
 */
public class TargetHUD extends Module {

	public TargetHUD() {
		super("TargetHUD", NexUICategory.COMBAT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.targetHud = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.targetHud = false;
	}
}
