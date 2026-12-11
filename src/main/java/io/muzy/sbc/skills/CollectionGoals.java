// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.skills;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.muzy.sbc.combat.Combat;
import io.muzy.sbc.core.GameState;
import io.muzy.sbc.core.ItemIcons;
import io.muzy.sbc.core.ItemRepo;
import io.muzy.sbc.core.Safe;
import io.muzy.sbc.core.Store;
import io.muzy.sbc.core.data.CollectionData;
import io.muzy.sbc.core.game.GameProfile;
import io.muzy.sbc.core.game.Seen;
import io.muzy.sbc.feature.Feature;
import io.muzy.sbc.feature.Features;
import io.muzy.sbc.feature.Option;
import io.muzy.sbc.item.enchants.EnchantParser;
import io.muzy.sbc.rift.RichCard;
import io.muzy.sbc.ui.HudLayout;
import io.muzy.sbc.ui.HudLayout.Zone;
import io.muzy.sbc.ui.hud.HudElement;
import io.muzy.sbc.ui.theme.Theme;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

// a collection tier youre working towards, like the skill goals: /sbc collections goal hard_stone 7 and a card
// that counts to it. the count is what core/game/GameRead read from the collections menu, kept going by every new
// item (GameProfile onFresh), the tiers are CollectionData. asked for on the idea board (SBC issue 3)
public final class CollectionGoals {
    public static final String ID = "collection_goals";

    private CollectionGoals() {}

    private static boolean option(String key, boolean def) {
        Feature f = Features.get(ID);
        Option o = f == null ? null : f.option(ID + "." + key);
        return o == null ? def : o.bool();
    }

    // "Hard Stone" -> "hard_stone", what you type and what tab offers
    static String typed(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    // by what you typed: its name with _ for spaces, or the api id. null = no such collection
    static CollectionData.Item find(List<CollectionData.Category> cats, String text) {
        String t = typed(text);
        for (CollectionData.Category c : cats)
            for (CollectionData.Item it : c.items()) if (typed(it.name()).equals(t) || typed(it.id()).equals(t)) return it;
        return null;
    }

    static CollectionData.Item byId(List<CollectionData.Category> cats, String id) {
        for (CollectionData.Category c : cats) for (CollectionData.Item it : c.items()) if (it.id().equals(id)) return it;
        return null;
    }

    // what /sbc collections goal answers, sets the goal when it can. pure on a store, for tests
    static String setGoal(Seen s, List<CollectionData.Category> cats, String text, Integer tier) {
        CollectionData.Item it = find(cats, text);
        if (it == null) return "§cUnknown collection: " + text;
        if (tier == null) {
            s.collectionGoals.remove(it.id());
            return "Collection goal for §b" + it.name() + " §freset";
        }
        if (tier > it.maxTier()) return "§c" + it.name() + " only goes up to tier " + it.maxTier() + ".";
        Long have = s.collections.get(it.id());
        int now = have == null ? 0 : it.tier(have);
        if (tier <= now) return "§cYou already have " + it.name() + " " + EnchantParser.roman(now) + ", the goal has to be higher.";
        s.collectionGoals.put(it.id(), tier);
        String hint = have == null ? " §7(open /collections once so the card knows your count)" : "";
        return "Collection goal for §b" + it.name() + " §fset to §b" + EnchantParser.roman(tier) + hint;
    }

    // one goal on the card: null count = the collection wasnt read yet
    record Goal(String id, String name, int tier, int goal, Long have, long need) {
        double progress() {
            return have == null || need <= 0 ? 0 : Math.min(1, (double) have / need);
        }

        boolean reached() {
            return have != null && have >= need;
        }
    }

    static List<Goal> goals(Seen s, List<CollectionData.Category> cats) {
        List<Goal> out = new ArrayList<>();
        if (s == null) return out;
        for (Map.Entry<String, Integer> e : s.collectionGoals.entrySet()) {
            CollectionData.Item it = byId(cats, e.getKey());
            int goal = e.getValue();
            if (it == null || goal < 1 || goal > it.maxTier()) continue;
            Long have = s.collections.get(it.id());
            out.add(new Goal(it.id(), it.name(), have == null ? 0 : it.tier(have), goal, have, it.tiers()[goal - 1]));
        }
        return out;
    }

    private static String tierText(int tier) {
        return tier <= 0 ? "0" : EnchantParser.roman(tier);
    }

    private static String iconId(String id) {
        return ItemRepo.get(id) != null ? id : id.replace(':', '-');
    }

    private static RichCard.Line row(Goal g) {
        String label = "§a" + g.name() + " §f" + tierText(g.tier()) + "§7➜§b" + tierText(g.goal());
        RichCard.Line l = g.have() == null
                ? RichCard.Line.row(label, "§7open /collections").raw()
                : RichCard.Line.row(label, "§b" + Combat.shortNumber(g.have()) + "§6/§b" + Combat.shortNumber(g.need())).raw().meter(g.progress());
        return l.icon(ItemIcons.of(iconId(g.id()))).key(g.id());
    }

    private static final HudElement CARD = new RichCard(ID, "Collection goals", "HUD", Zone.TOP_RIGHT, 50, ID) {
        @Override public boolean visible() {
            Seen s = GameProfile.current();
            return option("card", true) && s != null && !s.collectionGoals.isEmpty();
        }

        @Override protected Content live() {
            List<Line> out = new ArrayList<>();
            for (Goal g : goals(GameProfile.current(), CollectionData.categories())) out.add(row(g));
            return new Content("", out);
        }

        @Override protected Content sample() {
            return new Content("", List.of(
                    row(new Goal("HARD_STONE", "Hard Stone", 6, 7, 34_500L, 50_000)),
                    row(new Goal("MITHRIL_ORE", "Mithril", 8, 9, 512_000L, 1_000_000))));
        }

        @Override protected List<Row> classicRows() {
            List<Row> out = new ArrayList<>();
            for (Goal g : goals(GameProfile.current(), CollectionData.categories()))
                out.add(new Row(g.name(), tierText(g.tier()) + "➜" + tierText(g.goal()), Theme.current().text()));
            return out;
        }

        @Override protected List<Row> classicDemo() {
            return List.of(new Row("Hard Stone", "VI➜VII", Theme.current().text()), new Row("Mithril", "VIII➜IX", Theme.current().text()));
        }
    };

    // a reached goal is said once and leaves the card
    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.player.tickCount % 20 != 0 || !Features.on(ID)) return;
        Seen s = GameProfile.current();
        if (s == null || s.collectionGoals.isEmpty()) return;
        List<Goal> reached = goals(s, CollectionData.categories()).stream().filter(Goal::reached).toList();
        if (reached.isEmpty()) return;
        for (Goal g : reached) {
            s.collectionGoals.remove(g.id());
            if (option("chat", true)) Combat.say("§lYou reached your goal of §b§l" + g.name() + " " + tierText(g.goal()) + "§f§l!");
        }
        if (option("chat", true)) Combat.play("minecraft:entity.player.levelup", 1f, 1f);
        Store.markDirty();
    }

    // --- /sbc collections ---

    private static int help() {
        Combat.say("§6/sbc collections goal §7- your goals");
        Combat.say("§6/sbc collections goal <collection> <tier> §7- set a goal; without a tier it goes");
        return 1;
    }

    private static int goalCommand(String text, Integer tier) {
        Seen s = GameProfile.current();
        if (s == null) {
            Combat.say("§cNo profile known yet.");
            return 1;
        }
        Combat.say(setGoal(s, CollectionData.categories(), text, tier));
        Store.markDirty();
        return 1;
    }

    private static int listGoals() {
        Seen s = GameProfile.current();
        Combat.say("§bCollection goals");
        List<Goal> goals = goals(s, CollectionData.categories());
        if (goals.isEmpty()) Combat.say("§cYou haven't set any goals yet!");
        else for (Goal g : goals) Combat.say("§f" + g.name() + ": §b" + tierText(g.goal()));
        return 1;
    }

    public static void register() {
        Features.add(new Feature(ID, "Skills", "Collection goals", "A collection tier you are working towards, set with /sbc collections goal: a card counts your collection to it, and a line says when you get there.", "")
                .when(() -> GameState.inSkyBlock)
                .option(Option.bool("collection_goals.card", "Card", "", true))
                .option(Option.bool("collection_goals.chat", "Line when you reach it", "", true)));
        HudLayout.add(CARD);
        Safe.endTick("CollectionGoals.tick", CollectionGoals::tick);
        Safe.commands("CollectionGoals.commands", (dispatcher, registry) -> dispatcher.register(literal("sbc")
                .then(literal("collections").executes(c -> help())
                        .then(literal("goal").executes(c -> listGoals())
                                .then(argument("collection", StringArgumentType.word()).suggests((c, b) -> {
                                            String start = b.getRemaining().toLowerCase(Locale.ROOT);
                                            for (CollectionData.Category cat : CollectionData.categories())
                                                for (CollectionData.Item it : cat.items()) if (typed(it.name()).startsWith(start)) b.suggest(typed(it.name()));
                                            return b.buildFuture();
                                        }).executes(c -> goalCommand(StringArgumentType.getString(c, "collection"), null))
                                        .then(argument("tier", IntegerArgumentType.integer(1, 30)).executes(c -> goalCommand(StringArgumentType.getString(c, "collection"), IntegerArgumentType.getInteger(c, "tier")))))))));
    }
}
