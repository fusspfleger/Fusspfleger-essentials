package de.fusspfleger.styles.gui;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.util.ItemIds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.List;

public class DroppedScaleScreen extends BaseScreen {

    private String selected = null;
    private int labelY;
    private int listX;

    public DroppedScaleScreen(Screen parent) {
        super("Dropped Item Scale", parent);
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int colW = 150;
        int w = colW * 2 + 10;
        int x = this.width / 2 - w / 2;
        int x2 = x + colW + 10;
        panelW = w + 24;
        panelH = 196;
        panelX = x - 12;
        panelY = Math.max(2, (this.height - panelH) / 2);

        int y = panelY + 26;
        toggle("Dropped Item Scale", x, y, colW, () -> c.droppedScaleOn, v -> c.droppedScaleOn = v);
        button("Select item >", x2, y, colW, b ->
                this.minecraft.setScreen(new ItemPickerScreen(this, id -> selected = id)));
        y += 24;

        if (selected != null) {
            int cur = c.droppedScales.getOrDefault(selected, 100);
            final String id = selected;
            this.addRenderableWidget(new ValueSlider(x, y, colW, 20,
                    shorten(ItemIds.nameOf(id), 12), 10, 400, cur, "%", v -> {
                int val = (int) v;
                if (val == 100) {
                    c.droppedScales.remove(id);
                } else {
                    c.droppedScales.put(id, val);
                }
            }));
            button("Reset this item", x2, y, colW, b -> {
                c.droppedScales.remove(id);
                this.rebuildWidgets();
            });
        }
        y += 28;

        labelY = y;
        listX = x;
        y += 12;
        List<String> ids = new ArrayList<>(c.droppedScales.keySet());
        int cw = (w - 8) / 3;
        for (int i = 0; i < Math.min(6, ids.size()); i++) {
            final String id = ids.get(i);
            int bx = x + (i % 3) * (cw + 4);
            int by = y + (i / 3) * 22;
            button(shorten(ItemIds.nameOf(id), 9) + " " + c.droppedScales.get(id) + "%", bx, by, cw, b -> {
                selected = id;
                this.rebuildWidgets();
            });
        }

        bottomButtons(x, w, () -> {
            Config d = new Config();
            c.droppedScaleOn = d.droppedScaleOn;
            c.droppedScales.clear();
            selected = null;
        });
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Config c = Config.get();
        g.drawString(this.font, "Edited items (" + c.droppedScales.size() + ")", listX, labelY + 2, 0xFFB8D8E8);
        if (selected == null) {
            g.drawString(this.font, "Select an item to change its dropped size.", listX, labelY - 18, 0xFF9FB8C6);
        }
    }
}
