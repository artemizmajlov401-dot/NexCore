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
 * Speed: множитель скорости через ванильный атрибут MOVEMENT_SPEED.
 */
public class Speed extends Module {
	private static final Identifier WALK_ID = Identifier.fromNamespaceAndPath("nexcore", "speed_walk");
	private static final Identifier FLY_ID = Identifier.fromNamespaceAndPath("nexcore", "speed_fly");
	private static final double WALK_MULTIPLIER = 1.0;
	private static final double FLY_MULTIPLIER = 2.0;

	public Speed() {
		super("Speed", NexUICategory.MOVEMENT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		apply(true);
	}

	@Override
	protected void onDisable() {
		apply(false);
	}

	private static void apply(boolean on) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		setModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), WALK_ID, on, WALK_MULTIPLIER);
		setModifier(player.getAttribute(Attributes.FLYING_SPEED), FLY_ID, on, FLY_MULTIPLIER);
	}

	private static void setModifier(AttributeInstance attribute, Identifier id, boolean on, double amount) {
		if (attribute == null) {
			return;
		}
		if (on) {
			attribute.addTransientModifier(new AttributeModifier(
					id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		} else {
			attribute.removeModifier(id);
		}
	}
}
