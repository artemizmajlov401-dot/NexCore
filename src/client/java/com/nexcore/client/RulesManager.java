package com.nexcore.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Хранит факт принятия правил: какая версия документа принята пользователем.
 *
 * Файл намеренно в простом key=value формате — проекту не нужны ни gson,
 * ни дополнительные зависимости ради одного числа.
 */
public final class RulesManager {

	/**
	 * Версия документа правил. Поднимите её, чтобы окно показалось заново у всех.
	 * v2 — в тексте «리더 хакер» заменён на «Riddle Hacker»: ванильный шрифт Minecraft
	 * не содержит корейских глифов, и строка выводилась квадратами/кашей.
	 */
	public static final int RULES_VERSION = 2;

	private static final String KEY = "accepted_version";

	private RulesManager() {}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexcore").resolve("rules.properties");
	}

	/** Версия правил, принятая ранее (0 — если файл отсутствует или повреждён). */
	public static int readAcceptedVersion() {
		Path path = file();
		if (!Files.isRegularFile(path)) {
			return 0;
		}
		try {
			List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
			for (String line : lines) {
				int eq = line.indexOf('=');
				if (eq <= 0) {
					continue;
				}
				if (line.substring(0, eq).trim().equals(KEY)) {
					return Integer.parseInt(line.substring(eq + 1).trim());
				}
			}
		} catch (IOException | NumberFormatException e) {
			// Повреждённый конфиг не должен мешать запуску: считаем, что правила не приняты.
			System.err.println("NexCore: failed to read rules config: " + e.getMessage());
		}
		return 0;
	}

	/** Загружает принятое состояние в NexCoreState. Вызывается один раз при инициализации клиента. */
	public static void load() {
		int accepted = readAcceptedVersion();
		NexCoreState.rulesAcceptedVersion = accepted;
		NexCoreState.rulesAccepted = accepted >= RULES_VERSION;
	}

	/** True, если текущую версию правил ещё нужно показать. */
	public static boolean isPending() {
		return NexCoreState.rulesAcceptedVersion < RULES_VERSION;
	}

	/** Сохраняет принятое состояние на диск и обновляет NexCoreState. */
	public static void saveAccepted() {
		NexCoreState.rulesAccepted = true;
		NexCoreState.rulesAcceptedVersion = RULES_VERSION;
		Path path = file();
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, KEY + "=" + RULES_VERSION + System.lineSeparator(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			// Не критично: в этой сессии правила уже приняты, при следующем запуске окно просто появится снова.
			System.err.println("NexCore: failed to save rules config: " + e.getMessage());
		}
	}
}
