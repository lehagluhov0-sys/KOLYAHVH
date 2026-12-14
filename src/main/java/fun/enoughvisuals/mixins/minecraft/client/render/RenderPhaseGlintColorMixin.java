package fun.enoughvisuals.mixins.minecraft.client.render;

import fun.enoughvisuals.systems.modules.modules.visual.GlintColor;
import net.minecraft.client.render.RenderPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPhase.class)
public abstract class RenderPhaseGlintColorMixin {
    @Inject(method = "setupGlintTexturing", at = @At("TAIL"))
    private static void enough$applyGlintColor(float scale, CallbackInfo ci) {
        GlintColor module = GlintColor.active();
        if (module != null) module.apply();
    }
}
