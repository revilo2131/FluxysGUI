package cleanui.mixin;

import cleanui.feature.CosmeticsScreen;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The Cosmetics preview turns your model all the way round (vanilla only leans it toward the mouse). */
@Mixin(InventoryScreen.class)
abstract class InventoryScreenMixin {
	@Inject(method = "extractEntityInInventoryFollowsMouse", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;entity(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FLorg/joml/Vector3fc;Lorg/joml/Quaternionfc;Lorg/joml/Quaternionfc;IIII)V"))
	private static void cleanui$spin(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int size, float yOffset, float mouseX, float mouseY,
	                                 LivingEntity entity, CallbackInfo ci, @Local EntityRenderState state) {
		if (CosmeticsScreen.spin != 0 && state instanceof LivingEntityRenderState living) living.bodyRot += CosmeticsScreen.spin;
	}
}
