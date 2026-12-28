package com.sprintdisplay;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public final class HudRenderer {
	private static final int LINE_HEIGHT = 10;

	private static HudText.State lastState = HudText.State.VANILLA;
	private static float visibility = 0f;
	private static long lastFrame = 0L;

	public static void renderHud(DrawContext context, RenderTickCounter tickCounter) {
		Config c = Config.get();
		MinecraftClient client = MinecraftClient.getInstance();
		ClientPlayerEntity player = client.player;
		if (!c.enabled || player == null || isHidden(c, client, player)) {
			visibility = 0f;
			return;
		}

		boolean keyDown = client.options.sprintKey.isPressed();
		boolean active = keyDown || (c.showDoubleTap && player.isSprinting());
		if (active) {
			boolean toggleMode = client.options.getSprintToggled().getValue();
			lastState = !keyDown ? HudText.State.VANILLA : toggleMode ? HudText.State.TOGGLED : HudText.State.HELD;
		}

		long now = System.currentTimeMillis();
		float step = c.fadeMs <= 0 ? 1f : Math.min(100L, now - lastFrame) / (float) c.fadeMs;
		lastFrame = now;
		visibility = Math.max(0f, Math.min(1f, visibility + (active ? step : -step)));
		if (visibility <= 0f) return;

		int[] box = box(c, lastState, context.getScaledWindowWidth(), context.getScaledWindowHeight());
		draw(context, c, lastState, box[0], box[1], c.scale, visibility);
	}

	private static boolean isHidden(Config c, MinecraftClient client, ClientPlayerEntity player) {
		Screen screen = client.currentScreen;
		if (screen instanceof ConfigScreen || screen instanceof ColorPickerScreen || screen instanceof MoveHudScreen) return true;
		if (client.options.hudHidden) return true;
		if (c.hideInDebug && client.getDebugHud().shouldShowDebugHud()) return true;
		if (c.hideInMenus && screen != null && !(screen instanceof ChatScreen)) return true;
		if (c.hideSwimming && player.isSwimming()) return true;
		return c.hideGliding && player.isGliding();
	}

	public static int[] box(Config c, HudText.State state, int screenWidth, int screenHeight) {
		int[] size = size(c, state);
		int w = (int) Math.ceil(size[0] * c.scale);
		int h = (int) Math.ceil(size[1] * c.scale);
		int x = c.offsetX + (screenWidth - w) * c.anchor.column() / 2;
		int y = c.offsetY + (screenHeight - h) * c.anchor.row() / 2;
		x = Math.max(0, Math.min(x, screenWidth - w));
		y = Math.max(0, Math.min(y, screenHeight - h));
		return new int[] {x, y, w, h};
	}

	public static int[] size(Config c, HudText.State state) {
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		List<String> lines = HudText.lines(c, state);
		int width = 0;
		for (String line : lines) width = Math.max(width, font.getWidth(styled(c, line)));
		int height = Math.max(1, lines.size()) * LINE_HEIGHT - 1;
		return new int[] {width + c.padding * 2, height + c.padding * 2};
	}

	public static void draw(DrawContext context, Config c, HudText.State state, int x, int y, float scale, float alpha) {
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		List<String> lines = HudText.lines(c, state);
		if (lines.isEmpty()) return;
		int[] size = size(c, state);

		context.getMatrices().pushMatrix();
		context.getMatrices().translate((float) x, (float) y);
		context.getMatrices().scale(scale, scale);

		if (c.background) {
			context.fill(0, 0, size[0], size[1], Colors.fade(c.backgroundColor, alpha));
		}

		int total = 0;
		for (String line : lines) total += line.codePointCount(0, line.length());

		int textColor = Colors.fade((Colors.base(c, state) & 0xFF000000) | 0xFFFFFF, alpha);
		int outlineColor = Colors.fade(c.outlineColor, alpha);
		long now = System.currentTimeMillis();
		int index = 0;
		int lineY = c.padding;

		for (String line : lines) {
			MutableText plain = styled(c, line);
			int lineX = c.padding + (size[0] - c.padding * 2 - font.getWidth(plain)) * c.anchor.column() / 2;

			if (c.outline && (outlineColor >>> 24) >= 8) {
				for (int dx = -1; dx <= 1; dx++) {
					for (int dy = -1; dy <= 1; dy++) {
						if (dx != 0 || dy != 0) context.drawText(font, plain, lineX + dx, lineY + dy, outlineColor, false);
					}
				}
			}

			MutableText colored = styled(c, "");
			for (int i = 0; i < line.length(); ) {
				int codePoint = line.codePointAt(i);
				int rgb = Colors.rgbAt(c, state, index++, total, now);
				colored.append(Text.literal(Character.toString(codePoint)).styled(style -> style.withColor(rgb)));
				i += Character.charCount(codePoint);
			}
			if ((textColor >>> 24) >= 8) {
				context.drawText(font, colored, lineX, lineY, textColor, c.shadow && !c.outline);
			}
			lineY += LINE_HEIGHT;
		}

		context.getMatrices().popMatrix();
	}

	private static MutableText styled(Config c, String content) {
		MutableText text = Text.literal(content);
		if (c.bold) text.formatted(Formatting.BOLD);
		if (c.italic) text.formatted(Formatting.ITALIC);
		if (c.underline) text.formatted(Formatting.UNDERLINE);
		if (c.strikethrough) text.formatted(Formatting.STRIKETHROUGH);
		return text;
	}
}
