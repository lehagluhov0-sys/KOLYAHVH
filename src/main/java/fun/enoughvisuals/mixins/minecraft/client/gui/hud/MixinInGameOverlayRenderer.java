package fun.enoughvisuals.mixins.minecraft.client.gui.hud;

import fun.enoughvisuals.systems.modules.modules.visual.LowFire;
import fun.enoughvisuals.systems.modules.modules.visual.NoRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class MixinInGameOverlayRenderer {

    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void onRenderFire(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        if (NoRender.INSTANCE != null && NoRender.INSTANCE.isEnabled() && NoRender.INSTANCE.fire.get()) {
            ci.cancel();
            return;
        }

        LowFire lowFire = LowFire.getInstance();
        if (lowFire != null && lowFire.isEnabled()) {
            matrices.push();
            matrices.translate(0.0, -lowFire.offset.get().floatValue(), 0.0);
        }
    }
    @Inject(method = "renderFireOverlay", at = @At("TAIL"))
    private static void enough$restoreLowFire(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        LowFire lowFire = LowFire.getInstance();
        if (lowFire != null && lowFire.isEnabled()) {
            matrices.pop();
        }
    }
}

