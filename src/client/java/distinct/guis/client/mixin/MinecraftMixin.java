package distinct.guis.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import distinct.guis.client.ScaleManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@ModifyExpressionValue(method = "resizeGui",
			at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;calculateScale(IZ)I"))
	private int distinctguis$screenScale(int vanilla) {
		return ScaleManager.windowScale(vanilla);
	}
}
