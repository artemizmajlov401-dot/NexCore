package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

public class ChunkBorders extends Module {

	public ChunkBorders() {
		super("ChunkBorders", NexUICategory.RENDER, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.chunkBorders = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.chunkBorders = false;
	}
}
