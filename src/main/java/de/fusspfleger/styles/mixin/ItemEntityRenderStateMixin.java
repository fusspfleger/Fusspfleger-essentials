package de.fusspfleger.styles.mixin;

import de.fusspfleger.styles.duck.FusspflegerItemState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements FusspflegerItemState {

    @Shadow
    public float bobOffset;

    @Unique
    private String fusspfleger$itemId;

    @Override
    public String fusspfleger$getItemId() {
        return this.fusspfleger$itemId;
    }

    @Override
    public void fusspfleger$setItemId(String id) {
        this.fusspfleger$itemId = id;
    }

    @Override
    public float fusspfleger$getBobOffset() {
        return this.bobOffset;
    }
}
