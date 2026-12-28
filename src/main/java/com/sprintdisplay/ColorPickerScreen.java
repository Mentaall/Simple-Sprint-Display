package com.sprintdisplay;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.IntConsumer;

public class ColorPickerScreen extends Screen {
	private static final int SIZE = 100;
	private static final int TOP = 34;
	private static final int BAR = 14;
	private static final int[] PRESETS = {
			0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
			0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

	private final Screen parent;
	private final int original;
	private final IntConsumer setter;

	private float hue;
	private float saturation;
	private float brightness;
	private float opacity;
	private int dragging = 0;
	private EditBox hex;
	private boolean updatingHex = false;

	public ColorPickerScreen(Screen parent, String name, int color, IntConsumer setter) {
		super(Component.literal(name));
		this.parent = parent;
		this.original = color;
		this.setter = setter;
		read(color);
	}

	private void read(int argb) {
		float[] hsv = Colors.toHsv(argb);
		hue = hsv[0];
		saturation = hsv[1];
		brightness = hsv[2];
		opacity = (argb >>> 24) / 255f;
	}

	private int color() {
		return (Math.round(opacity * 255) << 24) | Colors.hsv(hue, saturation, brightness);
	}

	private int squareX() { return width / 2 - 120; }
	private int hueX() { return squareX() + SIZE + 8; }
	private int opacityX() { return hueX() + BAR + 8; }
	private int sideX() { return opacityX() + BAR + 10; }
	private int presetX() { return width / 2 - PRESETS.length * 7; }
	private int presetY() { return TOP + SIZE + 8; }

	@Override
	protected void init() {
		hex = new EditBox(font, sideX(), TOP + 40, 80, 20, Component.literal("Hex color"));
		hex.setMaxLength(9);
		writeHex();
		hex.setResponder(this::readHex);
		addRenderableWidget(hex);

		addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> {
			setter.accept(original);
			minecraft.gui.setScreen(parent);
		}).bounds(width / 2 - 155, height - 26, 150, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(width / 2 + 5, height - 26, 150, 20).build());
	}

	private void writeHex() {
		updatingHex = true;
		int argb = color();
		hex.setValue((argb >>> 24) == 255
				? String.format(Locale.ROOT, "#%06X", argb & 0xFFFFFF)
				: String.format(Locale.ROOT, "#%08X", argb));
		updatingHex = false;
	}

	private void readHex(String text) {
		if (updatingHex) return;
		String digits = text.startsWith("#") ? text.substring(1) : text;
		if (!digits.matches("[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) return;
		long parsed = Long.parseLong(digits, 16);
		if (digits.length() == 6) parsed |= 0xFF000000L;
		read((int) parsed);
		setter.accept(color());
	}

	private void changed() {
		setter.accept(color());
		writeHex();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) return true;
		boolean left = click.button() == InputConstants.MOUSE_BUTTON_LEFT;
		if (!left) return false;
		double x = click.x();
		double y = click.y();

		if (y >= TOP && y < TOP + SIZE) {
			if (x >= squareX() && x < squareX() + SIZE) dragging = 1;
			else if (x >= hueX() && x < hueX() + BAR) dragging = 2;
			else if (x >= opacityX() && x < opacityX() + BAR) dragging = 3;
			if (dragging != 0) {
				pick(x, y);
				return true;
			}
		}
		if (y >= presetY() && y < presetY() + 14) {
			int index = (int) Math.floor((x - presetX()) / 14.0);
			if (index >= 0 && index < PRESETS.length) {
				int alpha = Math.round(opacity * 255);
				read((alpha << 24) | PRESETS[index]);
				changed();
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
		if (dragging != 0) {
			pick(click.x(), click.y());
			return true;
		}
		return super.mouseDragged(click, offsetX, offsetY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent click) {
		dragging = 0;
		return super.mouseReleased(click);
	}

	private void pick(double x, double y) {
		float down = clamp((float) (y - TOP) / (SIZE - 1));
		if (dragging == 1) {
			saturation = clamp((float) (x - squareX()) / (SIZE - 1));
			brightness = 1 - down;
		} else if (dragging == 2) {
			hue = down * 0.999f;
		} else {
			opacity = 1 - down;
		}
		changed();
	}

	private static float clamp(float v) {
		return Math.max(0f, Math.min(1f, v));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractRenderState(context, mouseX, mouseY, delta);
		context.centeredText(font, title, width / 2, 14, 0xFFFFFFFF);

		for (int i = 0; i < SIZE; i++) {
			int top = 0xFF000000 | Colors.hsv(hue, i / (float) (SIZE - 1), 1f);
			context.fillGradient(squareX() + i, TOP, squareX() + i + 1, TOP + SIZE, top, 0xFF000000);
			int rainbow = 0xFF000000 | Colors.hsv(i / (float) SIZE, 1f, 1f);
			context.fill(hueX(), TOP + i, hueX() + BAR, TOP + i + 1, rainbow);
		}
		int solid = color() & 0xFFFFFF;
		context.fill(opacityX(), TOP, opacityX() + BAR, TOP + SIZE, 0xFF808080);
		context.fillGradient(opacityX(), TOP, opacityX() + BAR, TOP + SIZE, 0xFF000000 | solid, solid);

		int px = squareX() + Math.round(saturation * (SIZE - 1));
		int py = TOP + Math.round((1 - brightness) * (SIZE - 1));
		border(context, px - 3, py - 3, 7, 7, 0xFF000000);
		border(context, px - 2, py - 2, 5, 5, 0xFFFFFFFF);
		border(context, hueX() - 1, TOP + Math.round(hue * SIZE) - 1, BAR + 2, 3, 0xFFFFFFFF);
		border(context, opacityX() - 1, TOP + Math.round((1 - opacity) * (SIZE - 1)) - 1, BAR + 2, 3, 0xFFFFFFFF);

		context.text(font, Component.literal("New   Old"), sideX(), TOP, 0xFFFFFFFF);
		context.fill(sideX(), TOP + 12, sideX() + 24, TOP + 32, color());
		context.fill(sideX() + 32, TOP + 12, sideX() + 56, TOP + 32, original);
		context.text(font, Component.literal("Opacity: " + Math.round(opacity * 100) + "%"),
				sideX(), TOP + 68, 0xFFFFFFFF);

		for (int i = 0; i < PRESETS.length; i++) {
			int x = presetX() + i * 14;
			context.fill(x + 1, presetY() + 1, x + 13, presetY() + 13, 0xFF000000 | PRESETS[i]);
			border(context, x, presetY(), 14, 14, 0xFF808080);
		}

		int areaTop = presetY() + 18;
		int areaHeight = height - 30 - areaTop;
		if (areaHeight > 8) {
			Config c = Config.get();
			HudText.State state = HudText.State.values()[(int) ((System.currentTimeMillis() / 1500) % (c.showDoubleTap ? 3 : 2))];
			int[] size = HudRenderer.size(c, state);
			float scale = Math.min(c.scale, Math.min(areaHeight / (float) size[1], 300f / size[0]));
			HudRenderer.draw(context, c, state, width / 2 - Math.round(size[0] * scale / 2),
					areaTop + Math.round((areaHeight - size[1] * scale) / 2), scale, 1f);
		}
	}

	private static void border(GuiGraphicsExtractor context, int x, int y, int w, int h, int color) {
		context.fill(x, y, x + w, y + 1, color);
		context.fill(x, y + h - 1, x + w, y + h, color);
		context.fill(x, y + 1, x + 1, y + h - 1, color);
		context.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
	}

	@Override
	public void onClose() {
		Config.save();
		minecraft.gui.setScreen(parent);
	}
}
