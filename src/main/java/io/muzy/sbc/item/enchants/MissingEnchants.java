// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.item.enchants;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.muzy.sbc.SbcMod;
import io.muzy.sbc.core.GameState;
import io.muzy.sbc.core.LegacyText;
import io.muzy.sbc.core.data.DataFiles;
import io.muzy.sbc.feature.Feature;
import io.muzy.sbc.feature.Features;
import io.muzy.sbc.feature.Option;
import io.muzy.sbc.item.value.ItemNbt;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// what enchants an item can still take, at the bottom of its tooltip while holding Shift (like SkyHanni and
// Skyblocker). from the NEU repo's enchants.json: the enchants of each item type, and the groups of which only one
// fits (Protection or Blast Protection, one ultimate)
public final class MissingEnchants {
    public static final String ID = "missing_enchants";
    private static final Pattern RARITY = Pattern.compile("^(?:\\S )?(?:COMMON|UNCOMMON|RARE|EPIC|LEGENDARY|MYTHIC|DIVINE|SPECIAL|VERY SPECIAL|ULTIMATE|ADMIN) (.+?)(?: \\S)?$");
    private static final int LINE = 42;

    private static JsonObject data;
    private static long readAt;

    private MissingEnchants() {}

    // the file is read again every few minutes, never on every frame a tooltip shows
    private static JsonObject data() {
        long now = System.currentTimeMillis();
        if (data == null || now - readAt > 300_000) {
            readAt = now;
            JsonObject read = DataFiles.object(DataFiles.Source.NEU, "enchants.json");
            if (read != null) data = read;
        }
        return data;
    }

    // the item's type from its rarity line, "LEGENDARY DUNGEON SWORD" -> SWORD: the longest type the file knows that
    // the line ends with ("LONGSWORD" is not a sword). null when there is none
    static String type(List<String> lore, Set<String> types) {
        for (int i = lore.size() - 1; i >= 0; i--) {
            Matcher m = RARITY.matcher(GameState.strip(lore.get(i)).trim());
            if (!m.matches()) continue;
            String kind = m.group(1).trim().replace('_', ' ');
            String best = null;
            for (String t : types) {
                String plain = t.replace('_', ' ');
                if ((kind.equals(plain) || kind.endsWith(" " + plain)) && (best == null || plain.length() > best.replace('_', ' ').length())) best = t;
            }
            return best;
        }
        return null;
    }

    // what is still missing, in the file's order. an enchant counts as there when it or one of its group is on the
    // item. names are the file's ("sharpness", "ultimate_wise")
    static List<String> missing(JsonObject file, String type, Set<String> onItem) {
        JsonObject byType = file.getAsJsonObject("enchants");
        Set<String> can = new LinkedHashSet<>();
        for (String key : byType.keySet())
            if (key.replace('_', ' ').equals(type.replace('_', ' ')))
                for (JsonElement e : byType.getAsJsonArray(key)) can.add(e.getAsString());
        // the item's nbt names, as the file writes them ("prosecute" is PROSECUTE there)
        Map<String, String> asFile = new HashMap<>();
        JsonArray ids = file.has("enchant_mapping_id") ? file.getAsJsonArray("enchant_mapping_id") : new JsonArray();
        JsonArray items = file.has("enchant_mapping_item") ? file.getAsJsonArray("enchant_mapping_item") : new JsonArray();
        for (int i = 0; i < Math.min(ids.size(), items.size()); i++) asFile.put(ids.get(i).getAsString(), items.get(i).getAsString());
        Set<String> taken = new HashSet<>();
        for (String e : onItem) taken.add(asFile.getOrDefault(e, e));
        Set<String> blocked = new HashSet<>(taken);
        if (file.has("enchant_pools"))
            for (JsonElement pool : file.getAsJsonArray("enchant_pools")) {
                List<String> members = new ArrayList<>();
                for (JsonElement e : pool.getAsJsonArray()) members.add(e.getAsString());
                for (String m : members)
                    if (taken.contains(m)) {
                        blocked.addAll(members);
                        break;
                    }
            }
        List<String> out = new ArrayList<>();
        for (String e : can) if (!blocked.contains(e)) out.add(e);
        return out;
    }

    // "ultimate_wise" -> "Ultimate Wise", by the enchant's own name when known
    static String name(JsonObject file, String fileName) {
        String nbt = fileName;
        JsonArray ids = file.has("enchant_mapping_id") ? file.getAsJsonArray("enchant_mapping_id") : new JsonArray();
        JsonArray items = file.has("enchant_mapping_item") ? file.getAsJsonArray("enchant_mapping_item") : new JsonArray();
        for (int i = 0; i < Math.min(ids.size(), items.size()); i++) if (items.get(i).getAsString().equals(fileName)) nbt = ids.get(i).getAsString();
        EnchantsData.Enchant known = EnchantsData.byNbtName(nbt.toLowerCase(Locale.ROOT));
        if (known != null && known.kind != EnchantsData.Kind.DUMMY && !known.loreName.isBlank()) return pretty(known.loreName);
        return pretty(nbt.toLowerCase(Locale.ROOT).replace("ultimate_", "").replace('_', ' '));
    }

    private static String pretty(String s) {
        StringBuilder b = new StringBuilder();
        for (String w : s.split(" ")) {
            if (w.isEmpty()) continue;
            if (b.length() > 0) b.append(' ');
            b.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return b.toString();
    }

    // the lines under the item: normal enchants a few to a line, the ultimates as one line since only one fits
    static List<String> lines(JsonObject file, List<String> missing) {
        List<String> normal = new ArrayList<>();
        int ultimates = 0;
        for (String e : missing) {
            if (e.toLowerCase(Locale.ROOT).startsWith("ultimate_")) ultimates++;
            else normal.add(name(file, e));
        }
        List<String> out = new ArrayList<>();
        if (normal.isEmpty() && ultimates == 0) return out;
        out.add("§7Missing enchants:");
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < normal.size(); i++) {
            String part = normal.get(i) + (i < normal.size() - 1 ? "," : "");
            if (line.length() > 0 && line.length() + 1 + part.length() > LINE) {
                out.add("§9" + line);
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(part);
        }
        if (line.length() > 0) out.add("§9" + line);
        if (ultimates > 0) out.add("§d§lUltimate§7: none yet, one of " + ultimates);
        return out;
    }

    private static boolean shift() {
        //? if >=26.3 {
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(com.mojang.blaze3d.platform.InputConstants.KEY_LSHIFT)
                || com.mojang.blaze3d.platform.InputConstants.isKeyDown(com.mojang.blaze3d.platform.InputConstants.KEY_RSHIFT);
        //?} else {
        /*Minecraft mc = Minecraft.getInstance();
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow(), org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_SHIFT)
                || com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow(), org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT);
        *///?}
    }

    static void onTooltip(ItemStack st, List<Component> lines) {
        if (!(GameState.inSkyBlock || SbcMod.DEV) || lines.size() < 2) return;
        Feature f = Features.get(ID);
        Option always = f == null ? null : f.option("missing_enchants.always");
        if (!shift() && (always == null || !always.bool())) return;
        var cd = st.get(DataComponents.CUSTOM_DATA);
        if (cd == null) return;
        var tag = cd.copyTag();
        if (tag.getStringOr("id", "").isEmpty() || tag.getStringOr("id", "").equals("ENCHANTED_BOOK")) return;
        JsonObject file = data();
        if (file == null || !file.has("enchants")) return;
        List<String> lore = new ArrayList<>();
        for (Component c : lines) lore.add(LegacyText.of(c));
        String type = type(lore, file.getAsJsonObject("enchants").keySet());
        if (type == null) return;
        Map<String, Integer> have = ItemNbt.getHypixelEnchantments(tag);
        List<String> add = lines(file, missing(file, type, have == null ? Set.of() : have.keySet()));
        if (add.isEmpty()) return;
        // above the rarity line, with a blank line before it like Hypixel's own blocks
        int at = lines.size();
        for (int i = lines.size() - 1; i > 0; i--)
            if (RARITY.matcher(GameState.strip(LegacyText.of(lines.get(i))).trim()).matches()) {
                at = i;
                break;
            }
        List<Component> block = new ArrayList<>();
        for (String l : add) block.add(Component.literal(l));
        block.add(Component.literal(""));
        lines.addAll(at, block);
    }

    public static void register() {
        Features.add(new Feature(ID, "Items", "Missing enchants", "Hold Shift on an item to see the enchants it can still take, leaving out those that cannot go with one it has.", "")
                .when(() -> GameState.inSkyBlock || SbcMod.DEV).tooltip(MissingEnchants::onTooltip)
                .option(Option.bool("missing_enchants.always", "Without Shift", "", false)));
    }
}
