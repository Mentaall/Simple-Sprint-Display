package com.sprintdisplay;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class ConfigScreen extends Screen {
	private static final String[] TABS = {"General", "Text", "Style", "Colors", "Position"};
	private static final int TOP = 50;
	private static final int ROW = 22;
	private static int tab = 0;

	private final Screen parent;
	private final List<Swatch> swatches = new ArrayList<>();
	private boolean confirmReset = false;

	private record Swatch(int x, int y, IntSupplier color) {}

	public ConfigScreen(Screen parent) {
		super(Component.literal("Sprint Display"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		Config c = Config.get();
		swatches.clear();

		for (int i = 0; i < TABS.length; i++) {
			int index = i;
			Button button = Button.builder(Component.literal(TABS[i]), b -> {
				tab = index;
				confirmReset = false;
				rebuildWidgets();
			}).bounds(width / 2 - 154 + i * 62, 24, 60, 20).build();
			button.active = tab != i;
			addRenderableWidget(button);
		}

		switch (tab) {
			case 0 -> {
				toggle(0, 0, "Enabled", () -> c.enabled, v -> c.enabled = v);
				cycle(1, 0, () -> "HUD Mode: " + c.hudMode.label, () -> c.hudMode = next(c.hudMode));
				cycle(0, 1, () -> "Letters: " + c.textCase.label, () -> c.textCase = next(c.textCase));
				slider(1, 1, 0, 1000, 50, c.fadeMs, v -> v == 0 ? "Fade: OFF" : "Fade: " + v.intValue() + " ms",
						v -> c.fadeMs = v.intValue());
				toggle(0, 2, "Hide in F3", () -> c.hideInDebug, v -> c.hideInDebug = v);
				toggle(1, 2, "Hide in Menus", () -> c.hideInMenus, v -> c.hideInMenus = v);
				toggle(0, 3, "Hide Swimming", () -> c.hideSwimming, v -> c.hideSwimming = v);
				toggle(1, 3, "Hide with Elytra", () -> c.hideGliding, v -> c.hideGliding = v);
				toggle(0, 4, "Show Double-Tap", () -> c.showDoubleTap, v -> c.showDoubleTap = v);
			}
			case 1 -> {
				field(0, c.word, v -> c.word = v);
				field(1, c.toggledWord, v -> c.toggledWord = v);
				field(2, c.heldWord, v -> c.heldWord = v);
				field(3, c.vanillaWord, v -> c.vanillaWord = v);
				field(4, c.customFormat, v -> c.customFormat = v);
			}
			case 2 -> {
				toggle(0, 0, "Shadow", () -> c.shadow, v -> c.shadow = v);
				toggle(1, 0, "Outline", () -> c.outline, v -> c.outline = v);
				toggle(0, 1, "Bold", () -> c.bold, v -> c.bold = v);
				toggle(1, 1, "Italic", () -> c.italic, v -> c.italic = v);
				toggle(0, 2, "Underline", () -> c.underline, v -> c.underline = v);
				toggle(1, 2, "Strikethrough", () -> c.strikethrough, v -> c.strikethrough = v);
				toggle(0, 3, "Background", () -> c.background, v -> c.background = v);
				slider(1, 3, 0, 10, 1, c.padding, v -> "Padding: " + v.intValue(), v -> c.padding = v.intValue());
			}
			case 3 -> {
				cycle(0, 0, () -> "Effect: " + c.colorMode.label, () -> c.colorMode = next(c.colorMode));
				slider(1, 0, 0.1, 5.0, 0.1, c.speed, v -> String.format(Locale.ROOT, "Speed: %.1fx", v),
						v -> c.speed = v.floatValue());
				toggle(0, 1, "Per-State Colors", () -> c.perStateColors, v -> c.perStateColors = v);
				color(0, 2, "Text Color", () -> c.textColor, v -> c.textColor = v);
				color(1, 2, "Second Color", () -> c.secondColor, v -> c.secondColor = v);
				color(0, 3, "Toggled Color", () -> c.toggledColor, v -> c.toggledColor = v);
				color(1, 3, "Held Color", () -> c.heldColor, v -> c.heldColor = v);
				color(0, 4, "Vanilla Color", () -> c.vanillaColor, v -> c.vanillaColor = v);
				color(1, 4, "Outline Color", () -> c.outlineColor, v -> c.outlineColor = v);
				color(0, 5, "Background Color", () -> c.backgroundColor, v -> c.backgroundColor = v);
			}
			default -> {
				button(0, 0, "Drag to Move...", () -> minecraft.gui.setScreen(new MoveHudScreen(this)));
				cycle(1, 0, () -> "Anchor: " + c.anchor.label, () -> c.snapTo(next(c.anchor)));
				slider(0, 1, 0.5, 5.0, 0.1, c.scale, v -> String.format(Locale.ROOT, "Size: %.1fx", v),
						v -> c.scale = v.floatValue());
				button(1, 1, "Reset Position", () -> {
					c.resetPosition();
					rebuildWidgets();
				});
			}
		}

		addRenderableWidget(Button.builder(Component.literal(confirmReset ? "Click Again to Reset" : "Reset All"), b -> {
			if (confirmReset) {
				Config.reset();
				confirmReset = false;
			} else {
				confirmReset = true;
			}
			rebuildWidgets();
		}).bounds(width / 2 - 155, height - 26, 150, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(width / 2 + 5, height - 26, 150, 20).build());
	}

	private int columnX(int column) {
		return width / 2 - 155 + column * 160;
	}

	private void button(int column, int row, String label, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
				.bounds(columnX(column), TOP + row * ROW, 150, 20).build());
	}

	private void cycle(int column, int row, Supplier<String> label, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
			action.run();
			b.setMessage(Component.literal(label.get()));
		}).bounds(columnX(column), TOP + row * ROW, 150, 20).build());
	}

	private void toggle(int column, int row, String name, BooleanSupplier get, Consumer<Boolean> set) {
		cycle(column, row, () -> name + ": " + (get.getAsBoolean() ? "ON" : "OFF"), () -> set.accept(!get.getAsBoolean()));
	}

	private void slider(int column, int row, double min, double max, double step, double current,
			Function<Double, String> label, Consumer<Double> set) {
		addRenderableWidget(new OptionSlider(columnX(column), TOP + row * ROW, 150, min, max, step, current, label, set));
	}

	private void color(int column, int row, String name, IntSupplier get, IntConsumer set) {
		button(column, row, name, () -> minecraft.gui.setScreen(new ColorPickerScreen(this, name, get.getAsInt(), set)));
		swatches.add(new Swatch(columnX(column) + 133, TOP + row * ROW + 4, get));
	}

	private void field(int row, String value, Consumer<String> set) {
		EditBox input = new EditBox(font, width / 2 - 55, TOP + row * ROW, 210, 20, Component.literal("Text"));
		input.setMaxLength(64);
		input.setValue(value);
		input.setResponder(set);
		addRenderableWidget(input);
	}

	private static <E extends Enum<E>> E next(E value) {
		E[] all = value.getDeclaringClass().getEnumConstants();
		return all[(value.ordinal() + 1) % all.length];
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractRenderState(context, mouseX, mouseY, delta);
		Config c = Config.get();
		context.centeredText(font, title, width / 2, 9, 0xFFFFFFFF);

		for (Swatch s : swatches) {
			context.fill(s.x() - 1, s.y() - 1, s.x() + 13, s.y() + 13, 0xFF000000);
			context.fill(s.x(), s.y(), s.x() + 12, s.y() + 12, s.color().getAsInt() | 0xFF000000);
		}

		if (tab == 1) {
			String[] names = {"Main Word", "Toggled", "Key Held", "Vanilla", "Custom"};
			for (int i = 0; i < names.length; i++) {
				context.text(font, Component.literal(names[i]), width / 2 - 155, TOP + i * ROW + 6, 0xFFFFFFFF);
			}
			context.centeredText(font, Component.literal("Custom mode: {word} {state}, and | for a new line"),
					width / 2, TOP + 5 * ROW + 4, 0xFFAAAAAA);
		}

		HudText.State state = HudText.State.values()[(int) ((System.currentTimeMillis() / 1500) % (c.showDoubleTap ? 3 : 2))];
		int areaTop = TOP + 6 * ROW + 2;
		int areaHeight = height - 30 - areaTop;
		int[] size = HudRenderer.size(c, state);
		float scale = Math.min(c.scale, Math.min(areaHeight / (float) size[1], 300f / size[0]));
		int x = width / 2 - Math.round(size[0] * scale / 2);
		int y = areaTop + Math.round((areaHeight - size[1] * scale) / 2);
		HudRenderer.draw(context, c, state, x, y, scale, 1f);
	}

	@Override
	public void onClose() {
		Config.save();
		minecraft.gui.setScreen(parent);
	}
}
