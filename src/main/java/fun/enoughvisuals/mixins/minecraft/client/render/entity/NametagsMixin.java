package fun.enoughvisuals.mixins.minecraft.client.render.entity;

import fun.enoughvisuals.systems.modules.modules.visual.Nametags;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityRenderer.class)
public abstract class NametagsMixin {
    @ModifyVariable(
            method = "renderLabelIfPresent",
            at = @At("HEAD"),
            ordinal = 0,
            argsOnly = true
    )
    private Text enough$stylePlayerNametag(Text original, EntityRenderState state) {
        Nametags module = Nametags.active();
        if (module == null || original == null || !(state instanceof PlayerEntityRenderState)) return original;

        int tint = module.colorize.get() ? module.color.get() : 0xFFFFFFFF;
        Text result = original;
        if (module.colorize.get()) {
            result = original.copy().styled(style -> style.withColor(tint));
        }
        if (module.icon.get()) {
            Text prefix = Text.literal("✦ ").styled(style -> style.withColor(module.colorize.get() ? tint : 0xFFB36BFF));
            result = prefix.copy().append(result);
        }
        return result;
    }
}
