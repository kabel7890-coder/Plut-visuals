package pl.plut.visuals.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.plut.visuals.PlutVisuals;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void plut$push(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                           float swing, ItemStack item, float equip, MatrixStack matrices,
                           OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        var c = PlutVisuals.config;
        if (!c.viewModelOn) return;
        float side = hand == Hand.MAIN_HAND ? 1 : -1; // lustrzanie dla drugiej ręki
        matrices.translate(c.vmX * side, c.vmY, c.vmZ);
        // obrót i skala wokół miejsca, w którym rysowana jest ręka
        matrices.translate(0.56f * side, -0.52f, -0.72f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(c.vmRotX));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(c.vmRotY * side));
        matrices.scale(c.vmScale, c.vmScale, c.vmScale);
        matrices.translate(-0.56f * side, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void plut$pop(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                          float swing, ItemStack item, float equip, MatrixStack matrices,
                          OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
