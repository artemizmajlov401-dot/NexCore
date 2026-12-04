package com.nexcore.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.nexcore.client.module.Module;
import com.nexcore.client.module.NexCoreCategory;
import com.nexcore.client.modules.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class NexCoreClient implements ClientModInitializer {
	private final List<Module> modules = new ArrayList<>();
	private static KeyMapping keyGui;

	@Override
	public void onInitializeClient() {
		modules.add(new Fly());
		modules.add(new KillAura());
		modules.add(new Criticals());
		modules.add(new GodMode());
		modules.add(new Aim());
		modules.add(new TargetHUD());
		modules.add(new NameTags());
		// AutoTotem удалён по запросу
		modules.add(new ESP());
		modules.add(new Hitboxes());
		modules.add(new ItemESP());
		modules.add(new ChunkBorders());
		modules.add(new XRay());
		modules.add(new NoClip());
		modules.add(new Speed());
		modules.add(new HighJump());
		modules.add(new Fullbright());
		modules.add(new Timer());
		modules.add(new EntitySpeed());
		modules.add(new AntiKnockback());
		modules.add(new Weather());
		// Create (CreativeItem удалён: выдача предметов не работает в выживании)
		modules.add(new EntitySpawner());
		modules.add(new FastBreak());
		// Settings — тумблеры переключают флаги HUD напрямую
		modules.add(new HudColor());
		modules.add(new Scare());
		modules.add(new HudToggle("HudCoords", () -> NexCoreState.hudCoords, v -> NexCoreState.hudCoords = v));
		modules.add(new HudToggle("HudPerf", () -> NexCoreState.hudPerf, v -> NexCoreState.hudPerf = v));
		modules.add(new HudToggle("HudLogo", () -> NexCoreState.hudLogo, v -> NexCoreState.hudLogo = v));
		modules.add(new HudToggle("HudModules", () -> NexCoreState.hudModules, v -> NexCoreState.hudModules = v));
		// Render
		modules.add(new CustomSky());
		modules.forEach(Module::init);

		// Правила: читаем принятое состояние с диска до регистрации обработчиков.
		RulesManager.load();

		keyGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.nexcore.gui", InputConstants.Type.KEYBOARD, InputConstants.KEY_LSHIFT, NexCoreCategory.get()));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (RulesManager.isPending()) {
				// Пока правила не приняты, клиентом пользоваться нельзя: блокируем и ClickGUI, и модули.
				// Держим окно в tick-хуке, а не один раз на старте: игра успевает поставить
				// TitleScreen поверх, а любой экран с shouldCloseOnEsc его случайно не закроет.
				showRulesIfNeeded(client);
				return;
			}
			if (keyGui != null && keyGui.consumeClick()) {
				client.setScreenAndShow(new NexUI(modules));
				return;
			}
			for (Module m : modules) {
				m.checkPress();
				if (m.isEnabled()) m.onTick();
			}
		});

		HudElementRegistry.addLast(
				Identifier.fromNamespaceAndPath("nexcore", "hud"),
				(g, dt) -> renderHud(g));
	}

	/**
	 * Показывает окно правил, пока текущая версия не принята.
	 * Экран пересоздаётся только если открыт другой: повторная установка каждый тик
	 * сбрасывала бы прокрутку и состояние флажка.
	 */
	private void showRulesIfNeeded(Minecraft client) {
		if (client.gui == null || client.gui.screen() instanceof RulesScreen) {
			return;
		}
		client.gui.setScreen(new RulesScreen(modules));
	}

	/** Компактное окошко в левом верхнем углу: гусь + NexCore | FPS | Ping | XYZ, ниже модули. */
	private void renderHud(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return;
		}
		renderScare(g, mc);
		if (!NexCoreState.hudLogo && !NexCoreState.hudPerf && !NexCoreState.hudCoords && !NexCoreState.hudModules) {
			return;
		}

		Font font = mc.font;
		List<String> parts = new ArrayList<>();

		if (NexCoreState.hudPerf) {
			parts.add("FPS " + mc.getFps());
			parts.add("Ping " + ping(mc) + "ms");
		}
		if (NexCoreState.hudCoords) {
			parts.add("XYZ " + (int) mc.player.getX() + " " + (int) mc.player.getY() + " " + (int) mc.player.getZ());
		}

		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < parts.size(); i++) {
			if (i > 0) {
				sb.append("  |  ");
			}
			sb.append(parts.get(i));
		}
		String line = sb.toString();

		// Цвет из настроек: пресет хранится как RGB, альфу подставляем сами.
		int hudColor = 0xff000000 | HudColor.PALETTE[NexCoreState.hudColorIndex];

		int padX = 5;
		int padY = 3;
		int x = 4 + padX;
		int y = 4 + padY;

		// Ширина строки = гусь + "NexCore" + данные
		int contentW = 0;
		if (NexCoreState.hudLogo) {
			contentW += GOOSE.length + 4 + font.width("NexCore");
		}
		if (!line.isEmpty()) {
			if (contentW > 0) {
				contentW += font.width("  |  ");
			}
			contentW += font.width(line);
		}

		int boxX = 4;
		int boxY = 4;
		int boxW = contentW + padX * 2;
		int boxH = Math.max(GOOSE.length, font.lineHeight) + padY * 2;
		// Под логотипом оставляем ровно одну строку для авторской подписи.
		String brand = "by Riddle Hacker";
		int brandY = boxY + padY + GOOSE.length + 1;
		int brandH = NexCoreState.hudLogo ? (brandY + font.lineHeight + 2) - (boxY + boxH) : 0;
		if (NexCoreState.hudLogo && font.width(brand) > boxW - padX * 2) {
			// подпись шире окна — растягиваем рамку, иначе её не уместить
			boxW = font.width(brand) + padX * 2;
		}

		g.fill(boxX, boxY, boxX + boxW, boxY + boxH + brandH, 0xb30a0605);
		g.fill(boxX, boxY, boxX + boxW, boxY + 1, hudColor);
		g.fill(boxX, boxY + boxH + brandH - 1, boxX + boxW, boxY + boxH + brandH, hudColor);
		g.fill(boxX, boxY, boxX + 1, boxY + boxH + brandH, hudColor);
		g.fill(boxX + boxW - 1, boxY, boxX + boxW, boxY + boxH + brandH, hudColor);

		int cursor = x;
		if (NexCoreState.hudLogo) {
			drawGoose(g, cursor, boxY + padY);
			cursor += GOOSE.length + 4;
			g.text(font, "NexCore", cursor, y, hudColor);
			cursor += font.width("NexCore");
		}
		if (!line.isEmpty()) {
			if (contentW > 0 && NexCoreState.hudLogo) {
				g.text(font, "|", cursor + 4, y, 0x80ffffff);
				cursor += 4 + font.width("|") + 4;
			}
			g.text(font, line, cursor, y, 0xfff2e6e0);
		}
		if (NexCoreState.hudLogo) {
			// Мелкая подпись сразу под пиксель-артом гуся: приглушённый цвет, чтобы не перетягивала внимание.
			g.text(font, brand, x, boxY + padY + GOOSE.length + 1, 0xa8e0a080);
		}

		if (NexCoreState.hudModules) {
			int my = boxY + boxH + brandH + 3;
			for (Module m : modules) {
				if (!m.isEnabled()) {
					continue;
				}
				String name = m.hasValue() ? m.getName() + " " + m.getValueText() : m.getName();
				int w = font.width(name);
				g.fill(boxX, my - 1, boxX + w + padX * 2, my + font.lineHeight + 1, 0xb30a0605);
				g.fill(boxX, my - 1, boxX + 1, my + font.lineHeight + 1, hudColor);
				g.text(font, name, boxX + padX, my, hudColor);
				my += font.lineHeight + 4;
			}
		}
	}

	/**
	 * Пасхалка: красная надпись в правом верхнем углу на несколько секунд.
	 * Мигает каждые 200 мс, чтобы выглядела как предупреждение, а не как текст HUD.
	 */
	private void renderScare(GuiGraphicsExtractor g, Minecraft mc) {
		long until = NexCoreState.scaredUntil;
		if (until <= 0) {
			return;
		}
		long now = System.currentTimeMillis();
		if (now >= until) {
			NexCoreState.scaredUntil = 0;
			return;
		}
		if ((now / 200L) % 2L == 0L) {
			return;
		}
		Font font = mc.font;
		String text = "Я СЛЕЖУ ЗА ТОБОЙ";
		int w = font.width(text);
		int x = mc.getWindow().getGuiScaledWidth() - w - 8;
		int y = 6;
		g.fill(x - 4, y - 3, x + w + 4, y + font.lineHeight + 3, 0xcc1a0000);
		g.fill(x - 4, y - 3, x + w + 4, y - 2, 0xffff2222);
		g.text(font, text, x, y, 0xffff2b2b);
	}

	/** Пиксель-арт гуся: W — тело, K — глаз, O — клюв, точка — пусто. */
	private static final String[] GOOSE = {
			".....WW.",
			"....WWWW",
			"....WKWO",
			"....WWWO",
			".WWWWWWW",
			"WWWWWWW.",
			".WWWWW..",
			"..W..W..",
	};
	private static final int GOOSE_BODY = 0xfff4f4f4;
	private static final int GOOSE_BEAK = 0xffff9a2e;
	private static final int GOOSE_EYE = 0xff14100e;

	private static void drawGoose(GuiGraphicsExtractor g, int ox, int oy) {
		for (int row = 0; row < GOOSE.length; row++) {
			String line = GOOSE[row];
			for (int col = 0; col < line.length(); col++) {
				int color = switch (line.charAt(col)) {
					case 'W' -> GOOSE_BODY;
					case 'O' -> GOOSE_BEAK;
					case 'K' -> GOOSE_EYE;
					default -> 0;
				};
				if (color != 0) {
					g.fill(ox + col, oy + row, ox + col + 1, oy + row + 1, color);
				}
			}
		}
	}

	/** Пинг собственного игрока (в одиночке обычно 0). */
	private static int ping(Minecraft mc) {
		if (mc.getConnection() == null) {
			return 0;
		}
		PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
		return info == null ? 0 : info.getLatency();
	}
}
