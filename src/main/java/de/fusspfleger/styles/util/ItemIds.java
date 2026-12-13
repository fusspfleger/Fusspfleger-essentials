package de.fusspfleger.styles.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ItemIds {

    public static final class Entry {
        public final String id;
        public final Item item;
        public final ItemStack stack;
        public final String name;
        public final String nameLower;

        Entry(String id, Item item) {
            this.id = id;
            this.item = item;
            this.stack = item.getDefaultInstance();
            this.name = this.stack.getHoverName().getString();
            this.nameLower = this.name.toLowerCase(Locale.ROOT);
        }
    }

    private static List<Entry> all;
    private static Map<String, Entry> byId;

    private ItemIds() {
    }

    public static String idOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static void build() {
        List<Entry> list = new ArrayList<>();
        Map<String, Entry> map = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            String id = idOf(item);
            if (id.equals("minecraft:air")) {
                continue;
            }
            Entry e = new Entry(id, item);
            list.add(e);
            map.put(id, e);
        }
        list.sort((a, b) -> a.nameLower.compareTo(b.nameLower));
        all = list;
        byId = map;
    }

    public static List<Entry> all() {
        if (all == null) build();
        return all;
    }

    public static Entry get(String id) {
        if (all == null) build();
        return byId.get(id);
    }

    public static ItemStack stackOf(String id) {
        Entry e = get(id);
        return e == null ? new ItemStack(Items.BARRIER) : e.stack;
    }

    public static String nameOf(String id) {
        Entry e = get(id);
        return e == null ? id : e.name;
    }
}
