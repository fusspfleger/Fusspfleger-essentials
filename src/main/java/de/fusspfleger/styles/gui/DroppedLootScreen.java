package de.fusspfleger.styles.gui;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.config.Config.LootStyle;
import de.fusspfleger.styles.util.ItemIds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.List;

public class DroppedLootScreen extends BaseScreen {

    /** null = style for all items. */
    private String selected = null;
    private int previewX;
    private int previewY;
    private int previewW;
    private int previewH;
    private int listLabelY;

    public DroppedLootScreen(Screen parent) {
        super("Dropped Loot", parent);
    }

    private LootStyle current() {
        Config c = Config.get();
        if (selected == null) {
            return c.defaultLootStyle;
        }
        return c.itemLootStyles.getOrDefault(selected, c.defaultLootStyle);
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int colW = 170;
        int w = colW * 2 + 10;
        int x = this.width / 2 - w / 2;
        int x2 = x + colW + 10;
        panelW = w + 24;
        panelH = 232;
        panelX = x - 12;
        panelY = Math.max(2, (this.height - panelH) / 2);

        int y = panelY + 26;
        toggle("Dropped Loot", x, y, colW, () -> c.droppedLootOn, v -> c.droppedLootOn = v);
        y += 24;

        for (LootStyle s : LootStyle.values()) {
            String text = (current() == s ? "> " : "") + s.label;
            button(text, x, y, colW, b -> {
                if (selected == null) {
                    c.defaultLootStyle = s;
                } else {
                    c.itemLootStyles.put(selected, s);
                }
                this.rebuildWidgets();
            });
            y += 22;
        }
        y += 4;
        button("Item: " + (selected == null ? "All items" : shorten(ItemIds.nameOf(selected), 18)) + " >",
                x, y, colW, b -> this.minecraft.setScreen(new ItemPickerScreen(this, id -> selected = id)));

        // right column
        int ry = panelY + 26;
        previewX = x2;
        previewY = ry;
        previewW = colW;
        previewH = 56;
        ry += previewH + 6;
        button("Edit all items", x2, ry, colW, b -> {
            selected = null;
            this.rebuildWidgets();
        });
        ry += 24;
        if (selected != null) {
            button("Remove override for item", x2, ry, colW, b -> {
                c.itemLootStyles.remove(selected);
                this.rebuildWidgets();
            });
        }
        ry += 24;
        listLabelY = ry;
        ry += 12;
        List<String> ids = new ArrayList<>(c.itemLootStyles.keySet());
        for (int i = 0; i < Math.min(3, ids.size()); i++) {
            final String id = ids.get(i);
            button(shorten(ItemIds.nameOf(id), 12) + " · " + c.itemLootStyles.get(id).label.replace(" Items", ""),
                    x2, ry, colW, b -> {
                        selected = id;
                        this.rebuildWidgets();
                    });
            ry += 22;
        }

        bottomButtons(x, w, () -> {
            Config d = new Config();
            c.droppedLootOn = d.droppedLootOn;
            c.defaultLootStyle = d.defaultLootStyle;
            c.itemLootStyles.clear();
            selected = null;
        });
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Config c = Config.get();
        g.fill(previewX, previewY, previewX + previewW, previewY + previewH, 0xFF0A0F14);
        g.fill(previewX, previewY, previewX + previewW, previewY + 1, 0xFF7FC8E8);
        g.fill(previewX, previewY + previewH - 1, previewX + previewW, previewY + previewH, 0xFF7FC8E8);
        String id = selected == null ? "minecraft:totem_of_undying" : selected;
        g.renderItem(ItemIds.stackOf(id), previewX + previewW / 2 - 8, previewY + 8);
        g.drawCenteredString(this.font, net.minecraft.network.chat.Component.literal(current().label),
                previewX + previewW / 2, previewY + 32, 0xFFFFFFFF);
        g.drawCenteredString(this.font,
                net.minecraft.network.chat.Component.literal(selected == null ? "(all items)" : "(this item only)"),
                previewX + previewW / 2, previewY + 43, 0xFF9FB8C6);
        g.drawString(this.font, "Edited items (" + c.itemLootStyles.size() + ")",
                previewX, listLabelY + 2, 0xFFB8D8E8);
    }
}
