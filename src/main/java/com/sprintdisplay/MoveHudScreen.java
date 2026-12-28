package com.sprintdisplay;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class MoveHudScreen extends Screen {
	private static final HudText.State SAMPLE = HudText.State.TOGGLED;

	private final Screen parent;
	private boolean dragging = false;
	private double grabX;
	private double grabY;

	public MoveHudScreen(Screen parent) {
		super(Component.literal("Move Sprint Display"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("Reset Position"), b -> Config.get().resetPosition())
				.bounds(width / 2 - 105, height / 2 + 14, 100, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(width / 2 + 5, height / 2 + 14, 100, 20).build());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) return true;
		int[] box = HudRenderer.box(Config.get(), SAMPLE, width, height);
		boolean left = click.button() == InputConstants.MOUSE_BUTTON_LEFT;
		if (left && click.x() >= box[0] - 2 && click.x() <= box[0] + box[2] + 2
				&& click.y() >= box[1] - 2 && click.y() <= box[1] + box[3] + 2) {
			dragging = true;
			grabX = click.x() - box[0];
			grabY = click.y() - box[1];
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
		if (!dragging) return super.mouseDragged(click, offsetX, offsetY);
		Config c = Config.get();
		int[] box = HudRenderer.box(c, SAMPLE, width, height);
		int x = Math.max(0, Math.min((int) Math.round(click.x() - grabX), width - box[2]));
		int y = Math.max(0, Math.min((int) Math.round(click.y() - grabY), height - box[3]));
		int column = Math.max(0, Math.min(2, (x + box[2] / 2) * 3 / width));
		int row = Math.max(0, Math.min(2, (y + box[3] / 2) * 3 / height));
		c.anchor = Config.Anchor.of(column, row);
		c.offsetX = x - (width - box[2]) * column / 2;
		c.offsetY = y - (height - box[3]) * row / 2;
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent click) {
		dragging = false;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		Config c = Config.get();
		float next = c.scale + (float) Math.signum(verticalAmount) * 0.1f;
		c.scale = Math.max(0.5f, Math.min(5.0f, Math.round(next * 10) / 10f));
		return true;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0x40000000);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractRenderState(context, mouseX, mouseY, delta);
		context.centeredText(font, Component.literal("Drag the text. Scroll to resize."),
				width / 2, height / 2 - 4, 0xFFFFFFFF);
		Config c = Config.get();
		int[] box = HudRenderer.box(c, SAMPLE, width, height);
		context.fill(box[0] - 1, box[1] - 1, box[0] + box[2] + 1, box[1] + box[3] + 1, 0x40FFFFFF);
		HudRenderer.draw(context, c, SAMPLE, box[0], box[1], c.scale, 1f);
	}

	@Override
	public void onClose() {
		Config.save();
		minecraft.gui.setScreen(parent);
	}
}
