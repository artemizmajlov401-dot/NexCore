package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

/**
 * NameTags: над каждой живой сущностью в поле рендера рисуется её имя и HP.
 * Использует ванильный billboardTextOverMob — бокс летает за мобом и всегда
 * смотрит на камеру, поэтому текст виден даже при прохождении сквозь него.
 */
public class NameTags extends Module {

	public NameTags() {
		super("NameTags", NexUICategory.RENDER, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.nameTags = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.nameTags = false;
	}
}
