package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import com.nexcore.client.util.ServerSide;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * HighJump: высота прыжка в 26.3 берётся из атрибута JUMP_STRENGTH
 * (getJumpPower = JUMP_STRENGTH * наклон * множитель блока + Jump Boost),
 * поэтому просто умножаем его. Правим и клиента, и серверного игрока —
 * иначе встроенный сервер откатывает «чужую» вертикальную скорость.
 */
public class HighJump extends Module {
	private static final Identifier JUMP_ID = Identifier.fromNamespaceAndPath("nexcore", "high_jump");
	public static final double MIN_BOOST = 1.0;
	public static final double MAX_BOOST = 10.0;
	public static final double STEP_BOOST = 1.0;

	private static double boost = 5.0;

	public HighJump() {
		// InputConstants.UNKNOWN — клавиши нет, включается только мышкой в меню.
		super("HighJump", NexUICategory.MOVEMENT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		apply(true);
	}

	@Override
	protected void onDisable() {
		apply(false);
	}

	/** После респауна/смены мира атрибуты слетают — держим модификатор на месте. */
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
		return String.format(java.util.Locale.ROOT, "x%.0f", boost);
	}

	@Override
	public void stepUp() {
		setBoost(boost + STEP_BOOST);
	}

	@Override
	public void stepDown() {
		setBoost(boost - STEP_BOOST);
	}

	/** Менять силу можно прямо в меню — применяем сразу, если модуль включён. */
	private void setBoost(double value) {
		boost = Math.max(MIN_BOOST, Math.min(MAX_BOOST, value));
		if (isEnabled()) {
			apply(true);
		}
	}

	private void apply(boolean on) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return;
		}
		// Клиент — для мгновенного отклика прыжка.
		setModifier(mc.player, on);
		// Сервер — чтобы высота не откатывалась.
		ServerPlayer serverPlayer = ServerSide.player(mc);
		if (serverPlayer != null) {
			setModifier(serverPlayer, on);
		}
	}

	private static void setModifier(LivingEntity entity, boolean on) {
		AttributeInstance attribute = entity.getAttribute(Attributes.JUMP_STRENGTH);
		if (attribute == null) {
			return;
		}
		if (on) {
			// addTransientModifier кидает «Modifier is already applied», если такой id уже есть,
			// а onTick дергается каждый тик — поэтому сначала проверяем и обновляем через removeModifier.
			if (attribute.hasModifier(JUMP_ID)) {
				attribute.removeModifier(JUMP_ID);
			}
			// ADD_MULTIPLIED_TOTAL: итог = базовая сила * boost.
			attribute.addTransientModifier(new AttributeModifier(
					JUMP_ID, boost - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		} else {
			attribute.removeModifier(JUMP_ID);
		}
	}
}
