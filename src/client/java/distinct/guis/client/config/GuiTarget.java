package distinct.guis.client.config;

import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Locale;

public enum GuiTarget {
	CROSSHAIR(Category.HUD_ELEMENTS, "Crosshair", 0.5f, 0.5f, 0, 0, VanillaHudElements.CROSSHAIR),
	HOTBAR(Category.HUD_ELEMENTS, "Hotbar", 0.5f, 1f, 0, 0, VanillaHudElements.HOTBAR),
	HEALTH(Category.HUD_ELEMENTS, "Health", 0.5f, 1f, -91, -30, VanillaHudElements.HEALTH_BAR),
	ARMOR(Category.HUD_ELEMENTS, "Armor", 0.5f, 1f, -91, -40, VanillaHudElements.ARMOR_BAR),
	FOOD(Category.HUD_ELEMENTS, "Hunger", 0.5f, 1f, 91, -30, VanillaHudElements.FOOD_BAR),
	AIR(Category.HUD_ELEMENTS, "Air Bubbles", 0.5f, 1f, 91, -40, VanillaHudElements.AIR_BAR),
	MOUNT_HEALTH(Category.HUD_ELEMENTS, "Mount Health", 0.5f, 1f, 91, -30, VanillaHudElements.MOUNT_HEALTH),
	XP_BAR(Category.HUD_ELEMENTS, "Experience Bar", 0.5f, 1f, 0, -24,
			VanillaHudElements.INFO_BAR, VanillaHudElements.INFO_BAR_FOREGROUND),
	XP_LEVEL(Category.HUD_ELEMENTS, "Experience Level", 0.5f, 1f, 0, -31, VanillaHudElements.EXPERIENCE_LEVEL),
	HELD_ITEM_NAME(Category.HUD_ELEMENTS, "Held Item Name", 0.5f, 1f, 0, -50, VanillaHudElements.HELD_ITEM_TOOLTIP),
	STATUS_EFFECTS(Category.HUD_ELEMENTS, "Status Effects", 1f, 0f, 0, 0, VanillaHudElements.MOB_EFFECTS),
	SPECTATOR_MENU(Category.HUD_ELEMENTS, "Spectator Menu", 0.5f, 1f, 0, 0,
			VanillaHudElements.SPECTATOR_MENU, VanillaHudElements.SPECTATOR_TOOLTIP),

	BOSS_BAR(Category.HUD_OVERLAYS, "Boss Bars", 0.5f, 0f, 0, 0, VanillaHudElements.BOSS_BAR),
	CHAT(Category.HUD_OVERLAYS, "Chat", 0f, 1f, 0, -40, VanillaHudElements.CHAT),
	SCOREBOARD(Category.HUD_OVERLAYS, "Scoreboard", 1f, 0.5f, 0, 0, VanillaHudElements.SCOREBOARD),
	TAB_LIST(Category.HUD_OVERLAYS, "Player List (Tab)", 0.5f, 0f, 0, 10, VanillaHudElements.PLAYER_LIST),
	TITLE(Category.HUD_OVERLAYS, "Title & Subtitle", 0.5f, 0.5f, 0, 0, VanillaHudElements.TITLE_AND_SUBTITLE),
	ACTION_BAR(Category.HUD_OVERLAYS, "Action Bar", 0.5f, 1f, 0, -68, VanillaHudElements.OVERLAY_MESSAGE),
	SUBTITLES(Category.HUD_OVERLAYS, "Caption Subtitles", 1f, 1f, 0, 0, VanillaHudElements.SUBTITLES),

	SCREEN_INVENTORY(Category.SCREENS, "Inventory"),
	SCREEN_CONTAINERS(Category.SCREENS, "Chests & Containers"),
	SCREEN_PAUSE(Category.SCREENS, "Pause Menu"),
	SCREEN_TITLE(Category.SCREENS, "Title Screen"),
	SCREEN_OPTIONS(Category.SCREENS, "Options Menus"),
	SCREEN_WORLDS(Category.SCREENS, "Worlds & Servers"),
	SCREEN_CHAT(Category.SCREENS, "Chat Screen"),
	SCREEN_DEATH(Category.SCREENS, "Death Screen"),
	SCREEN_OTHER(Category.SCREENS, "All Other Screens");

	public enum Category {
		HUD_ELEMENTS("HUD: Bars & Items"),
		HUD_OVERLAYS("HUD: Overlays & Text"),
		SCREENS("Menus & Screens");

		public final String label;

		Category(String label) {
			this.label = label;
		}
	}

	public final Category category;
	public final String label;
	public final List<Identifier> hudIds;
	public final float anchorX, anchorY;
	public final int offsetX, offsetY;

	GuiTarget(Category category, String label, float anchorX, float anchorY, int offsetX, int offsetY,
			Identifier... hudIds) {
		this.category = category;
		this.label = label;
		this.hudIds = List.of(hudIds);
		this.anchorX = anchorX;
		this.anchorY = anchorY;
		this.offsetX = offsetX;
		this.offsetY = offsetY;
	}

	GuiTarget(Category category, String label) {
		this(category, label, 0, 0, 0, 0);
	}

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}
}
