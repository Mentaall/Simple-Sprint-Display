package distinct.guis.client.gui;

import distinct.guis.client.ScaleManager;
import distinct.guis.client.config.DistinctConfig;
import distinct.guis.client.config.GuiTarget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;

public class CategoryScreen extends Screen {
	private final Screen parent;
	private final GuiTarget.Category category;

	public CategoryScreen(Screen parent, GuiTarget.Category category) {
		super(Component.literal(category.label));
		this.parent = parent;
		this.category = category;
	}

	@Override
	protected void init() {
		List<GuiTarget> targets = Arrays.stream(GuiTarget.values())
				.filter(t -> t.category == category).toList();
		int colW = 150, gap = 10;
		int left = this.width / 2 - colW - gap / 2;
		int perCol = (targets.size() + 1) / 2;
		for (int i = 0; i < targets.size(); i++) {
			GuiTarget t = targets.get(i);
			int col = i / perCol, row = i % perCol;
			int x = left + col * (colW + gap);
			int y = 40 + row * 24;
			addRenderableWidget(Button.builder(label(t), b -> {
				cycle(t, this.minecraft.hasShiftDown() ? -1 : 1);
				b.setMessage(label(t));
				if (category == GuiTarget.Category.SCREENS) {
					ScaleManager.refreshCurrentScreen(this.minecraft);
				}
			}).bounds(x, y, colW, 20).build());
		}
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
				.bounds(this.width / 2 - 100, this.height - 27, 200, 20).build());
	}

	private static Component label(GuiTarget t) {
		int v = DistinctConfig.get(t);
		return Component.literal(t.label + ": " + (v == 0 ? "Default" : "GUI " + v));
	}

	private void cycle(GuiTarget t, int step) {
		int max = ScaleManager.maxScale(this.minecraft);
		int next = DistinctConfig.get(t) + step;
		if (step > 0 && next > max) {
			next = 0;
		} else if (next < 0) {
			next = max;
		}
		DistinctConfig.set(t, Math.min(next, max));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		DistinctConfig.save();
		this.minecraft.gui.setScreen(this.parent);
	}
}
