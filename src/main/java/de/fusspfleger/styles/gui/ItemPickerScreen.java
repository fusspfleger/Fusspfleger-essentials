package de.fusspfleger.styles.gui;

import de.fusspfleger.styles.util.ItemIds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class ItemPickerScreen extends BaseScreen {

    private static final int ROWS = 6;

    private final Consumer<String> onPick;
    private EditBox search;
    private String query = "";
    private int page = 0;
    private final List<Button> resultButtons = new ArrayList<>();
    private final List<ItemIds.Entry> pageEntries = new ArrayList<>();
    private List<ItemIds.Entry> results = new ArrayList<>();
    private int listX;
    private int listY;
    private int listW;
    private int navY;

    public ItemPickerScreen(Screen parent, Consumer<String> onPick) {
        super("Select Item", parent);
        this.onPick = onPick;
    }

    @Override
    protected void init() {
        resultButtons.clear();
        pageEntries.clear();
        int w = 240;
        int x = this.width / 2 - w / 2;
        panelW = w + 24;
        panelH = 236;
        panelX = x - 12;
        panelY = Math.max(2, (this.height - panelH) / 2);

        int y = panelY + 26;
        search = new EditBox(this.font, x, y, w, 20, Component.literal("Search"));
        search.setHint(Component.literal("Search item..."));
        search.setValue(query);
        search.setResponder(s -> {
            query = s;
            page = 0;
            refresh();
        });
        this.addRenderableWidget(search);
        this.setInitialFocus(search);

        listX = x;
        listW = w;
        listY = y + 26;
        navY = listY + ROWS * 22 + 2;

        button("<", x, navY, 40, b -> {
            if (page > 0) {
                page--;
                refresh();
            }
        });
        button(">", x + w - 40, navY, 40, b -> {
            if ((page + 1) * ROWS < results.size()) {
                page++;
                refresh();
            }
        });

        int by = panelY + panelH - 26;
        button("Use held item", x, by, 110, b -> {
            if (this.minecraft.player != null) {
                ItemStack held = this.minecraft.player.getMainHandItem();
                if (!held.isEmpty()) {
                    pick(ItemIds.idOf(held.getItem()));
                }
            }
        });
        button("Back", x + w - 90, by, 90, b -> this.onClose());

        refresh();
    }

    private void pick(String id) {
        this.onPick.accept(id);
        this.minecraft.setScreen(this.parent);
    }

    private void refresh() {
        for (Button b : resultButtons) {
            this.removeWidget(b);
        }
        resultButtons.clear();
        pageEntries.clear();

        String q = query.toLowerCase(Locale.ROOT).trim();
        results = new ArrayList<>();
        for (ItemIds.Entry e : ItemIds.all()) {
            if (q.isEmpty() || e.nameLower.contains(q) || e.id.contains(q)) {
                results.add(e);
            }
        }
        int maxPage = Math.max(0, (results.size() - 1) / ROWS);
        if (page > maxPage) {
            page = maxPage;
        }
        for (int i = 0; i < ROWS; i++) {
            int idx = page * ROWS + i;
            if (idx >= results.size()) {
                break;
            }
            ItemIds.Entry e = results.get(idx);
            Button b = this.addRenderableWidget(
                    Button.builder(Component.literal(shorten(e.name, 30)), bb -> pick(e.id))
                            .bounds(listX, listY + i * 22, listW, 20).build());
            resultButtons.add(b);
            pageEntries.add(e);
        }
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        for (int i = 0; i < pageEntries.size(); i++) {
            g.renderItem(pageEntries.get(i).stack, listX + 3, listY + i * 22 + 2);
        }
        int maxPage = Math.max(1, (results.size() + ROWS - 1) / ROWS);
        g.drawCenteredString(this.font,
                Component.literal((page + 1) + " / " + maxPage + "  (" + results.size() + " items)"),
                this.width / 2, navY + 6, 0xFFB8D8E8);
    }
}
