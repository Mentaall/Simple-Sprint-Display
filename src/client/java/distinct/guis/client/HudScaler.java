package distinct.guis.client;

import distinct.guis.DistinctGUIs;
import distinct.guis.client.config.GuiTarget;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class HudScaler {
	private HudScaler() {}

	public static void register() {
		for (GuiTarget target : GuiTarget.values()) {
			for (Identifier id : target.hudIds) {
				try {
					HudElementRegistry.replaceElement(id, original -> wrap(target, original));
				} catch (RuntimeException e) {
					DistinctGUIs.LOGGER.warn("Can't scale {} ({}): {}", target.label, id, e.getMessage());
				}
			}
		}
	}

	private static HudElement wrap(GuiTarget target, HudElement original) {
		return (graphics, deltaTracker) -> {
			float f = ScaleManager.hudFactor(Minecraft.getInstance(), target);
			if (Math.abs(f - 1f) < 0.0001f) {
				original.extractRenderState(graphics, deltaTracker);
				return;
			}
			float ax = graphics.guiWidth() * target.anchorX + target.offsetX;
			float ay = graphics.guiHeight() * target.anchorY + target.offsetY;
			var pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(ax, ay);
			pose.scale(f, f);
			pose.translate(-ax, -ay);
			try {
				original.extractRenderState(graphics, deltaTracker);
			} finally {
				pose.popMatrix();
			}
		};
	}
}
