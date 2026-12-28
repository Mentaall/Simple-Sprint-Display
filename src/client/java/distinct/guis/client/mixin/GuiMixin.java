package distinct.guis.client.mixin;

import distinct.guis.client.ScaleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
	@Inject(method = "setScreen", at = @At("HEAD"))
	private void distinctguis$beforeSetScreen(Screen screen, CallbackInfo ci) {
		ScaleManager.onScreenChange(Minecraft.getInstance(), screen);
	}

	@Inject(method = "setScreen", at = @At("TAIL"))
	private void distinctguis$afterSetScreen(Screen screen, CallbackInfo ci) {
		ScaleManager.afterScreenChange(Minecraft.getInstance());
	}
}
