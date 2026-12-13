package de.fusspfleger.styles.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.fusspfleger.styles.config.Config.LootStyle;
import de.fusspfleger.styles.duck.FusspflegerItemState;
import de.fusspfleger.styles.render.Loot;
import de.fusspfleger.styles.util.ItemIds;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {

    private static final String SUBMIT =
            "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/SubmitNodeCollector;"
                    + "Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

    private static final String EXTRACT =
            "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;"
                    + "Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V";

    @Inject(method = EXTRACT, at = @At("TAIL"))
    private void fusspfleger$extract(ItemEntity entity, ItemEntityRenderState state, float partialTick,
                                     CallbackInfo ci) {
        FusspflegerItemState duck = (FusspflegerItemState) state;
        String id = ItemIds.idOf(entity.getItem().getItem());
        duck.fusspfleger$setItemId(id);
        LootStyle style = Loot.style(id);
        if (Loot.noSpin(style)) {
            // spin = age / 20 + bobOffset  ->  make it 0 so the item stops rotating
            state.ageInTicks = -20f * duck.fusspfleger$getBobOffset();
        }
    }

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void fusspfleger$submitHead(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                                        CameraRenderState camera, CallbackInfo ci) {
        String id = ((FusspflegerItemState) state).fusspfleger$getItemId();
        LootStyle style = Loot.style(id);
        float scale = Loot.scale(id);
        if (style == null && scale == 1f) {
            return;
        }
        pose.pushPose();
        if (scale != 1f) {
            pose.scale(scale, scale, scale);
        }
        if (style != null) {
            Loot.apply(pose, style);
        }
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void fusspfleger$submitTail(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                                        CameraRenderState camera, CallbackInfo ci) {
        String id = ((FusspflegerItemState) state).fusspfleger$getItemId();
        if (Loot.style(id) == null && Loot.scale(id) == 1f) {
            return;
        }
        pose.popPose();
    }
}
