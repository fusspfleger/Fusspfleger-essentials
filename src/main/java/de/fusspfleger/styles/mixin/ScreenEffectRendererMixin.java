package de.fusspfleger.styles.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.fusspfleger.styles.duck.ScreenEffectAccess;
import de.fusspfleger.styles.util.TotemHook;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin implements ScreenEffectAccess {

    private static final String ANIMATION =
            "renderItemActivationAnimation(Lcom/mojang/blaze3d/vertex/PoseStack;F"
                    + "Lnet/minecraft/client/renderer/SubmitNodeCollector;)V";

    @Shadow
    public abstract void displayItemActivation(ItemStack stack, RandomSource random);

    @Override
    public void fusspfleger$replay() {
        this.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING), RandomSource.create());
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void fusspfleger$capture(CallbackInfo ci) {
        TotemHook.instance = this;
    }

    @Inject(method = ANIMATION, at = @At("HEAD"))
    private void fusspfleger$scaleHead(PoseStack pose, float tickProgress, SubmitNodeCollector collector,
                                       CallbackInfo ci) {
        float s = TotemHook.scale();
        if (s != 1f) {
            pose.pushPose();
            pose.scale(s, s, 1f);
        }
    }

    @Inject(method = ANIMATION, at = @At("RETURN"))
    private void fusspfleger$scaleTail(PoseStack pose, float tickProgress, SubmitNodeCollector collector,
                                       CallbackInfo ci) {
        if (TotemHook.scale() != 1f) {
            pose.popPose();
        }
    }
}
