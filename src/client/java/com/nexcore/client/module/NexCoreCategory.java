package com.nexcore.client.module;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** Общая категория биндов NexCore в ванильном списке настроек управления. */
public final class NexCoreCategory {

	private static KeyMapping.Category category;

	private NexCoreCategory() {}

	public static KeyMapping.Category get() {
		if (category == null) {
			category = KeyMapping.Category.register(
					Identifier.fromNamespaceAndPath("nexcore", "main"));
		}
		return category;
	}
}
