package com.sprintdisplay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
	public enum HudMode {
		DETAILED("Detailed"), BRACKETED("Bracketed"), SIMPLE("Simple"), STATE_ONLY("State Only"),
		ARROWS("Arrows"), CHEVRON("Chevron"), DASHED("Dashed"), STACKED("Stacked"), CUSTOM("Custom");
		public final String label;
		HudMode(String label) { this.label = label; }
	}

	public enum ColorMode {
		SOLID("Solid"), GRADIENT("Gradient"), WAVE("Color Wave"), RAINBOW("Rainbow"), RAINBOW_WAVE("Rainbow Wave");
		public final String label;
		ColorMode(String label) { this.label = label; }
	}

	public enum TextCase {
		NORMAL("Normal"), UPPER("UPPER"), LOWER("lower");
		public final String label;
		TextCase(String label) { this.label = label; }
	}

	public enum Anchor {
		TOP_LEFT("Top Left"), TOP("Top"), TOP_RIGHT("Top Right"),
		LEFT("Left"), CENTER("Center"), RIGHT("Right"),
		BOTTOM_LEFT("Bottom Left"), BOTTOM("Bottom"), BOTTOM_RIGHT("Bottom Right");
		public final String label;
		Anchor(String label) { this.label = label; }
		public int column() { return ordinal() % 3; }
		public int row() { return ordinal() / 3; }
		public static Anchor of(int column, int row) { return values()[row * 3 + column]; }
	}

	public boolean enabled = true;
	public HudMode hudMode = HudMode.SIMPLE;
	public TextCase textCase = TextCase.NORMAL;
	public int fadeMs = 0;
	public boolean showDoubleTap = false;
	public boolean hideInDebug = true;
	public boolean hideInMenus = false;
	public boolean hideSwimming = false;
	public boolean hideGliding = false;

	public String word = "Sprinting";
	public String toggledWord = "Toggled";
	public String heldWord = "Key Held";
	public String vanillaWord = "Vanilla";
	public String customFormat = "{word} - {state}";

	public boolean shadow = true;
	public boolean outline = false;
	public boolean bold = false;
	public boolean italic = false;
	public boolean underline = false;
	public boolean strikethrough = false;
	public boolean background = false;
	public int padding = 2;

	public ColorMode colorMode = ColorMode.SOLID;
	public float speed = 1.0f;
	public boolean perStateColors = false;
	public int textColor = 0xFFFFFFFF;
	public int secondColor = 0xFF55FFFF;
	public int toggledColor = 0xFF55FF55;
	public int heldColor = 0xFFFFFF55;
	public int vanillaColor = 0xFFFFFFFF;
	public int outlineColor = 0xFF000000;
	public int backgroundColor = 0x80000000;

	public Anchor anchor = Anchor.TOP_LEFT;
	public int offsetX = 4;
	public int offsetY = 4;
	public float scale = 1.0f;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instance;

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("sprintdisplay.json");
	}

	public static Config get() {
		if (instance == null) load();
		return instance;
	}

	public static void load() {
		instance = null;
		try {
			if (Files.exists(path())) {
				instance = GSON.fromJson(Files.readString(path(), StandardCharsets.UTF_8), Config.class);
			}
		} catch (Exception e) {
			System.err.println("[Sprint Display] Could not read config, using defaults: " + e);
		}
		if (instance == null) instance = new Config();
		instance.sanitize();
	}

	public static void save() {
		try {
			Files.createDirectories(path().getParent());
			Files.writeString(path(), GSON.toJson(get()), StandardCharsets.UTF_8);
		} catch (Exception e) {
			System.err.println("[Sprint Display] Could not save config: " + e);
		}
	}

	public static void reset() {
		instance = new Config();
		save();
	}

	public void resetPosition() {
		anchor = Anchor.TOP_LEFT;
		offsetX = 4;
		offsetY = 4;
	}

	public void snapTo(Anchor next) {
		anchor = next;
		offsetX = next.column() == 0 ? 4 : next.column() == 2 ? -4 : 0;
		offsetY = next.row() == 0 ? 4 : next.row() == 2 ? -4 : 0;
	}

	private void sanitize() {
		if (hudMode == null) hudMode = HudMode.SIMPLE;
		if (textCase == null) textCase = TextCase.NORMAL;
		if (colorMode == null) colorMode = ColorMode.SOLID;
		if (anchor == null) anchor = Anchor.TOP_LEFT;
		if (word == null) word = "Sprinting";
		if (toggledWord == null) toggledWord = "Toggled";
		if (heldWord == null) heldWord = "Key Held";
		if (vanillaWord == null) vanillaWord = "Vanilla";
		if (customFormat == null) customFormat = "{word} - {state}";
		scale = Math.max(0.5f, Math.min(5.0f, scale));
		speed = Math.max(0.1f, Math.min(5.0f, speed));
		fadeMs = Math.max(0, Math.min(1000, fadeMs));
		padding = Math.max(0, Math.min(10, padding));
	}
}
