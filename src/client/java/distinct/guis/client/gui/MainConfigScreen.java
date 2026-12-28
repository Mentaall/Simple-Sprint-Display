package distinct.guis.client.gui;

import distinct.guis.client.ScaleManager;
import distinct.guis.client.config.DistinctConfig;
import distinct.guis.client.config.GuiTarget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MainConfigScreen extends Screen {
	private final Screen parent;

	public MainConfigScreen(Screen parent) {
		super(Component.literal("Distinct GUIs"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int w = 200, x = this.width / 2 - w / 2, y = this.height / 6 + 20;
		for (GuiTarget.Category c : GuiTarget.Category.values()) {
			addRenderableWidget(Button.builder(Component.literal(c.label + "..."),
					b -> this.minecraft.gui.setScreen(new CategoryScreen(this, c)))
					.bounds(x, y, w, 20).build());
			y += 24;
		}
		y += 12;
		addRenderableWidget(Button.builder(Component.literal("Reset All to Default"), b -> {
			DistinctConfig.resetAll();
			DistinctConfig.save();
			ScaleManager.refreshCurrentScreen(this.minecraft);
		}).bounds(x, y, w, 20).build());

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
				.bounds(this.width / 2 - 100, this.height - 27, 200, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
		graphics.centeredText(this.font,
				Component.literal("Default uses your normal GUI Scale. Shift-click goes back."), this.width / 2, 28, 0xFFAAAAAA);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}
}
