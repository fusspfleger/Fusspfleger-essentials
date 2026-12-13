package de.fusspfleger.styles.util;

import de.fusspfleger.styles.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class DropProtection {

    private DropProtection() {
    }

    public static boolean isProtected(ItemStack stack) {
        Config c = Config.get();
        return c.dropProtection
                && stack != null
                && !stack.isEmpty()
                && c.protectedItems.contains(ItemIds.idOf(stack.getItem()));
    }

    /** Swallows the drop key while a protected item is in the main hand. */
    public static void onStartTick(Minecraft mc) {
        if (mc.player == null || mc.screen != null) {
            return;
        }
        if (isProtected(mc.player.getMainHandItem())) {
            while (mc.options.keyDrop.consumeClick()) {
                // swallowed
            }
        }
    }

    /** Returns true when the inventory click must be cancelled. */
    public static boolean blocks(int containerId, int slotId, int buttonNum, ClickType clickType, Player player) {
        Config c = Config.get();
        if (!c.dropProtection && !c.inventoryLock && !c.hotbarLock) {
            return false;
        }
        AbstractContainerMenu menu = player.containerMenu;
        if (menu == null || menu.containerId != containerId) {
            return false;
        }
        if (slotId == -999) {
            return clickType == ClickType.PICKUP && isProtected(menu.getCarried());
        }
        if (slotId < 0 || slotId >= menu.slots.size()) {
            return false;
        }
        Slot slot = menu.slots.get(slotId);
        if (clickType == ClickType.THROW && isProtected(slot.getItem())) {
            return true;
        }
        if (clickType == ClickType.SWAP && c.hotbarLock && buttonNum >= 0 && buttonNum <= 8) {
            return true;
        }
        if (slot.container instanceof Inventory) {
            int i = slot.getContainerSlot();
            if (c.inventoryLock && i >= 9 && i <= 35) {
                return true;
            }
            if (c.hotbarLock && i >= 0 && i <= 8) {
                return true;
            }
        }
        return false;
    }
}
