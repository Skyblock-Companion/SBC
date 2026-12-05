// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.core;

import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Forest and Desert Whispers, the two currencies of the Heart of the Forest. the tab list shows the one of the island
// you are on ("Desert Whispers: 326.1k"), and the heart in the menu no longer shows either, so both are kept from the
// tab: the scoreboard and the perk tooltips have them wherever you are
public final class Whispers {
    public static final String FOREST = "Forest", DESERT = "Desert";
    private static final Pattern TAB = Pattern.compile("^(Forest|Desert) Whispers: ([\\d,.]+[kKmMbB]?)$");

    private Whispers() {}

    public static void register() {
        Safe.endTick("Whispers", Whispers::tick);
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.player.tickCount % 20 != 0) return;
        if (read(GameState.tab)) Store.markDirty();
    }

    // the tab's whisper lines into the store. true when something changed. pure enough for tests
    static boolean read(List<String> tab) {
        boolean changed = false;
        for (String t : tab) {
            Matcher m = TAB.matcher(GameState.strip(t).trim());
            if (!m.matches()) continue;
            long n = GameState.parseShort(m.group(2));
            if (n < 0) continue;
            Long had = Store.I.whispers.put(m.group(1), n);
            changed |= had == null || had != n;
        }
        return changed;
    }

    // what you have of "Forest" or "Desert", -1 while the tab has not shown it
    public static long of(String kind) {
        return Store.I.whispers.getOrDefault(kind, -1L);
    }

    // which whispers a perk's cost is in, from its lore below "Cost": "Forest", "Desert" or null
    public static String kindIn(String costLine) {
        String l = GameState.strip(costLine).toLowerCase(Locale.ROOT);
        if (l.contains("desert whispers")) return DESERT;
        if (l.contains("forest whispers")) return FOREST;
        return null;
    }
}
