package com.nexcore.client.modules;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.NexCoreState;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexUICategory;
import com.nexcore.client.util.ServerSide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;

/**
 * NoClip: ванильный флаг noPhysics. В 26.3 Entity#move уже содержит ветку
 * "if (noPhysics) { setPos(...); return; }", поэтому коллизии блокируются без миксина.
 * Флаг дублируется на встроенном сервере, иначе сервер возвращает игрока в стену.
 */
public class NoClip extends Module {

	public NoClip() {
		super("NoClip", NexUICategory.MOVEMENT, InputConstants.UNKNOWN.getValue());
	}

	@Override
	protected void onEnable() {
		NexCoreState.noClip = true;
		apply(true);
	}

	@Override
	protected void onDisable() {
		NexCoreState.noClip = false;
		apply(false);
	}

	@Override
	public void onTick() {
		apply(true);
	}

	private static void apply(boolean on) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer client = mc.player;
		if (client == null) {
			return;
		}
		client.noPhysics = on;
		client.setNoGravity(on);
		client.getAbilities().invulnerable = on || client.isCreative() || client.isSpectator();

		ServerPlayer server = ServerSide.player(mc);
		if (server == null) {
			return;
		}
		server.noPhysics = on;
		server.setNoGravity(on);
		server.getAbilities().invulnerable = on || server.isCreative() || server.isSpectator();
	}
}
