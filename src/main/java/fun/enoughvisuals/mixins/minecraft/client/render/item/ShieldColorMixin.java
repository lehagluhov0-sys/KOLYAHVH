package fun.enoughvisuals.mixins.minecraft.client.render.item;

import com.mojang.blaze3d.systems.RenderSystem;
import fun.enoughvisuals.systems.modules.modules.visual.ShieldColor;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class ShieldColorMixin {
    @Unique private float[] enough$oldShaderColor;
    @Unique private boolean enough$shieldTintApplied;

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void enough$applyShieldTint(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                        Hand hand, float swingProgress, ItemStack stack, float equipProgress,
                                        MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                        CallbackInfo ci) {
        enough$shieldTintApplied = false;
        enough$oldShaderColor = null;
        ShieldColor module = ShieldColor.active();
        if (module == null || stack == null || !stack.isOf(Items.SHIELD)) return;

        float[] previous = RenderSystem.getShaderColor();
        enough$oldShaderColor = previous.clone();
        int rgb = module.color.get();
        float amount = module.strength.get().floatValue();
        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        RenderSystem.setShaderColor(
                previous[0] * (1.0f - amount) + r * amount,
                previous[1] * (1.0f - amount) + g * amount,
                previous[2] * (1.0f - amount) + b * amount,
                previous[3]
        );
        enough$shieldTintApplied = true;
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void enough$restoreShieldTint(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                          Hand hand, float swingProgress, ItemStack stack, float equipProgress,
                                          MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                          CallbackInfo ci) {
        if (!enough$shieldTintApplied || enough$oldShaderColor == null) return;
        RenderSystem.setShaderColor(
                enough$oldShaderColor[0], enough$oldShaderColor[1],
                enough$oldShaderColor[2], enough$oldShaderColor[3]
        );
        enough$oldShaderColor = null;
        enough$shieldTintApplied = false;
    }
}
