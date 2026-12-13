package de.fusspfleger.styles.render;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.util.ItemIds;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class Handheld {

    private Handheld() {
    }

    /** Returns the non-default settings for this item/hand or null. */
    public static Config.HandSide side(ItemStack stack, ItemDisplayContext ctx) {
        Config c = Config.get();
        if (!c.handheldOn || stack == null || stack.isEmpty()) {
            return null;
        }
        boolean left = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        boolean right = ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        if (!left && !right) {
            return null;
        }
        Config.HandEntry e = c.handheld.get(ItemIds.idOf(stack.getItem()));
        if (e == null) {
            return null;
        }
        Config.HandSide s = left ? e.left : e.right;
        return s.isDefault() ? null : s;
    }
}
