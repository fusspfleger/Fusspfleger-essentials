package de.fusspfleger.styles.gui;

import net.minecraft.client.gui.screens.Screen;

public class HubScreen extends BaseScreen {

    public HubScreen(Screen parent) {
        super("Fusspfleger Styles", parent);
    }

    @Override
    protected void init() {
        int w = 200;
        int x = this.width / 2 - w / 2;
        int rows = 7;
        panelW = w + 28;
        panelH = rows * 24 + 46;
        panelX = x - 14;
        panelY = Math.max(2, (this.height - panelH) / 2);
        int y = panelY + 28;

        button("Drop Protection", x, y, w, b -> this.minecraft.setScreen(new DropProtectionScreen(this)));
        y += 24;
        button("Dropped Loot", x, y, w, b -> this.minecraft.setScreen(new DroppedLootScreen(this)));
        y += 24;
        button("Effects", x, y, w, b -> this.minecraft.setScreen(new EffectsScreen(this)));
        y += 24;
        button("Handheld Items Size", x, y, w, b -> this.minecraft.setScreen(new HandheldScreen(this)));
        y += 24;
        button("Dropped Item Scale", x, y, w, b -> this.minecraft.setScreen(new DroppedScaleScreen(this)));
        y += 24;
        button("Totem Pop Size", x, y, w, b -> this.minecraft.setScreen(new TotemPopScreen(this)));
        y += 28;
        button("Done", x, y, w, b -> this.onClose());
    }
}
