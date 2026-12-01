package com.nexcore.client.module;

/** Вкладки ClickGUI. */
public enum NexUICategory {
	RENDER("Render"),
	MOVEMENT("Movement"),
	COMBAT("Combat"),
	WORLD("World"),
	CREATE("Create"),
	SETTINGS("Settings");

	private final String title;

	NexUICategory(String title) {
		this.title = title;
	}

	public String getTitle() {
		return title;
	}
}
