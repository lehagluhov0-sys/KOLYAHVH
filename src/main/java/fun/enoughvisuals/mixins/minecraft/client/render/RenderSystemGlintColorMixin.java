package fun.enoughvisuals.mixins.minecraft.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import fun.enoughvisuals.systems.modules.modules.visual.GlintColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderSystem.class, remap = false)
public abstract class RenderSystemGlintColorMixin {
    @Inject(method = "resetTextureMatrix", at = @At("TAIL"))
    private static void enough$restoreGlintColor(CallbackInfo ci) {
        GlintColor.resetActive();
    }
}
