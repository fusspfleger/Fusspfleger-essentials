package de.fusspfleger.styles.gui;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.util.TotemHook;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemPopScreen extends BaseScreen {

    private int px;
    private int py;
    private int pw;
    private int ph;

    public TotemPopScreen(Screen parent) {
        super("Totem Pop Size", parent);
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int colW = 160;
        int w = colW + 10 + 140;
        int x = this.width / 2 - w / 2;
        panelW = w + 24;
        panelH = 170;
        panelX = x - 12;
        panelY = Math.max(2, (this.height - panelH) / 2);

        int y = panelY + 26;
        toggle("Totem Pop", x, y, colW, () -> c.totemPopOn, v -> c.totemPopOn = v);
        y += 24;
        this.addRenderableWidget(new ValueSlider(x, y, colW, 20, "Pop Size", 5, 200, c.totemPopSize, "%",
                v -> c.totemPopSize = (int) v));
        y += 24;
        button("Replay", x, y, colW, b -> TotemHook.replay());
        y += 24;
        button("Test in game", x, y, colW, b -> {
            Config.save();
            this.minecraft.setScreen(null);
            TotemHook.replay();
        });

        px = x + colW + 10;
        py = panelY + 26;
        pw = 140;
        ph = 92;

        bottomButtons(x, w, () -> {
            Config d = new Config();
            c.totemPopOn = d.totemPopOn;
            c.totemPopSize = d.totemPopSize;
        });
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Config c = Config.get();
        g.fill(px, py, px + pw, py + ph, 0xFF0A0F14);
        g.fill(px, py, px + pw, py + 1, 0xFF7FC8E8);
        g.fill(px, py + ph - 1, px + pw, py + ph, 0xFF7FC8E8);
        g.fill(px, py, px + 1, py + ph, 0xFF7FC8E8);
        g.fill(px + pw - 1, py, px + pw, py + ph, 0xFF7FC8E8);

        // size indicator: square grows with the pop size (100% = 60px)
        int side = (int) Math.max(4, Math.min(pw - 6, 60 * (c.totemPopOn ? c.totemPopSize : 100) / 100.0));
        int cx = px + pw / 2;
        int cy = py + ph / 2;
        g.fill(cx - side / 2, cy - side / 2, cx + side / 2, cy - side / 2 + 1, 0xFFDDF3FF);
        g.fill(cx - side / 2, cy + side / 2 - 1, cx + side / 2, cy + side / 2, 0xFFDDF3FF);
        g.fill(cx - side / 2, cy - side / 2, cx - side / 2 + 1, cy + side / 2, 0xFFDDF3FF);
        g.fill(cx + side / 2 - 1, cy - side / 2, cx + side / 2, cy + side / 2, 0xFFDDF3FF);
        g.renderItem(new ItemStack(Items.TOTEM_OF_UNDYING), cx - 8, cy - 8);
        g.drawCenteredString(this.font, Component.literal("Screen preview"), cx, py + ph + 4, 0xFF9FB8C6);
    }
}
