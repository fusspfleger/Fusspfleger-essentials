package de.fusspfleger.styles.mixin;

import de.fusspfleger.styles.effects.Effects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void fusspfleger$onEvent(byte id, CallbackInfo ci) {
        if (id == 3) {
            Effects.onDeath((LivingEntity) (Object) this);
        } else if (id == 35) {
            Effects.onTotemPop((LivingEntity) (Object) this);
        }
    }
}
