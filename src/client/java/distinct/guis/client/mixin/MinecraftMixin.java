package distinct.guis.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import distinct.guis.client.ScaleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "setScreen", at = @At("HEAD"))
	private void distinctguis$beforeSetScreen(Screen screen, CallbackInfo ci) {
		ScaleManager.onScreenChange((Minecraft) (Object) this, screen);
	}

	@Inject(method = "setScreen", at = @At("TAIL"))
	private void distinctguis$afterSetScreen(Screen screen, CallbackInfo ci) {
		ScaleManager.afterScreenChange((Minecraft) (Object) this);
	}

	@ModifyExpressionValue(method = "resizeDisplay",
			at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;calculateScale(IZ)I"))
	private int distinctguis$screenScale(int vanilla) {
		return ScaleManager.windowScale(vanilla);
	}
}
