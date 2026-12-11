// SPDX-License-Identifier: GPL-3.0-only
// Changed in 2026 from code or data of SkyHanni, Skyblocker; see THIRD_PARTY_NOTICES.md.
package io.muzy.sbc.combat;

import io.muzy.sbc.chat.ChatBus;
import io.muzy.sbc.core.GameState;
import io.muzy.sbc.core.LegacyText;
import io.muzy.sbc.core.Patterns;
import io.muzy.sbc.feature.Feature;
import io.muzy.sbc.feature.Features;
import io.muzy.sbc.feature.Option;
import io.muzy.sbc.mc.Interactions;
import io.muzy.sbc.rift.RichCard;
import io.muzy.sbc.ui.HudLayout;
import io.muzy.sbc.ui.HudLayout.Zone;
import io.muzy.sbc.ui.hud.HudElement;
import io.muzy.sbc.ui.theme.Modern;
import io.muzy.sbc.ui.theme.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// inferno demonlord. from skyhanni BlazeSlayerDaggerHelper, HellionShield(Helper),
// BlazeSlayerFirePitsWarning, FirePillarDisplay, BlazeSlayerClearView
// and skyblocker AttunementColors, FirePillarAnnouncer, HellionShieldFilter
// hypixels big attunement title stays, we cant drop a title. so the daggers read attunement from lore every
// sec + on right click
public final class BlazeSlayer {
    public static final String COLORED = "blaze_attunement_colors", DAGGERS = "blaze_daggers", PITS = "blaze_fire_pits", PILLAR = "blaze_fire_pillar", CLEAR = "blaze_clear_view";
    private static final Patterns.P ATTUNEMENT = Patterns.p("SH.slayer.blaze.dagger.attunement"), PILLAR_NAME = Patterns.p("SH.slayer.blaze.firepillar.entityname");
    // from skyblocker FirePillarAnnouncer.FIRE_PILLAR_PATTERN
    private static final Pattern SB_PILLAR = Pattern.compile("(\\d+)s \\d+ hits");
    private static final BossType[] ALL_BLAZES = {BossType.SLAYER_BLAZE_1, BossType.SLAYER_BLAZE_2, BossType.SLAYER_BLAZE_3, BossType.SLAYER_BLAZE_4, BossType.SLAYER_BLAZE_TYPHOEUS_1, BossType.SLAYER_BLAZE_TYPHOEUS_2,
            BossType.SLAYER_BLAZE_TYPHOEUS_3, BossType.SLAYER_BLAZE_TYPHOEUS_4, BossType.SLAYER_BLAZE_QUAZII_1, BossType.SLAYER_BLAZE_QUAZII_2, BossType.SLAYER_BLAZE_QUAZII_3, BossType.SLAYER_BLAZE_QUAZII_4};
    private static final BossType[] LATE_BLAZES = {BossType.SLAYER_BLAZE_3, BossType.SLAYER_BLAZE_4, BossType.SLAYER_BLAZE_QUAZII_3, BossType.SLAYER_BLAZE_QUAZII_4, BossType.SLAYER_BLAZE_TYPHOEUS_3, BossType.SLAYER_BLAZE_TYPHOEUS_4};

    // from skyhanni HellionShield
    public enum Shield {
        AURIC("§e§lAURIC", "Auric", "§e", 0xFFFF55), ASHEN("§8§lASHEN", "Ashen", "§8", 0x404040), SPIRIT("§f§lSPIRIT", "Spirit", "§f", 0xFFFFFF), CRYSTAL("§b§lCRYSTAL", "Crystal", "§b", 0x00FFFF);

        public final String formatted, clean, chat;
        public final int rgb;

        Shield(String formatted, String clean, String chat, int rgb) {
            this.formatted = formatted;
            this.clean = clean;
            this.chat = chat;
            this.rgb = rgb;
        }

        Shield other() {
            return switch (this) {
                case AURIC -> ASHEN;
                case ASHEN -> AURIC;
                case SPIRIT -> CRYSTAL;
                case CRYSTAL -> SPIRIT;
            };
        }
    }

    enum Dagger {
        TWILIGHT("Twilight", List.of("Twilight Dagger", "Mawdredge Dagger", "Deathripper Dagger"), Shield.SPIRIT, Shield.CRYSTAL),
        FIREDUST("Firedust", List.of("Firedust Dagger", "Kindlebane Dagger", "Pyrochaos Dagger"), Shield.ASHEN, Shield.AURIC);

        final String label;
        final List<String> names;
        final Shield first, second;

        Dagger(String label, List<String> names, Shield first, Shield second) {
            this.label = label;
            this.names = names;
            this.first = first;
            this.second = second;
        }

        Dagger other() {
            return this == TWILIGHT ? FIREDUST : TWILIGHT;
        }

        // the dagger whose two attunements take this shield
        static Dagger forShield(Shield s) {
            return s == Shield.SPIRIT || s == Shield.CRYSTAL ? TWILIGHT : FIREDUST;
        }

        static Dagger of(String itemName) {
            for (Dagger d : values()) for (String n : d.names) if (itemName.contains(n)) return d;
            return null;
        }
    }

    // a Hellion Shield on a mob: its attunement, the hits it still takes (the "♨" number of its name) and whose it is
    record Guard(Shield shield, String hits, String who) {}

    private static final Map<Mobs.Mob, Guard> SHIELDS = new HashMap<>();
    private static final Map<Dagger, Shield> attuned = new EnumMap<>(Dagger.class);
    // the card's lines: in a fight the shield, what to do and the boss, else only the daggers
    private static String shieldLine, actionLine, bossLine, idleLine;
    private static boolean nearBlaze;
    private static long lastPits;
    private static String pillar;
    private static long pillarSeen;
    private static int lastAnnounced = -1;
    // the demonlord itself, as the damage indicator reads it: its phase { phase, of, left, part } and health
    private static Mobs.Mob bossMob;
    private static int[] bossPhase;
    private static long bossHealth, bossSeen;

    private BlazeSlayer() {}

    // from skyhanni HellionShieldHelper.setHellionShield. who: "Boss", "Quazii" or "Typhoeus"
    static void setShield(Mobs.Mob mob, Shield s, String hits, String who) {
        if (s == null) SHIELDS.remove(mob);
        else SHIELDS.put(mob, new Guard(s, hits == null ? "" : hits, who));
    }

    static void setShield(Mobs.Mob mob, Shield s) {
        setShield(mob, s, "", "Boss");
    }

    // the damage indicator, on every read of the demonlord
    static void boss(Mobs.Mob mob, int[] phase, long health) {
        bossMob = mob;
        bossPhase = phase;
        bossHealth = health;
        bossSeen = System.currentTimeMillis();
    }

    // "Attuned: Spirit" in the lore
    private static void readDaggers(Minecraft mc) {
        for (ItemStack st : mc.player.getInventory().getNonEquipmentItems()) {
            Dagger d = Dagger.of(st.getHoverName().getString());
            if (d == null) continue;
            for (String line : LegacyText.lore(st)) {
                if (!line.contains("§7Attuned: ")) continue;
                if (line.contains(d.first.clean)) attuned.put(d, d.first);
                else if (line.contains(d.second.clean)) attuned.put(d, d.second);
            }
        }
    }

    private static Shield active(Dagger d) {
        return attuned.getOrDefault(d, d.first);
    }

    // the shield of the closest living one within 10 blocks
    private static Guard findNearest(Minecraft mc) {
        Guard best = null;
        double dist = 10;
        for (var e : SHIELDS.entrySet()) {
            var b = e.getKey().base;
            if (b.isRemoved() || Combat.health(b) <= 0) continue;
            double d = b.position().distanceTo(mc.player.position());
            if (d < dist) {
                dist = d;
                best = e.getValue();
            }
        }
        return best;
    }

    // what to do now for the shield in front of you: hit, right-click to switch the dagger's attunement, or the
    // other dagger. pure, for tests
    static String action(Dagger holding, Shield need, Map<Dagger, Shield> on, boolean ownsOther) {
        String wanted = need.chat + need.clean + "§7";
        Dagger right = Dagger.forShield(need);
        if (holding == null) return "§eHold your " + right.label + " Dagger §7(" + wanted + ")";
        if (holding == right) return on.getOrDefault(holding, holding.first) == need ? "§a§l✔ HIT" : "§eRight-click §7→ " + wanted;
        return (ownsOther ? "§cSwap to " : "§cNeeds a ") + right.label + " Dagger §7(" + wanted + ")";
    }

    // "Quazii: SPIRIT ♨ 5", the demonlord's own without a name
    static String shieldText(Guard g) {
        return (g.who().equals("Boss") ? "" : "§f" + g.who() + "§7: ") + g.shield().formatted + (g.hits().isEmpty() ? "" : " §7♨" + g.hits());
    }

    // "2/3 · 1.2M · Quazii + Typhoeus up". pure, for tests
    static String bossText(int[] phase, long health, List<String> demons, boolean pits) {
        List<String> parts = new ArrayList<>();
        if (phase != null) parts.add((phase[0] == 1 ? "§c" : phase[0] == phase[1] ? "§a" : "§e") + phase[0] + "/" + phase[1]);
        if (health > 0) parts.add("§f" + Combat.shortNumber(health));
        if (!demons.isEmpty()) parts.add("§d" + String.join(" + ", demons) + " up");
        if (pits) parts.add("§cFire Pits!");
        return parts.isEmpty() ? null : String.join(" §7· ", parts);
    }

    // out of a fight: each dagger you have and what it is on
    static String idleText(Map<Dagger, Shield> on, Dagger holding) {
        List<String> parts = new ArrayList<>();
        for (Dagger d : Dagger.values())
            if (on.containsKey(d) || d == holding) {
                Shield s = on.getOrDefault(d, d.first);
                parts.add("§f" + d.label + ": " + s.chat + s.clean);
            }
        return String.join(" §7· ", parts);
    }

    private static void tickDaggers(Minecraft mc) {
        Dagger holding = Dagger.of(mc.player.getMainHandItem().getHoverName().getString());
        if (mc.player.tickCount % 20 == 0) readDaggers(mc);
        if (mc.player.tickCount % 2 != 0) return;
        Guard near = findNearest(mc);
        if (holding == null && near == null) {
            shieldLine = actionLine = bossLine = idleLine = null;
            return;
        }
        if (near == null) {
            shieldLine = actionLine = bossLine = null;
            idleLine = idleText(attuned, holding);
            return;
        }
        Dagger right = Dagger.forShield(near.shield());
        shieldLine = shieldText(near);
        actionLine = action(holding, near.shield(), attuned, attuned.containsKey(right) || holding == right);
        long now = System.currentTimeMillis();
        boolean bossHere = bossMob != null && !bossMob.base.isRemoved() && now - bossSeen < 3000;
        List<String> demons = new ArrayList<>();
        for (var e : SHIELDS.entrySet())
            if (!e.getValue().who().equals("Boss") && !e.getKey().base.isRemoved() && Combat.health(e.getKey().base) > 0 && !demons.contains(e.getValue().who())) demons.add(e.getValue().who());
        bossLine = bossText(bossHere ? bossPhase : null, bossHere ? bossHealth : 0, demons, now - lastPits < 8000);
        idleLine = null;
    }

    // right click flips the attunement before the lore catches up
    private static boolean onItem(boolean right) {
        var mc = Minecraft.getInstance();
        if (!right || mc.player == null || !Features.on(DAGGERS)) return false;
        Dagger d = Dagger.of(mc.player.getMainHandItem().getHoverName().getString());
        if (d != null) attuned.put(d, active(d).other());
        return false;
    }

    private static void tickPillar(Minecraft mc) {
        if (mc.player.tickCount % 2 != 0) return;
        long now = System.currentTimeMillis();
        boolean fighting = SlayerApi.active() == SlayerApi.Type.INFERNO;
        for (ArmorStand a : mc.level.getEntitiesOfClass(ArmorStand.class, mc.player.getBoundingBox().inflate(24), ArmorStand::hasCustomName)) {
            Matcher m = PILLAR_NAME.matcher(LegacyText.of(a.getName(), true, false));
            if (!m.matches()) continue;
            pillar = m.group("seconds");
            pillarSeen = now;
            Matcher sb = SB_PILLAR.matcher(GameState.strip(a.getName().getString()));
            if (fighting && Combat.opt(PILLAR, "title") && sb.matches()) {
                int seconds = Integer.parseInt(sb.group(1));
                if (seconds <= 5 && seconds != lastAnnounced) {
                    lastAnnounced = seconds;
                    Combat.title("§5§l" + GameState.strip(a.getName().getString()), 15);
                    if (Combat.opt(PILLAR, "sound")) Combat.pling(1f);
                }
            }
            return;
        }
        if (now - pillarSeen > 500) {
            pillar = null;
            lastAnnounced = -1;
        }
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        SHIELDS.keySet().removeIf(m -> m.base.isRemoved());
        if (Features.on(DAGGERS)) tickDaggers(mc);
        else shieldLine = actionLine = bossLine = idleLine = null;
        if (Features.on(PILLAR)) tickPillar(mc);
        else pillar = null;
        if (mc.player.tickCount % 60 == 0) nearBlaze = DamageIndicator.distanceTo(ALL_BLAZES) < 10;
        if (Features.on(PITS) && mc.player.tickCount % 10 == 0 && System.currentTimeMillis() - lastPits < 2000 && SlayerApi.inBossFight() && DamageIndicator.spawned(LATE_BLAZES))
            mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1f, 0.8f);
    }

    // from skyhanni BlazeSlayerFirePitsWarning.onBossHealthChange
    private static void onHealth(DamageIndicator.Boss b, long last, long health, long max) {
        if (!Features.on(PITS) || !SlayerApi.inBossFight()) return;
        if (b.type != BossType.SLAYER_BLAZE_3 && b.type != BossType.SLAYER_BLAZE_4) return;
        double third = max * 0.33;
        if (health < third && last > third) {
            Combat.title("§cFire Pits!", 40);
            lastPits = System.currentTimeMillis();
        }
    }

    private static ChatBus.Result onChat(ChatBus.Line line) {
        if (!Combat.opt(DAGGERS, "hide_chat")) return ChatBus.PASS;
        String m = LegacyText.of(line.component());
        return ATTUNEMENT.matcher(m).matches() || m.equals("§cYour hit was reduced by Hellion Shield!") ? ChatBus.CANCEL : ChatBus.PASS;
    }

    private static void left() {
        SHIELDS.clear();
        shieldLine = actionLine = bossLine = idleLine = pillar = null;
        bossMob = null;
        nearBlaze = false;
        lastAnnounced = -1;
    }

    // in a fight: the shield to break, what to do now and how far the boss is. else one line with your daggers
    private static RichCard.Content daggerCard(String shield, String action, String boss, String idle) {
        List<RichCard.Line> lines = new ArrayList<>();
        if (shield != null) {
            lines.add(RichCard.Line.row("Shield", shield).raw());
            lines.add(RichCard.Line.row("Now", action).raw());
            if (boss != null) lines.add(RichCard.Line.row("Boss", boss).raw());
        } else if (idle != null) lines.add(RichCard.Line.row("Daggers", idle).raw());
        return new RichCard.Content("", lines);
    }

    private static List<HudElement.Row> daggerRows(String shield, String action, String boss, String idle) {
        List<HudElement.Row> rows = new ArrayList<>();
        if (shield != null) {
            rows.add(new HudElement.Row("Shield", shield, 0));
            rows.add(new HudElement.Row("Now", action, 0));
            if (boss != null) rows.add(new HudElement.Row("Boss", boss, 0));
        } else if (idle != null) rows.add(new HudElement.Row("Daggers", idle, 0));
        return rows;
    }

    private static final String SAMPLE_SHIELD = "§8§lASHEN §7♨8", SAMPLE_ACTION = "§eRight-click §7→ §eAuric§7", SAMPLE_BOSS = "§e2/3 §7· §f1.2M §7· §dQuazii + Typhoeus up";

    private static final HudElement DAGGER_CARD = new RichCard(DAGGERS, "Inferno Demonlord", "Slayer", Zone.BOTTOM_CENTER, 42, DAGGERS) {
        @Override public boolean visible() {
            return shieldLine != null || idleLine != null;
        }

        @Override protected Content live() {
            return daggerCard(shieldLine, actionLine, bossLine, idleLine);
        }

        @Override protected Content sample() {
            return daggerCard(SAMPLE_SHIELD, SAMPLE_ACTION, SAMPLE_BOSS, null);
        }

        @Override protected List<Row> classicRows() {
            return daggerRows(shieldLine, actionLine, bossLine, idleLine);
        }

        @Override protected List<Row> classicDemo() {
            return daggerRows(SAMPLE_SHIELD, SAMPLE_ACTION, SAMPLE_BOSS, null);
        }
    };

    private static RichCard.Content pillarCard(String seconds) {
        return new RichCard.Content("", List.of(RichCard.Line.row("Fire Pillar", "§b" + seconds + "s  §c8 hits").raw()));
    }

    private static final HudElement PILLAR_CARD = new RichCard(PILLAR, "Fire Pillar", "Slayer", Zone.BOTTOM_CENTER, 43, PILLAR) {
        @Override public boolean visible() {
            return pillar != null;
        }

        @Override public String heading() {
            return "";
        }

        @Override protected Content live() {
            return pillar == null ? new Content("", List.of()) : pillarCard(pillar);
        }

        @Override protected Content sample() {
            return pillarCard("5");
        }

        @Override protected List<Row> classicRows() {
            return pillar == null ? List.of() : List.of(new Row("Fire Pillar", pillar + "s", Theme.current().bad()));
        }

        @Override protected List<Row> classicDemo() {
            return List.of(new Row("Fire Pillar", "5s", Modern.BAD));
        }
    };

    static void register() {
        Features.add(new Feature(COLORED, "Slayer", "Hellion shield colours", "An Inferno Demonlord and its demons glow in the colour of their shield, and it is written over them.", "Skyblocker: Attunement Highlights · SkyHanni: Colored Mobs").when(Combat::sb));
        Feature daggers = Features.add(new Feature(DAGGERS, "Slayer", "Blaze daggers", "Near an Inferno Demonlord or its demons: the shield to break and the hits it takes, what to do now (hit, right-click or the other dagger) and the boss's phase. With a dagger in hand and no shield near, what each dagger is on.", "SkyHanni: Blaze Daggers").when(Combat::sb)
                .option(Option.bool("blaze_daggers.hide_chat", "Hide the chat lines", "'Strike using the...' and 'Your hit was reduced...'.", false)));
        ChatBus.register(ChatBus.FILTER, DAGGERS, daggers, BlazeSlayer::onChat);
        Features.add(new Feature(PITS, "Slayer", "Fire Pits warning", "A title and a sound when an Inferno Demonlord III or IV falls under a third of its health.", "SkyHanni: Fire Pits").when(Combat::sb));
        Features.add(new Feature(PILLAR, "Slayer", "Fire Pillar", "The seconds of a Fire Pillar near you, and a title for the last five when it is your slayer.", "SkyHanni: Pillar Display · Skyblocker: Fire Pillar Countdown").when(() -> Combat.island("CRIMSON_ISLE"))
                .option(Option.bool("blaze_fire_pillar.title", "Countdown title", "", true))
                .option(Option.bool("blaze_fire_pillar.sound", "Countdown sound", "", true)));
        Features.add(new Feature(CLEAR, "Slayer", "Clear view near the Demonlord", "Hides all particles and fireballs within ten blocks of an Inferno Demonlord.", "SkyHanni: Clear View").when(Combat::sb).defaultOff());
        CombatMarks.particles(() -> Features.on(CLEAR) && nearBlaze, (type, x, y, z) -> true);
        CombatMarks.hiding(() -> Features.on(CLEAR) && nearBlaze, e -> e instanceof Fireball);
        CombatMarks.glowing(mark -> {
            if (!Features.on(COLORED)) return;
            for (var e : SHIELDS.entrySet()) CombatMarks.seenGlow(mark, e.getKey().base, e.getValue().shield().rgb);
            for (DamageIndicator.Boss b : DamageIndicator.bosses())
                if (java.util.Arrays.asList(ALL_BLAZES).contains(b.type) && Combat.tagWith(b.entity(), 3, "IMMUNE") != null) CombatMarks.seenGlow(mark, b.entity(), 0xFF0000);
        });
        Features.add(new Feature("blaze_tick", "Slayer", "Inferno Demonlord background", "Keeps the Inferno Demonlord helpers running.", "").alwaysOn().when(Combat::sb).tick(BlazeSlayer::tick).left(BlazeSlayer::left));
        DamageIndicator.onHealthChange(BlazeSlayer::onHealth);
        Interactions.onItemClick(BlazeSlayer::onItem);
        HudLayout.add(DAGGER_CARD);
        HudLayout.add(PILLAR_CARD);
    }
}
