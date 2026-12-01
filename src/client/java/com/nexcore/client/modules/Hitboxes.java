package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

/**
 * Hitboxes: зелёный контур хитбокса всех сущностей (NexCoreRenderer)
 * плюс реальное увеличение collision-бокса в EntityHitboxMixin.
 */
public class Hitboxes extends Module {

	public Hitboxes() {
		super("Hitboxes", NexUICategory.COMBAT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.hitboxes = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.hitboxes = false;
	}
}
