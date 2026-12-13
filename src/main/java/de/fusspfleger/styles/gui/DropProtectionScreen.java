package de.fusspfleger.styles.gui;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.util.ItemIds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class DropProtectionScreen extends BaseScreen {

    private static final int COLS = 12;
    private static final int MAX_SHOWN = 36;

    private int labelY;
    private int iconsX;
    private int iconsY;

    public DropProtectionScreen(Screen parent) {
        super("Drop Protection", parent);
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int w = 280;
        int x = this.width / 2 - w / 2;
        panelW = w + 24;
        panelH = 226;
        panelX = x - 12;
        panelY = Math.max(2, (this.height - panelH) / 2);

        int y = panelY + 26;
        toggle("Drop Protection", x, y, w, () -> c.dropProtection, v -> c.dropProtection = v);
        y += 24;
        toggle("Inventory Lock", x, y, w, () -> c.inventoryLock, v -> c.inventoryLock = v);
        y += 24;
        toggle("Hotbar Lock", x, y, w, () -> c.hotbarLock, v -> c.hotbarLock = v);
        y += 24;
        button("Add item protection", x, y, w / 2 - 2, b ->
                this.minecraft.setScreen(new ItemPickerScreen(this, id -> {
                    if (!c.protectedItems.contains(id)) {
                        c.protectedItems.add(id);
                    }
                })));
        button("Add held item", x + w / 2 + 2, y, w / 2 - 2, b -> {
            if (this.minecraft.player != null) {
                ItemStack held = this.minecraft.player.getMainHandItem();
                if (!held.isEmpty()) {
                    String id = ItemIds.idOf(held.getItem());
                    if (!c.protectedItems.contains(id)) {
                        c.protectedItems.add(id);
                        this.rebuildWidgets();
                    }
                }
            }
        });
        y += 26;
        labelY = y;
        iconsX = x;
        iconsY = y + 14;

        int shown = Math.min(c.protectedItems.size(), MAX_SHOWN);
        for (int i = 0; i < shown; i++) {
            final int idx = i;
            int ix = iconsX + (i % COLS) * 23;
            int iy = iconsY + (i / COLS) * 23;
            this.addRenderableWidget(Button.builder(Component.empty(), b -> {
                c.protectedItems.remove(idx);
                this.rebuildWidgets();
            }).bounds(ix, iy, 21, 21).build());
        }

        bottomButtons(x, w, () -> {
            Config d = new Config();
            c.dropProtection = d.dropProtection;
            c.inventoryLock = d.inventoryLock;
            c.hotbarLock = d.hotbarLock;
            c.protectedItems.clear();
        });
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Config c = Config.get();
        g.drawString(this.font,
                c.protectedItems.size() + " protected items (click an item to remove it)",
                iconsX, labelY + 2, 0xFFB8D8E8);
        int shown = Math.min(c.protectedItems.size(), MAX_SHOWN);
        for (int i = 0; i < shown; i++) {
            int ix = iconsX + (i % COLS) * 23;
            int iy = iconsY + (i / COLS) * 23;
            g.renderItem(ItemIds.stackOf(c.protectedItems.get(i)), ix + 3, iy + 3);
        }
    }
}
