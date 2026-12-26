package pl.plut.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.Pool;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.plut.visuals.PlutVisuals;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Shadow @Final private Pool pool;

    @Inject(method = "renderWorld", at = @At("TAIL"))
    private void plut$saturation(RenderTickCounter counter, CallbackInfo ci) {
        var c = PlutVisuals.config;
        if (c == null || !c.saturationOn || c.saturation == 10) return;
        MinecraftClient client = MinecraftClient.getInstance();
        int level = Math.max(0, Math.min(20, c.saturation));
        PostEffectProcessor fx = client.getShaderLoader().loadPostEffect(
                Identifier.of("plutvisuals", "sat_" + level), DefaultFramebufferSet.MAIN_ONLY);
        if (fx != null) fx.render(client.getFramebuffer(), pool);
    }
}
