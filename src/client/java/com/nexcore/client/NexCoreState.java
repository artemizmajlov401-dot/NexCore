package com.nexcore.client;

public final class NexCoreState {
	// Render
	public static volatile boolean esp;
	public static volatile boolean hitboxes;
	public static volatile boolean chunkBorders;
	public static volatile boolean itemEsp;
	public static volatile boolean targetHud;
	public static volatile boolean nameTags;

	// World
	public static volatile boolean xray;
	public static volatile boolean weather;

	// Movement
	public static volatile boolean noClip;
	public static volatile boolean entitySpeed;

	// Combat
	public static volatile boolean killAura;
	public static volatile boolean criticals;
	public static volatile boolean antiKnockback;
	public static volatile boolean godMode;
	public static volatile boolean aim;

	// Misc
	public static volatile boolean fullbright;
	public static volatile boolean timer;
	public static volatile float timerSpeed = 1.0F;

	/** До какого момента (System.currentTimeMillis) в HUD висит предупреждение пасхалки. */
	public static volatile long scaredUntil;

	// Настройки HUD
	public static volatile int hudColorIndex;
	public static volatile boolean hudCoords = true;
	public static volatile boolean hudPerf = true;
	public static volatile boolean hudLogo = true;
	public static volatile boolean hudModules = true;

	// CustomSky
	public static volatile int customSkyIndex;

	// Rules
	public static volatile boolean rulesAccepted = false;
	public static volatile int rulesAcceptedVersion = 0;

	private NexCoreState() {}
}
