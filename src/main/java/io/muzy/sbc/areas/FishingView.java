// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.areas;

import io.muzy.sbc.core.GameState;
import io.muzy.sbc.feature.Feature;
import io.muzy.sbc.feature.Features;
import io.muzy.sbc.rift.RichCard;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// while a fishing rod is in your hand the screen is for fishing: one Fishing card has what the sea creature cap,
// sea creatures, Golden Fish and fishing profit cards said, Trophy fish is short, and the cards that have nothing
// to do with fishing (reputation, daily quests, minibosses, the next contest) step aside until the rod goes away
public final class FishingView {
    public static final String ID = "fishing_view";
    // the fishing cards the Fishing card speaks for, then the ones that have nothing to do with fishing
    private static final Set<String> HIDES = Set.of("fishing_cap", "sea_creature_tracker", "fishing_golden", "fishing_profit",
            "crimson_panel", "crimson_miniboss_timer", "garden_next_contest");

    private FishingView() {}

    public static boolean active() {
        return Features.on(ID) && (GameState.inSkyBlock || io.muzy.sbc.SbcMod.DEV) && FishState.holdingRod;
    }

    // the layout asks for every card: out of the way while fishing
    public static boolean hides(String id) {
        return HIDES.contains(id) && active();
    }

    // what the cards it hides said, a line each: the cap, the Golden Fish, the profit
    static List<RichCard.Line> summary() {
        List<RichCard.Line> out = new ArrayList<>();
        String cap = FishCards.capLine();
        if (cap != null) out.add(RichCard.Line.row("Alive", cap).key("Alive").raw());
        String golden = FishCards.goldenLine();
        if (golden != null) out.add(RichCard.Line.row("Golden Fish", golden).key("Golden Fish").raw());
        String profit = io.muzy.sbc.track.Profit.fishingLine();
        if (profit != null) out.add(RichCard.Line.row("Profit", profit).key("Profit").raw());
        return out;
    }

    // the Fishing card with the summary on top. the lines stay a live view, so its short and long forms still switch
    static RichCard.Content withSummary(RichCard.Content c) {
        List<RichCard.Line> top = summary();
        if (top.isEmpty()) return c;
        List<RichCard.Line> rest = c.lines();
        return new RichCard.Content(c.right(), new AbstractList<>() {
            @Override
            public RichCard.Line get(int i) {
                return i < top.size() ? top.get(i) : rest.get(i - top.size());
            }

            @Override
            public int size() {
                return top.size() + rest.size();
            }
        });
    }

    public static void register() {
        Features.add(new Feature(ID, "Fishing", "Fishing view", "While a fishing rod is in your hand: the Fishing card also has the sea creature cap, the Golden Fish and the profit, Trophy fish shows only what you just caught and what is missing, and the cards that have nothing to do with fishing (reputation, daily quests, minibosses, the next contest) step aside until you put the rod away.", ""));
    }
}
