package de.fusspfleger.styles.gui;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.util.ItemIds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.List;

public class HandheldScreen extends BaseScreen {

    private String selected = "minecraft:totem_of_undying";
    private boolean left = false;
    private int labelY;
    private int listX;

    public HandheldScreen(Screen parent) {
        super("Handheld Items Size", parent);
    }

    private Config.HandSide side(boolean create) {
        Config c = Config.get();
        Config.HandEntry e = c.handheld.get(selected);
        if (e == null) {
            if (!create) {
                return new Config.HandSide();
            }
            e = new Config.HandEntry();
            c.handheld.put(selected, e);
        }
        return left ? e.left : e.right;
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int colW = 150;
        int w = colW * 2 + 10;
        int x = this.width / 2 - w / 2;
        int x2 = x + colW + 10;
        panelW = w + 24;
        panelH = 226;
        panelX = x - 12;
        panelY = Math.max(2, (this.height - panelH) / 2);

        int y = panelY + 26;
        toggle("Handheld Items Size", x, y, colW, () -> c.handheldOn, v -> c.handheldOn = v);
        button("Item: " + shorten(ItemIds.nameOf(selected), 14) + " >", x, y + 24, colW, b ->
                this.minecraft.setScreen(new ItemPickerScreen(this, id -> selected = id)));
        button((left ? "> " : "") + "Left", x, y + 48, colW / 2 - 2, b -> {
            left = true;
            this.rebuildWidgets();
        });
        button((!left ? "> " : "") + "Right", x + colW / 2 + 2, y + 48, colW / 2 - 2, b -> {
            left = false;
            this.rebuildWidgets();
        });
        button("Reset this item", x, y + 72, colW, b -> {
            c.handheld.remove(selected);
            this.rebuildWidgets();
        });

        Config.HandSide s = side(false);
        this.addRenderableWidget(new ValueSlider(x2, y, colW, 20, "Size", 10, 300, s.size, "%",
                v -> side(true).size = (int) v));
        this.addRenderableWidget(new ValueSlider(x2, y + 24, colW, 20, "Horizontal (X)", -100, 100, s.x, "%",
                v -> side(true).x = (int) v));
        this.addRenderableWidget(new ValueSlider(x2, y + 48, colW, 20, "Vertical (Y)", -100, 100, s.y, "%",
                v -> side(true).y = (int) v));
        this.addRenderableWidget(new ValueSlider(x2, y + 72, colW, 20, "Depth (Z)", -100, 100, s.z, "%",
                v -> side(true).z = (int) v));

        labelY = y + 100;
        listX = x;
        List<String> ids = new ArrayList<>(c.handheld.keySet());
        int cw = (w - 8) / 3;
        int ly = labelY + 12;
        for (int i = 0; i < Math.min(6, ids.size()); i++) {
            final String id = ids.get(i);
            Config.HandEntry e = c.handheld.get(id);
            int bx = x + (i % 3) * (cw + 4);
            int by = ly + (i / 3) * 22;
            button(shorten(ItemIds.nameOf(id), 8) + " L" + e.left.size + " R" + e.right.size, bx, by, cw, b -> {
                selected = id;
                this.rebuildWidgets();
            });
        }

        bottomButtons(x, w, () -> {
            Config d = new Config();
            c.handheldOn = d.handheldOn;
            c.handheld.clear();
        });
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.drawString(this.font, "Edited items (" + Config.get().handheld.size() + ")",
                listX, labelY + 2, 0xFFB8D8E8);
    }
}
