package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * FastBreak: ускоряет копание блоков через атрибут BLOCK_BREAK_SPEED.
 * Множитель задается в GUI, по умолчанию x10.
 */
public class FastBreak extends Module {
	private static final Identifier FASTBREAK_ID = Identifier.fromNamespaceAndPath("nexcore", "fastbreak");
	public static final double MIN_MULT = 2.0;
	public static final double MAX_MULT = 100.0;
	public static final double STEP_MULT = 2.0;

	private static double multiplier = 10.0;

	public FastBreak() {
		super("FastBreak", NexUICategory.CREATE, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		apply(true);
	}

	@Override
	protected void onDisable() {
		apply(false);
	}

	@Override
	public void onTick() {
		apply(true);
	}

	@Override
	public boolean hasValue() {
		return true;
	}

	@Override
	public String getValueText() {
		return String.format(java.util.Locale.ROOT, "x%.0f", multiplier);
	}

	@Override
	public void stepUp() {
		setMultiplier(multiplier + STEP_MULT);
	}

	@Override
	public void stepDown() {
		setMultiplier(multiplier - STEP_MULT);
	}

	private void setMultiplier(double value) {
		multiplier = Math.max(MIN_MULT, Math.min(MAX_MULT, value));
		if (isEnabled()) {
			apply(true);
		}
	}

	private void apply(boolean on) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		AttributeInstance attribute = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
		if (attribute == null) {
			return;
		}
		if (on) {
			if (attribute.hasModifier(FASTBREAK_ID)) {
				attribute.removeModifier(FASTBREAK_ID);
			}
			// ADD_MULTIPLIED_TOTAL: итог = базовая скорость * multiplier
			attribute.addTransientModifier(new AttributeModifier(
					FASTBREAK_ID, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		} else {
			attribute.removeModifier(FASTBREAK_ID);
		}
	}
}
