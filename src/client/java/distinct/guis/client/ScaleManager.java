package distinct.guis.client;

import com.mojang.blaze3d.platform.Window;
import distinct.guis.client.config.DistinctConfig;
import distinct.guis.client.config.GuiTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public final class ScaleManager {
	private static int screenOverride = 0;

	private ScaleManager() {}

	public static int windowScale(int vanilla) {
		if (screenOverride <= 0) {
			return vanilla;
		}
		return Math.min(screenOverride, maxScale(Minecraft.getInstance()));
	}

	public static int maxScale(int framebufferWidth, int framebufferHeight) {
		return Math.max(1, Math.min(framebufferWidth / 320, framebufferHeight / 240));
	}

	public static int vanillaScale(Minecraft mc) {
		return mc.getWindow().calculateScale(mc.options.guiScale().get(), mc.isEnforceUnicode());
	}

	public static int maxScale(Minecraft mc) {
		Window w = mc.getWindow();
		return maxScale(w.getWidth(), w.getHeight());
	}

	public static GuiTarget screenTarget(Screen screen) {
		if (screen instanceof ChatScreen) return GuiTarget.SCREEN_CHAT;
		if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) return GuiTarget.SCREEN_INVENTORY;
		if (screen instanceof AbstractContainerScreen<?>) return GuiTarget.SCREEN_CONTAINERS;
		if (screen instanceof PauseScreen) return GuiTarget.SCREEN_PAUSE;
		if (screen instanceof TitleScreen) return GuiTarget.SCREEN_TITLE;
		if (screen instanceof OptionsScreen || screen instanceof OptionsSubScreen) return GuiTarget.SCREEN_OPTIONS;
		if (screen instanceof SelectWorldScreen || screen instanceof JoinMultiplayerScreen) return GuiTarget.SCREEN_WORLDS;
		if (screen instanceof DeathScreen) return GuiTarget.SCREEN_DEATH;
		return GuiTarget.SCREEN_OTHER;
	}

	public static void onScreenChange(Minecraft mc, Screen next) {
		Window window = mc.getWindow();
		if (window == null) {
			return;
		}
		screenOverride = overrideFor(next);
		int scale = windowScale(vanillaScale(mc));
		if (scale != (int) window.getGuiScale()) {
			window.setGuiScale(scale);
		}
	}

	public static void afterScreenChange(Minecraft mc) {
		if (mc.gui != null && overrideFor(mc.gui.screen()) != screenOverride) {
			refreshCurrentScreen(mc);
		}
	}

	public static void refreshCurrentScreen(Minecraft mc) {
		screenOverride = overrideFor(mc.gui.screen());
		mc.resizeGui();
	}

	private static int overrideFor(Screen screen) {
		return screen == null ? 0 : DistinctConfig.get(screenTarget(screen));
	}

	public static float hudFactor(Minecraft mc, GuiTarget target) {
		int wanted = DistinctConfig.get(target);
		if (wanted <= 0) {
			wanted = vanillaScale(mc);
		}
		wanted = Math.min(wanted, Math.max(maxScale(mc), vanillaScale(mc)));
		double current = mc.getWindow().getGuiScale();
		return current <= 0 ? 1f : (float) (wanted / current);
	}
}
