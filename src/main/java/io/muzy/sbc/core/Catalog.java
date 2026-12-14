// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.muzy.sbc.item.enchants.EnchantParser;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

// everything the Item List shows as an item. the repo has one id per item, so every enchanted book is one entry
// there, every rune is one too, and a pet is none. here each kind has its own, under the id its price has:
// ENCHANTMENT_SHARPNESS_5, ZAP_RUNE;1, POTION_SPEED;4 and BEE;4 (PetCard)
public final class Catalog {
    public enum Kind { ITEM, BOOK, PET, RUNE, POTION }

    // color = the liquid in a potion, -1 = not one
    private record More(Kind kind, ItemRepo.Entry entry, String colored, List<String> lore, int color) {}

    private static final Map<String, More> more = new HashMap<>();
    private static final String BOOK = "ENCHANTMENT_";
    private static List<String> all = List.of();
    private static String builtFrom = "";

    private Catalog() {}

    // neu's books, runes and potions, made by humanize-tools/data/make_catalog.py
    static void load() throws java.io.IOException {
        try (var in = io.muzy.sbc.core.data.DataFiles.neu("catalog_items.json")) {
            if (in == null) return;
            for (JsonElement e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray()) {
                JsonObject o = e.getAsJsonObject(), c = o.getAsJsonObject("components");
                String id = c.getAsJsonObject("minecraft:custom_data").get("id").getAsString();
                String colored = c.getAsJsonObject("minecraft:custom_name").get("text").getAsString(), texture = null;
                if (c.has("minecraft:profile"))
                    texture = c.getAsJsonObject("minecraft:profile").getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
                int color = c.has("minecraft:potion_contents") ? c.getAsJsonObject("minecraft:potion_contents").get("custom_color").getAsInt() : -1;
                List<String> lore = new ArrayList<>();
                JsonArray lines = c.getAsJsonArray("minecraft:lore");
                for (JsonElement l : lines) lore.add(l.getAsString());
                Kind kind = id.startsWith(BOOK) ? Kind.BOOK : id.startsWith("POTION_") ? Kind.POTION : Kind.RUNE;
                // a rune's name starts with a diamond. it stays in the tooltip, sorting and searching go by the word
                String name = GameState.strip(colored).replace("◆", "").trim();
                more.put(id, new More(kind, new ItemRepo.Entry(o.get("id").getAsString(), null, texture, kind == Kind.BOOK, name), colored, lore, color));
            }
        }
    }

    // every id, again when the repo or the bazaar brings new ones
    public static List<String> ids() {
        String from = ItemRepo.ids().size() + "|" + ItemRepo.petTypes().size() + "|" + more.size() + "|" + Prices.all().size();
        if (from.equals(builtFrom)) return all;
        Set<String> out = new LinkedHashSet<>(ItemRepo.ids());
        out.addAll(more.keySet());
        for (var pet : ItemRepo.petTiers().entrySet())
            for (String tier : pet.getValue()) {
                String id = PetCard.id(pet.getKey(), tier);
                if (id != null) out.add(id);
            }
        // a book the bazaar sells before our data has it
        for (String id : Prices.all().keySet()) if (bookLevel(id) > 0) out.add(id);
        builtFrom = from;
        return all = List.copyOf(out);
    }

    public static Kind kind(String id) {
        if (id == null) return Kind.ITEM;
        More m = more.get(id);
        if (m != null) return m.kind();
        return bookLevel(id) > 0 ? Kind.BOOK : PetCard.parse(id) != null ? Kind.PET : Kind.ITEM;
    }

    // more words an entry is found by: "enchanted book", "legendary pet"
    public static String words(String id) {
        return switch (kind(id)) {
            case BOOK -> "enchanted book";
            case PET -> GameState.pretty(PetCard.parse(id)[1]) + " pet";
            case RUNE -> "rune";
            case POTION -> "potion";
            case ITEM -> "";
        };
    }

    // 5 for ENCHANTMENT_SHARPNESS_5, 0 = not a book you can have (the bazaar also lists a few at level 0)
    static int bookLevel(String id) {
        if (id == null || !id.startsWith(BOOK)) return 0;
        String n = id.substring(id.lastIndexOf('_') + 1);
        return !n.isEmpty() && n.length() < 3 && n.chars().allMatch(Character::isDigit) ? Integer.parseInt(n) : 0;
    }

    private static String enchant(String bookId) {
        return bookId.substring(BOOK.length(), bookId.lastIndexOf('_'));
    }

    static ItemRepo.Entry entry(String id) {
        More m = more.get(id);
        if (m != null) return m.entry();
        return bookLevel(id) > 0 ? new ItemRepo.Entry("minecraft:enchanted_book", null, null, true, name(id)) : null;
    }

    static int color(String id) {
        More m = more.get(id);
        return m == null ? -1 : m.color();
    }

    // null = none of ours
    static String name(String id) {
        More m = more.get(id);
        if (m != null) return m.entry().name();
        int level = bookLevel(id);
        if (level == 0) return null;
        Enchants.Info e = Enchants.byNbt(enchant(id).toLowerCase(Locale.ROOT));
        return (e == null ? GameState.pretty(enchant(id)) : e.name()) + " " + EnchantParser.roman(level);
    }

    static String coloredName(String id) {
        More m = more.get(id);
        if (m != null) return m.colored();
        String name = name(id);
        return name == null ? null : "§f" + name;
    }

    static List<String> lore(String id) {
        More m = more.get(id);
        if (m != null) return m.lore();
        if (bookLevel(id) == 0) return null;
        Enchants.Info e = Enchants.byNbt(enchant(id).toLowerCase(Locale.ROOT));
        return List.of("§8Combinable in Anvil", "", (e != null && e.ultimate() ? "§d§l" : "§9") + name(id));
    }

    // what the game and its resource packs read on the real thing. null = the id says it all
    static CompoundTag data(String id) {
        Kind kind = kind(id);
        if (kind == Kind.ITEM || kind == Kind.PET) return null;
        CompoundTag tag = new CompoundTag(), inner = new CompoundTag();
        if (kind == Kind.BOOK) {
            inner.putInt(enchant(id).toLowerCase(Locale.ROOT), bookLevel(id));
            tag.putString("id", "ENCHANTED_BOOK");
            tag.put("enchantments", inner);
            return tag;
        }
        String what = id.substring(0, id.indexOf(';'));
        int level = Integer.parseInt(id.substring(id.indexOf(';') + 1));
        if (kind == Kind.RUNE) {
            inner.putInt(what.substring(0, what.length() - "_RUNE".length()), level);
            tag.putString("id", "RUNE");
            tag.put("runes", inner);
        } else {
            tag.putString("id", "POTION");
            tag.putString("potion", what.substring("POTION_".length()).toLowerCase(Locale.ROOT));
            tag.putInt("potion_level", level);
        }
        return tag;
    }

    // the entry for a stack in an inventory, null = it has none
    public static String idOf(ItemStack st) {
        String id = Gain.sbId(st);
        if (id.isEmpty()) return null;
        String key = null;
        try {
            key = AuctionPrices.key(Gain.tag(st.get(DataComponents.CUSTOM_DATA)));
        } catch (RuntimeException ignored) {
            // pet info hypixel changed, the item's own id still works
        }
        if (key != null && key.startsWith("PET:")) {
            String[] p = key.split(":");
            key = PetCard.id(p[1], p[2]);
        }
        if (kind(key) != Kind.ITEM) return key;
        return ItemRepo.get(id) != null ? id : null;
    }

    // what to type into the bazaar or the auction house. the bazaar lists every level of a book under its enchant
    public static String searchName(String id) {
        String name = ItemRepo.name(id);
        return switch (kind(id)) {
            case BOOK -> name.substring(0, name.lastIndexOf(' '));
            // every pet in the auction house is called "[Lvl N] Name", so "] Bee" finds bees and not bee hives
            case PET -> "] " + name;
            default -> name;
        };
    }

    // the page the wiki has for it: one per enchant, rune and potion, not one per level
    public static String wikiPage(String id) {
        String name = ItemRepo.name(id);
        return (switch (kind(id)) {
            // these two names belong to other pages
            case BOOK -> searchName(id) + (id.startsWith("ENCHANTMENT_ULTIMATE_BANK_") || id.startsWith("ENCHANTMENT_ULTIMATE_WISDOM_") ? " (Enchantment)" : "");
            case RUNE -> name.substring(0, name.lastIndexOf(' '));
            // the wiki names its pet pages by type: Golem Pet, Tyrannosaurus Pet
            case PET -> GameState.pretty(PetCard.parse(id)[0]) + " Pet";
            case POTION -> name.replaceFirst(" [IVXLC]+( Splash)? Potion$", " Potion");
            case ITEM -> name;
        }).replace(' ', '_');
    }
}
