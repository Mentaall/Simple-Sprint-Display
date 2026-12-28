package com.sprintdisplay;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public class SprintDisplayClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Config.load();
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath("sprintdisplay", "hud"), HudRenderer::renderHud);
	}
}
