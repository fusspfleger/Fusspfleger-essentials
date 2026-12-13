package de.fusspfleger.styles.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.render.Handheld;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    private static final String RENDER_ITEM =
            "renderItem(Lnet/minecraft/world/entity/LivingEntity;"
                    + "Lnet/minecraft/world/item/ItemStack;"
                    + "Lnet/minecraft/world/item/ItemDisplayContext;"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";

    @Inject(method = RENDER_ITEM, at = @At("HEAD"))
    private void fusspfleger$handHead(LivingEntity entity, ItemStack stack, ItemDisplayContext ctx,
                                      PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        Config.HandSide s = Handheld.side(stack, ctx);
        if (s == null) {
            return;
        }
        pose.pushPose();
        pose.translate(s.x / 100f * 0.5f, s.y / 100f * 0.5f, s.z / 100f * 0.5f);
        float k = s.size / 100f;
        pose.scale(k, k, k);
    }

    @Inject(method = RENDER_ITEM, at = @At("RETURN"))
    private void fusspfleger$handTail(LivingEntity entity, ItemStack stack, ItemDisplayContext ctx,
                                      PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        if (Handheld.side(stack, ctx) != null) {
            pose.popPose();
        }
    }
}
