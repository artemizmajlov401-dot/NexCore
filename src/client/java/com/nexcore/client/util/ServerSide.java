package com.nexcore.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Доступ к «своему» серверному игроку в однопользовательской игре. */
public final class ServerSide {

	private ServerSide() {}

	public static ServerPlayer player(Minecraft mc) {
		if (mc.player == null || !mc.hasSingleplayerServer()) {
			return null;
		}
		MinecraftServer server = mc.getSingleplayerServer();
		return server == null || server.getPlayerList() == null
				? null
				: server.getPlayerList().getPlayer(mc.player.getUUID());
	}
}
