package de.fusspfleger.styles.gui;

import de.fusspfleger.styles.config.Config;
import de.fusspfleger.styles.config.Config.EffectCfg;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EffectsScreen extends BaseScreen {

    private static final String[] TABS = {"Kill", "Mace", "Totem Pop"};

    private int tab = 0;
    private int px;
    private int py;
    private int pw;
    private int ph;
    private int swatchX;
    private int swatchY;

    public EffectsScreen(Screen parent) {
        super("Effects", parent);
    }

    private EffectCfg cfg() {
        Config c = Config.get();
        return tab == 0 ? c.kill : tab == 1 ? c.mace : c.totem;
    }

    @Override
    protected void init() {
        final EffectCfg c = cfg();
        int cw = 114;
        int w = cw * 3 + 8;
        int x = this.width / 2 - w / 2;
        panelW = w + 24;
        panelH = 232;
        panelX = x - 12;
        panelY = Math.max(2, (this.height - panelH) / 2);

        int y = panelY + 22;
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            button((tab == i ? "> " : "") + TABS[i], x + i * (cw + 4), y, cw, b -> {
                tab = idx;
                this.rebuildWidgets();
            });
        }
        y += 24;

        toggle("Effect enabled", x, y, cw, () -> c.enabled, v -> c.enabled = v);
        if (tab == 0) {
            toggle("Player kills", x + cw + 4, y, cw, () -> c.players, v -> c.players = v);
            toggle("Mob kills", x + 2 * (cw + 4), y, cw, () -> c.mobs, v -> c.mobs = v);
        }
        y += 24;

        button("Effect: " + c.type.label, x, y, cw, b -> {
            c.type = c.type.next();
            b.setMessage(Component.literal("Effect: " + c.type.label));
        });
        this.addRenderableWidget(new ValueSlider(x + cw + 4, y, cw, 20, "Size", 10, 300, c.size, "%",
                v -> c.size = (int) v));
        this.addRenderableWidget(new ValueSlider(x + 2 * (cw + 4), y, cw, 20, "Density", 0, 100, c.density, "%",
                v -> c.density = (int) v));
        y += 24;

        this.addRenderableWidget(new ValueSlider(x, y, cw, 20, "Hue", 0, 360, c.hue, "°",
                v -> c.hue = (int) v));
        this.addRenderableWidget(new ValueSlider(x + cw + 4, y, cw, 20, "Saturation", 0, 100, c.saturation, "%",
                v -> c.saturation = (int) v));
        this.addRenderableWidget(new ValueSlider(x + 2 * (cw + 4), y, cw, 20, "Brightness", 0, 100, c.brightness, "%",
                v -> c.brightness = (int) v));
        y += 24;

        this.addRenderableWidget(new ValueSlider(x, y, cw, 20, "Speed", 10, 300, c.speed, "%",
                v -> c.speed = (int) v));
        swatchX = x + cw + 4;
        swatchY = y;
        y += 26;

        px = x;
        py = y;
        pw = w;
        ph = panelY + panelH - 32 - y;

        bottomButtons(x, w, () -> {
            EffectCfg d = new EffectCfg();
            c.enabled = d.enabled;
            c.players = d.players;
            c.mobs = d.mobs;
            c.type = d.type;
            c.size = d.size;
            c.density = d.density;
            c.speed = d.speed;
            c.hue = d.hue;
            c.saturation = d.saturation;
            c.brightness = d.brightness;
        });
    }

    private static void dot(GuiGraphics g, int x, int y, int bx, int by, int bw, int bh, int argb) {
        if (x < bx + 1 || y < by + 1 || x > bx + bw - 3 || y > by + bh - 3) {
            return;
        }
        g.fill(x, y, x + 2, y + 2, argb);
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        EffectCfg c = cfg();
        int argb = 0xFF000000 | c.rgb();

        // colour swatch + hex
        g.fill(swatchX, swatchY, swatchX + 24, swatchY + 20, 0xFFDDF3FF);
        g.fill(swatchX + 1, swatchY + 1, swatchX + 23, swatchY + 19, argb);
        g.drawString(this.font, "Color  " + c.hex(), swatchX + 30, swatchY + 6, 0xFFE6F6FF);

        // preview
        g.fill(px, py, px + pw, py + ph, 0xFF0A0F14);
        g.fill(px, py, px + pw, py + 1, 0xFF7FC8E8);
        g.fill(px, py + ph - 1, px + pw, py + ph, 0xFF7FC8E8);
        g.fill(px, py, px + 1, py + ph, 0xFF7FC8E8);
        g.fill(px + pw - 1, py, px + pw, py + ph, 0xFF7FC8E8);
        g.drawString(this.font, "Effect preview", px + 4, py + 4, 0xFF9FB8C6);

        double t = System.nanoTime() / 1.0e9;
        double sp = c.speed / 100.0;
        double phase = (t * sp * 0.5) % 1.0;
        double size = c.size / 100.0;
        int n = 10 + c.density / 3;
        int cx = px + pw / 2;
        int cy = py + ph - 14;
        switch (c.type) {
            case SHOCKWAVE -> {
                double r = phase * (pw * 0.4) * size;
                for (int k = 0; k < n * 2; k++) {
                    double a = Math.PI * 2 * k / (n * 2);
                    dot(g, cx + (int) (Math.cos(a) * r), cy + (int) (Math.sin(a) * r * 0.25), px, py, pw, ph, argb);
                }
            }
            case BURST -> {
                double r = phase * (ph * 0.6) * size;
                for (int k = 0; k < n * 2; k++) {
                    double a = Math.PI * 2 * k / (n * 2);
                    dot(g, cx + (int) (Math.cos(a) * r * 1.6), cy - ph / 4 + (int) (Math.sin(a) * r), px, py, pw, ph, argb);
                }
            }
            case PILLAR -> {
                double rad = 22 * size;
                for (int j = 0; j < 3; j++) {
                    double hh = ((phase + j / 3.0) % 1.0) * (ph - 24);
                    for (int k = 0; k < n; k++) {
                        double a = Math.PI * 2 * k / n;
                        dot(g, cx + (int) (Math.cos(a) * rad), cy - (int) hh + (int) (Math.sin(a) * rad * 0.25),
                                px, py, pw, ph, argb);
                    }
                }
            }
            case SPIRAL -> {
                double rad = 20 * size;
                for (int s = 0; s < 2; s++) {
                    for (int k = 0; k < 14; k++) {
                        double tt = phase * 6.0 - k * 0.12;
                        double a = tt * 3.0 + s * Math.PI;
                        double hh = ((tt / 6.0) % 1.0 + 1.0) % 1.0 * (ph - 24);
                        dot(g, cx + (int) (Math.cos(a) * rad), cy - (int) hh + (int) (Math.sin(a) * rad * 0.25),
                                px, py, pw, ph, argb);
                    }
                }
            }
        }
    }
}
