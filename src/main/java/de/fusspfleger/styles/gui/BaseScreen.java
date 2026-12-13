package de.fusspfleger.styles.gui;

import de.fusspfleger.styles.config.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public abstract class BaseScreen extends Screen {

    protected final Screen parent;
    protected int panelX;
    protected int panelY;
    protected int panelW;
    protected int panelH;

    protected BaseScreen(String title, Screen parent) {
        super(Component.literal(title));
        this.parent = parent;
    }

    @Override
    public void onClose() {
        Config.save();
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    protected Button button(String text, int x, int y, int w, Button.OnPress action) {
        return this.addRenderableWidget(Button.builder(Component.literal(text), action).bounds(x, y, w, 20).build());
    }

    protected static String onOff(String label, boolean v) {
        return label + ": " + (v ? "ON" : "OFF");
    }

    protected Button toggle(String label, int x, int y, int w, BooleanSupplier get, Consumer<Boolean> set) {
        return button(onOff(label, get.getAsBoolean()), x, y, w, b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(Component.literal(onOff(label, get.getAsBoolean())));
        });
    }

    protected void bottomButtons(int x, int w, Runnable reset) {
        int y = panelY + panelH - 26;
        button("Back", x, y, 90, b -> this.onClose());
        if (reset != null) {
            button("Reset to default", x + w - 120, y, 120, b -> {
                reset.run();
                this.rebuildWidgets();
            });
        }
    }

    protected static String shorten(String s, int max) {
        return s.length() <= max ? s : s.substring(0, Math.max(1, max - 1)) + "…";
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        drawPanel(g);
    }

    private void drawPanel(GuiGraphics g) {
        if (panelW <= 0) {
            return;
        }
        int x2 = panelX + panelW;
        int y2 = panelY + panelH;
        g.fill(panelX, panelY, x2, y2, 0xEE0E1620);
        int edge = 0xFF7FC8E8;
        g.fill(panelX, panelY, x2, panelY + 2, edge);
        g.fill(panelX, y2 - 2, x2, y2, edge);
        g.fill(panelX, panelY, panelX + 2, y2, edge);
        g.fill(x2 - 2, panelY, x2, y2, edge);
        // little icicles along the top edge
        for (int i = 4; i < panelW - 4; i += 7) {
            int len = 3 + ((i * 7) % 5) * 2;
            g.fill(panelX + i, panelY + 2, panelX + i + 4, panelY + 2 + len, 0xFFDDF3FF);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(this.font, this.title, this.width / 2, panelY + 10, 0xFFE6F6FF);
        renderExtra(g, mouseX, mouseY, partialTick);
    }

    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }
}
