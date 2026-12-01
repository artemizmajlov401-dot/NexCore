package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;

/**
 * X-Ray: прячет бесполезный камень, землю и дерево, оставляет руду и построки.
 *
 * Работает только миксином на Block.shouldRenderFace — меняется исключительно
 * отрисовка грани. Коллизия, свет и физика не трогаются, поэтому блоки остаются
 * твёрдыми и чанки не «ломаются». Пересборку геометрии не запускаем: новые чанки
 * подстраиваются сами при загрузке, а принудительный rebuild давал лаги.
 */
public class XRay extends Module {

	public XRay() {
		super("XRay", NexUICategory.WORLD, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.xray = true;
	}

	@Override
	protected void onDisable() {
		NexCoreState.xray = false;
	}
}
