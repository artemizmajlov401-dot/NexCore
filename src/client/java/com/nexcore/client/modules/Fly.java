package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import com.nexcore.client.util.ServerSide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

/**
 * Fly: включает полёт на клиенте и на встроенном сервере,
 * чтобы сервер не откатывал Y-координату обратно на землю.
 */
public class Fly extends Module {
	private static final float FLY_SPEED = 0.2f;

	public Fly() {
		super("Fly", NexUICategory.MOVEMENT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		apply(Minecraft.getInstance(), true);
	}

	@Override
	protected void onDisable() {
		apply(Minecraft.getInstance(), false);
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.player.getAbilities().mayfly) {
			return;
		}
		apply(mc, true);
	}

	private static void apply(Minecraft mc, boolean on) {
		LocalPlayer client = mc.player;
		if (client == null) {
			return;
		}
		boolean vanillaFly = client.isCreative() || client.isSpectator();
		Abilities abilities = client.getAbilities();
		abilities.mayfly = on || vanillaFly;
		if (on) {
			abilities.setFlyingSpeed(FLY_SPEED);
		} else if (!vanillaFly) {
			abilities.flying = false;
		}
		client.onUpdateAbilities();

		ServerPlayer server = ServerSide.player(mc);
		if (server == null) {
			return;
		}
		boolean serverVanillaFly = server.isCreative() || server.isSpectator();
		Abilities serverAbilities = server.getAbilities();
		serverAbilities.mayfly = on || serverVanillaFly;
		if (on) {
			serverAbilities.setFlyingSpeed(FLY_SPEED);
		} else if (!serverVanillaFly) {
			serverAbilities.flying = false;
		}
		server.onUpdateAbilities();
	}
}
