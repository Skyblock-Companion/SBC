// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.ui;

import io.muzy.sbc.core.Config;
import io.muzy.sbc.feature.Feature;
import io.muzy.sbc.feature.Features;
import io.muzy.sbc.ui.hud.HudElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// lays out the hud. cards say their zone, size and if they have anything to show
// bars sit on the hotbar, small plates and the pet next to it, the rest stacks in the corners
public final class HudLayout {
    public enum Zone { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT, HOTBAR_LEFT, HOTBAR_RIGHT }

    // one card as placed right now (screen px, scaled). element null = the old vitals frame slot
    public static final class Placed {
        public final String id, title;
        public final HudElement element;
        public int x, y, w, h;
        public float scale;
        public boolean visible, pinned;
        // kept wider than its content, see steadyWidth
        boolean held;

        Placed(String id, String title, HudElement element) {
            this.id = id;
            this.title = title;
            this.element = element;
        }

        public boolean contains(double mx, double my) {
            return mx >= x && my >= y && mx < x + w && my < y + h;
        }
    }

    private static final List<HudElement> ELEMENTS = new ArrayList<>();
    private static final Map<Zone, Integer> BOTTOM = new EnumMap<>(Zone.class);
    private static final Map<String, long[]> MEAS = new HashMap<>();
    private static final int GAP = 6;
    public static final float MIN_SCALE = 0.5f, MAX_SCALE = 2.5f;
    private HudLayout() {}

    public static void add(HudElement e) {
        ELEMENTS.removeIf(x -> x.id.equals(e.id));
        ELEMENTS.add(e);
        ELEMENTS.sort(Comparator.comparingInt((HudElement x) -> x.priority));
        Feature f = e.feature();
        if (f != null && f.option("show") == null)
            f.option(io.muzy.sbc.feature.Option.choice(f.id + ".show", "Show", "When needed: only with something to show. Always: kept on screen. Never: hidden while the feature stays on.", "When needed", "When needed", "Always", "Never"));

        // a card that belongs in another one goes there as soon as both are here
        if (io.muzy.sbc.ui.hud.HudMerges.involves(e.id)) io.muzy.sbc.ui.hud.HudMerges.link();
    }

    public static List<HudElement> elements() {
        return ELEMENTS;
    }

    public static HudElement element(String id) {
        for (HudElement e : ELEMENTS) if (e.id.equals(id)) return e;
        return null;
    }

    // screen y under the last card of a zone, 0 = empty. valid after render
    public static int bottom(Zone z) {
        return BOTTOM.getOrDefault(z, 0);
    }

    // --- per card prefs ---

    public static java.util.Map<String, float[]> prefs() {
        return Config.I.hudPrefs;
    }

    public static java.util.Map<String, int[]> nudges() {
        return Config.I.zoneNudge;
    }

    private static float[] pref(String id, boolean create) {
        float[] p = prefs().get(id);
        if (p == null && create) {
            p = new float[]{0, 0, 0, defaultScale(id)};
            prefs().put(id, p);
        }
        return p;
    }

    private static float defaultScale(String id) {
        HudElement e = element(id);
        return e == null ? 1f : e.defaultScale();
    }

    public static float scaleOf(String id) {
        float[] p = pref(id, false);
        return p == null || p.length < 4 ? defaultScale(id) : Math.max(MIN_SCALE, Math.min(MAX_SCALE, p[3]));
    }

    // corner text size, ~3/4 of the game text. picked per gui scale so a font pixel is 1.5 or a whole number of screen px
    // any other ratio makes the letters uneven
    public static float infoScale() {
        return infoScale(guiScale());
    }

    private static int guiScale() {
        if (previewGui > 0) return previewGui;
        try {
            return net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale();
        } catch (Throwable t) {
            return 2;
        }
    }

    static float infoScale(int gui) {
        if (gui <= 1) return 1f;
        return Math.round(gui * 0.72f * 2) / 2f / gui;
    }

    // when stuff doesnt fit the biggest sizes shrink first, one clean step at a time like infoScale. so the
    // scoreboard gives way before the small ones
    static float nextLimit(float limit) {
        return Math.max(1f, (float) Math.ceil(limit * 2 - 1.001f) / 2f);
    }

    private static final long HOLD_MS = 8000;
    private static final Map<String, long[]> HELD = new HashMap<>();

    // grows at once, narrows after a while, so a timer going 10m 0s -> 9m 59s doesnt make the whole column breathe
    // only for cards that can draw at any width, the editor always measures fresh
    private static int steadyWidth(HudElement e, int measured, boolean editing) {
        if (editing || !e.stretchable()) return measured;
        long[] held = HELD.computeIfAbsent(e.id, k -> new long[2]);
        long now = System.currentTimeMillis();
        if (measured >= held[0] || now - held[1] > HOLD_MS) {
            held[0] = measured;
            held[1] = now;
        }
        return (int) held[0];
    }

    // scoreboard size, closer to the game text, same pixel grid
    public static float largeScale() {
        return largeScale(guiScale());
    }

    static float largeScale(int gui) {
        if (gui <= 1) return 1f;
        return Math.round(gui * 0.9f * 2) / 2f / gui;
    }

    // p[0]: 0 = arranges itself, 1 = at p[1], p[2] from the top left (how older versions saved it), 2 = held to the
    // edges it is nearest to, so it stays there on any window size or gui scale: p[4] and p[5] say which (0 left or
    // top, 1 middle, 2 right or bottom), p[1] and p[2] are the gap to them
    public static boolean pinned(String id) {
        float[] p = pref(id, false);
        return p != null && p.length >= 3 && p[0] > 0;
    }

    // where a moved card of this size goes on a screen this big
    public static int pinX(String id, int sw, int w) {
        float[] p = pref(id, true);
        return p[0] == 2 && p.length >= 6 ? fromEdge(p[1], (int) p[4], w, sw) : Math.round(p[1]);
    }

    public static int pinY(String id, int sh, int h) {
        float[] p = pref(id, true);
        return p[0] == 2 && p.length >= 6 ? fromEdge(p[2], (int) p[5], h, sh) : Math.round(p[2]);
    }

    // at x, y from the top left whatever the screen, like older versions saved it
    public static void pin(String id, int x, int y) {
        float[] p = pref(id, true);
        p[0] = 1;
        p[1] = x;
        p[2] = y;
    }

    public static void pin(String id, int x, int y, int w, int h, int sw, int sh) {
        float[] p = pref(id, true);
        if (p.length < 6) {
            float[] more = java.util.Arrays.copyOf(p, 6);
            if (p.length < 4) more[3] = defaultScale(id);
            p = more;
            prefs().put(id, p);
        }
        int ex = nearestEdge(x, w, sw), ey = nearestEdge(y, h, sh);
        p[0] = 2;
        p[1] = gapTo(ex, x, w, sw);
        p[2] = gapTo(ey, y, h, sh);
        p[4] = ex;
        p[5] = ey;
    }

    // thirds of the screen: a card in the left third keeps its gap to the left, in the right third to the right,
    // in between its middle stays the same distance from the middle
    static int nearestEdge(int at, int size, int screen) {
        float mid = at + size / 2f;
        if (mid < screen / 3f) return 0;
        if (mid > screen * 2 / 3f) return 2;
        return 1;
    }

    static float gapTo(int edge, int at, int size, int screen) {
        return switch (edge) {
            case 0 -> at;
            case 2 -> screen - at - size;
            default -> at + size / 2f - screen / 2f;
        };
    }

    static int fromEdge(float gap, int edge, int size, int screen) {
        return Math.round(switch (edge) {
            case 0 -> gap;
            case 2 -> screen - gap - size;
            default -> screen / 2f + gap - size / 2f;
        });
    }

    // back to automatic: it arranges itself again, its size stays
    public static void unpin(String id) {
        float[] p = pref(id, false);
        if (p != null && p.length >= 3) p[0] = 0;
    }

    public static void setScale(String id, float s) {
        pref(id, true)[3] = Math.round(Math.max(MIN_SCALE, Math.min(MAX_SCALE, s)) * 20) / 20f;
    }

    public static void reset(String id) {
        prefs().remove(id);
    }

    public static void resetAll() {
        prefs().clear();
        Config.I.hudAll = 1f;
        Config.I.hudScale = 1f;
        Config.I.hudX = 6;
        nudges().clear();
    }

    public static void setAll(float s) {
        Config.I.hudAll = Math.round(Math.max(0.5f, Math.min(2f, s)) * 20) / 20f;
    }

    public static String titleOf(String id) {
        HudElement e = element(id);
        if (e != null) return e.title;
        return id.equals("vitals") ? "Health, mana and hotbar" : id;
    }

    // --- measuring and placing ---

    private static boolean shows(HudElement e) {
        try {
            if (!e.demo && io.muzy.sbc.areas.FishingView.hides(e.id)) return false;
            return e.shows();
        } catch (Throwable t) {
            return false;
        }
    }

    // cards that had something to say since the editor opened. they stay then, so none goes away while you drag it
    private static final java.util.Set<String> UP = new java.util.HashSet<>();
    private static final Map<String, Long> UP_ASKED = new HashMap<>();

    public static void editorOpened() {
        UP.clear();
        UP_ASKED.clear();
    }

    // does it show in the game right now, asked with its real content and not the editors examples
    private static boolean upNow(HudElement e) {
        if (UP.contains(e.id)) return true;
        long now = System.currentTimeMillis();
        Long asked = UP_ASKED.get(e.id);
        if (asked != null && now - asked < 500) return false;
        UP_ASKED.put(e.id, now);
        e.demo = false;
        try {
            if (shows(e)) UP.add(e.id);
        } finally {
            e.demo = true;
        }
        return UP.contains(e.id);
    }

    // visible / w / h re-read ~10x a sec, not every frame
    private static long[] measure(HudElement e, boolean fresh) {
        long[] m = MEAS.computeIfAbsent(e.id, k -> new long[4]);
        long now = System.currentTimeMillis();
        if (fresh || now - m[0] > 100) {
            m[0] = now;
            m[1] = shows(e) ? 1 : 0;
            // only measure cards that are on screen (or in the editor). measuring builds all the content
            // and doing it for every card, shown or not, costs more than the whole hud
            if (m[1] == 0 && !e.demo) {
                m[2] = m[3] = 0;
                return m;
            }
            try {
                // with the members it carries under its own lines
                m[2] = e.wholeWidth();
                m[3] = e.wholeHeight();
            } catch (Throwable t) {
                m[1] = 0;
                m[2] = m[3] = 0;
            }
        }
        return m;
    }

    private static int[] nudge(Zone z) {
        int[] n = nudges().get(z.name());
        return n == null || n.length < 2 ? new int[]{0, 0} : n;
    }

    // on = every card of every island in the editor
    public static boolean editorAllIslands;
    // null = this island or everything
    public static HudGroups.Group editorGroup;
    // gap between the stacks above the hotbar, and between the hotbar and the first one
    private static final int BOTTOM_GAP = 2;
    private static final Map<String, Integer> COLUMNS = new HashMap<>();
    private static String columnsFor = "";
    // the side cards last shown, and when cards last got a try at going home
    private static String sidesShown = "";
    private static long homeAt;
    private static final long HOME_MS = 5000;

    // tests only: just these cards in the editor (whole screen pictures)
    static java.util.Set<String> previewOnly;
    // tests only: gui scale (0 = window) + chat size at rest (null = the games)
    static int previewGui;
    static int[] previewChat;
    static boolean previewShrink;

    // right on the hotbar unless some vanilla thing is still in between
    private static int hotbarStackBase(int sw, int sh) {
        if (previewOnly != null) return sh - 22 - BOTTOM_GAP;
        if (!io.muzy.sbc.ui.hud.BarsElement.hidesVanilla()) return sh - 60; // hearts, hunger, armor
        if (!io.muzy.sbc.ui.hud.SkillElement.hidesXpBar()) return sh - 36; // xp bar + its number
        return sh - 22 - BOTTOM_GAP;
    }

    // how far up the vanilla item name + action bar text must go to not sit on our bars. valid after one layout pass
    public static int vanillaTextLift(int sh) {
        if (!(io.muzy.sbc.core.GameState.inSkyBlock || io.muzy.sbc.SbcMod.DEV)) return 0;
        int top = bottom(Zone.BOTTOM_CENTER);
        if (top <= 0) return 0;
        return Math.max(0, sh - 50 - (top - BOTTOM_GAP));
    }

    // normally only cards with something to show. editing = all that belong here, empty ones get demo content
    private static List<Placed> lastLayout;
    private static int lastW, lastH;
    private static long lastAt;
    private static float lastAll, lastScale;

    // while playing we reuse the last 50ms result. sizes only get measured every 100ms anyway so doing it every
    // frame was the same answer for free lag
    public static List<Placed> layout(int sw, int sh, boolean editing) {
        if (editing || previewOnly != null) return work(sw, sh, editing);
        long now = System.currentTimeMillis();
        if (lastLayout != null && sw == lastW && sh == lastH && now - lastAt < 50 && lastAll == Config.I.hudAll && lastScale == Config.I.hudScale) return lastLayout;
        lastLayout = work(sw, sh, false);
        lastW = sw;
        lastH = sh;
        lastAt = now;
        lastAll = Config.I.hudAll;
        lastScale = Config.I.hudScale;
        return lastLayout;
    }

    private static List<Placed> work(int sw, int sh, boolean editing) {
        List<Placed> out = new ArrayList<>();
        float all = Config.I.hudAll;
        int[] ndL = nudge(Zone.TOP_LEFT), ndR = nudge(Zone.TOP_RIGHT);
        // bottom left stack starts above chat so nothing lands on the chat lines
        int chatH = 0, chatRestH = 0, chatW = 0;
        try {
            var mc = net.minecraft.client.Minecraft.getInstance();
            boolean focused = mc.gui.screen() instanceof net.minecraft.client.gui.screens.ChatScreen;
            double chatScale = mc.options.chatScale().get();
            double hv = focused ? mc.options.chatHeightFocused().get() : mc.options.chatHeightUnfocused().get();
            chatH = (int) Math.ceil(net.minecraft.client.gui.components.ChatComponent.getHeight(hv) * chatScale);
            // keep the sides clear of chat at rest, opening chat for a sec shouldnt shuffle the screen
            chatRestH = (int) Math.ceil(net.minecraft.client.gui.components.ChatComponent.getHeight(mc.options.chatHeightUnfocused().get()) * chatScale);
            chatW = (int) Math.ceil(net.minecraft.client.gui.components.ChatComponent.getWidth(mc.options.chatWidth().get()) * chatScale) + 8;
        } catch (Throwable ignored) {
        }
        if (previewChat != null) {
            chatH = chatRestH = previewChat[0];
            chatW = previewChat[1];
        }
        List<HudPacker.Rect> taken = new ArrayList<>();
        taken.add(new HudPacker.Rect(0, sh - 40 - chatRestH, chatW, chatRestH + 40));
        taken.add(new HudPacker.Rect(sw / 2 - 93, sh - 24, 186, 24));
        int blY = sh - 40 - chatH, bcY = hotbarStackBase(sw, sh), brY = sh - 4;
        // next to the hotbar. offhand slot stays free when somethings in it
        int hotbarLeft = sw / 2 - 91 - 3 - (offhandShown() ? 29 : 0), hotbarRight = sw / 2 + 91 + 3;
        boolean anyB = false, anyC = false;
        List<Placed> sides = new ArrayList<>(), corner = new ArrayList<>(), parts = new ArrayList<>();
        for (HudElement e : ELEMENTS) {
            e.demo = editing;
            e.forcedWidth = 0;
            if (previewOnly != null && !previewOnly.contains(e.id)) continue;
            // its lines are in its host card
            if (editing && e.folded()) continue;
            long[] m = measure(e, editing);
            boolean vis = m[1] == 1;
            if (!vis && !editing) continue;
            if (previewOnly == null) {
                if (editing && e.feature() != null && !e.feature().enabled()) continue;
                if (editing && editorGroup != null) {
                    if (!HudGroups.shows(editorGroup, e, vis || e.active())) continue;
                } else if (editing && !editorAllIslands && !(e.active() && (HudGroups.belongsHere(e) || upNow(e)))) continue;
            }
            int wd = (int) m[2], ht = (int) m[3];
            if (wd <= 0) wd = 120;
            if (ht <= 0) ht = 40;
            float sc = (e.zone == Zone.TOP_LEFT ? Config.I.hudScale : 1f) * all * scaleOf(e.id);
            Placed p = new Placed(e.id, e.title, e);
            if ((e.zone == Zone.TOP_LEFT || e.zone == Zone.TOP_RIGHT) && !pinned(e.id)) {
                int steady = steadyWidth(e, wd, editing);
                p.held = steady != wd;
                wd = steady;
            }
            p.visible = vis;
            p.scale = sc;
            p.w = Math.max(8, Math.round(wd * sc));
            p.h = Math.max(8, Math.round(ht * sc));
            if (pinned(e.id)) {
                p.pinned = true;
                p.x = Math.max(-p.w + 24, Math.min(sw - 24, pinX(e.id, sw, p.w)));
                p.y = Math.max(-p.h + 12, Math.min(sh - 12, pinY(e.id, sh, p.h)));
                taken.add(new HudPacker.Rect(p.x, p.y, p.w, p.h));
            } else if (e.homeAt(sw, sh) != null) {
                if (!editing) continue;
                int[] home = e.homeAt(sw, sh);
                p.x = home[0];
                p.y = home[1];
            } else if (e.partOf() != null) {
                // at home its drawn by its own card, the editor just needs to know where to grab it
                if (!editing) continue;
                parts.add(p);
            } else {
                switch (e.zone) {
                    case TOP_LEFT, TOP_RIGHT -> sides.add(p);
                    case BOTTOM_LEFT -> {
                        blY -= p.h;
                        p.x = 8;
                        p.y = blY;
                        blY -= GAP;
                        anyB = true;
                        taken.add(new HudPacker.Rect(p.x, p.y, p.w, p.h));
                    }
                    case BOTTOM_CENTER -> {
                        // hotbar width, stacking up from it
                        bcY -= p.h;
                        p.x = sw / 2 - p.w / 2;
                        p.y = bcY;
                        bcY -= BOTTOM_GAP;
                        anyC = true;
                        taken.add(new HudPacker.Rect(p.x, p.y, p.w, p.h));
                    }
                    case BOTTOM_RIGHT -> corner.add(p);
                    case HOTBAR_LEFT -> {
                        hotbarLeft -= p.w;
                        p.x = hotbarLeft;
                        p.y = sh - p.h;
                        hotbarLeft -= 3;
                        taken.add(new HudPacker.Rect(p.x, p.y, p.w, p.h));
                    }
                    case HOTBAR_RIGHT -> {
                        if (hotbarRight + p.w > sw - 4) { // no room next to the hotbar on a narrow window
                            corner.add(p);
                            break;
                        }
                        p.x = hotbarRight;
                        p.y = sh - p.h;
                        hotbarRight += p.w + 3;
                        taken.add(new HudPacker.Rect(p.x, p.y, p.w, p.h));
                    }
                }
            }
            out.add(p);
        }
        // free corner like chat on the other side. narrow screen = above whatever is next to the hotbar
        // the right column goes first, if it reaches down this far the corner moves next to it
        int columnH = 4, columnW = 0;
        for (Placed p : sides) {
            if (p.element.zone != Zone.TOP_RIGHT) continue;
            columnH += p.h + HudPacker.GAP;
            columnW = Math.max(columnW, p.w);
        }
        for (Placed p : corner) {
            p.x = sw - p.w - 4;
            int beside = sw - 4 - columnW - HudPacker.GAP - p.w;
            if (columnH > brY - p.h && columnH <= sh && beside > sw / 2 + 95) p.x = beside;
            brY -= p.h;
            for (HudPacker.Rect r : taken) if (r.hits(p.x, brY, p.w, p.h)) brY = Math.min(brY, r.y() - HudPacker.GAP - p.h);
            p.y = brY;
            brY -= HudPacker.GAP;
            taken.add(new HudPacker.Rect(p.x, p.y, p.w, p.h));
        }
        for (Placed p : parts) {
            for (Placed o : out) {
                if (o.element != p.element.partOf()) continue;
                int[] at = p.element.partAt();
                p.x = o.x + Math.round(at[0] * o.scale);
                p.y = o.y + Math.round(at[1] * o.scale);
                break;
            }
        }
        int bottomL = 0, bottomR = 0;
        // the player card keeps the top left corner at its own size: the other cards pack around it, so it never moves
        // when one comes or goes
        for (java.util.Iterator<Placed> it = sides.iterator(); it.hasNext(); ) {
            Placed p = it.next();
            if (!p.id.equals("playercard") || p.element.zone != Zone.TOP_LEFT) continue;
            it.remove();
            p.x = Config.I.hudX - 2 + ndL[0];
            p.y = 4 + ndL[1];
            taken.add(new HudPacker.Rect(p.x, p.y, p.w, p.h));
            bottomL = p.y + p.h + HudPacker.GAP;
            break;
        }
        if (!sides.isEmpty()) {
            String size = sw + "x" + sh + " " + all + " " + Config.I.hudScale + " " + Config.I.hudX + " " + ndL[0] + "," + ndL[1] + " " + ndR[0] + "," + ndR[1] + " " + io.muzy.sbc.core.GameState.island;
            if (!size.equals(columnsFor)) {
                columnsFor = size;
                COLUMNS.clear();
            }
            // right sides own cards first, the ones spilling over from the left go under them
            sides.sort(Comparator.comparing((Placed p) -> p.element.zone != Zone.TOP_RIGHT));
            List<Side> in = new ArrayList<>();
            StringBuilder set = new StringBuilder();
            for (Placed p : sides) {
                in.add(new Side(p.id, p.element.zone == Zone.TOP_RIGHT, p.w, p.h, p.scale, p.element.stretchable()));
                set.append(p.id).append(' ');
            }
            // a card came or went, or a while passed: see if the ones that moved out fit back home
            boolean home = false;
            if (!editing) {
                long now = System.currentTimeMillis();
                home = !set.toString().equals(sidesShown) || now - homeAt > HOME_MS;
                if (home) {
                    sidesShown = set.toString();
                    homeAt = now;
                }
            }
            int gui = Math.max(1, guiScale());
            int[] corners = {Config.I.hudX - 2 + ndL[0], 4 + ndL[1], sw - 4 + ndR[0], 4 + ndR[1]};
            Packed packed = packSides(sw, sh, corners, taken, in, gui, !editing || previewShrink, editing ? null : COLUMNS, home);
            for (int i = 0; i < sides.size(); i++) {
                Placed p = sides.get(i);
                HudPacker.Box b = packed.boxes.get(i);
                p.x = b.x;
                p.y = b.y;
                p.w = b.w;
                p.h = b.h;
                p.scale = Math.min(p.scale, packed.limit / gui);
                if (b.stretched || p.held) p.element.forcedWidth = Math.round(b.w / p.scale);
            }
            bottomL = Math.max(bottomL, packed.packer.bottom(false));
            bottomR = packed.packer.bottom(true);
        }
        BOTTOM.clear();
        if (bottomL > 0) BOTTOM.put(Zone.TOP_LEFT, bottomL);
        if (bottomR > 0) BOTTOM.put(Zone.TOP_RIGHT, bottomR);
        if (anyB) BOTTOM.put(Zone.BOTTOM_LEFT, blY + GAP);
        if (anyC) BOTTOM.put(Zone.BOTTOM_CENTER, bcY + BOTTOM_GAP);
        return out;
    }

    // one corner card going into the packer, screen px at its own size
    record Side(String id, boolean right, int w, int h, float scale, boolean stretch) {}

    // the pass that got used
    record Packed(HudPacker packer, List<HudPacker.Box> boxes, float limit, boolean fits) {}

    private static Packed pass(int sw, int sh, int[] corners, List<HudPacker.Rect> taken, List<Side> sides, int gui, float limit, Map<String, Integer> cols) {
        HudPacker packer = new HudPacker(sw, sh, corners[0], corners[1], corners[2], corners[3], taken);
        List<HudPacker.Box> boxes = new ArrayList<>();
        for (Side s : sides) {
            float k = Math.min(s.scale(), limit / gui) / s.scale();
            boxes.add(new HudPacker.Box(s.id(), s.right(), Math.round(s.w() * k), Math.round(s.h() * k), s.stretch()));
        }
        boolean fits = packer.pack(boxes, cols);
        return new Packed(packer, boxes, limit, fits);
    }

    // packs the corner cards, the biggest shrink a clean step at a time when they dont fit
    // memory = the column each card was in last time (null = not used). each pass works on a copy, only the pass
    // that gets used is kept, so a failed one cant leave cards in odd columns. home = also try without it and take
    // that when it fits, so cards that had to move out come back
    static Packed packSides(int sw, int sh, int[] corners, List<HudPacker.Rect> taken, List<Side> sides, int gui, boolean mayShrink, Map<String, Integer> memory, boolean home) {
        float top = 0;
        for (Side s : sides) top = Math.max(top, s.scale() * gui);
        for (float limit = top; ; limit = nextLimit(limit)) {
            // shrunk passes start fresh, the columns were picked at full size
            Map<String, Integer> cols = memory != null && limit == top ? new HashMap<>(memory) : null;
            Packed p = pass(sw, sh, corners, taken, sides, gui, limit, cols);
            if (cols != null && (home || !p.fits())) {
                Map<String, Integer> fresh = new HashMap<>();
                Packed f = pass(sw, sh, corners, taken, sides, gui, limit, fresh);
                if (f.fits()) {
                    p = f;
                    cols = fresh;
                }
            }
            if (!p.fits() && mayShrink && limit > 1f) continue;
            if (memory != null) {
                if (cols != null) {
                    memory.clear();
                    memory.putAll(cols);
                }
                // a card that is not shown now starts fresh when it comes back
                java.util.Set<String> shown = new java.util.HashSet<>();
                for (Side s : sides) shown.add(s.id());
                memory.keySet().retainAll(shown);
            }
            return p;
        }
    }

    // the editors demo sizes and columns shouldnt outlive it
    public static void editorClosed() {
        MEAS.clear();
        HELD.clear();
        COLUMNS.clear();
        columnsFor = "";
        sidesShown = "";
        lastLayout = null;
    }

    public static void render(Ui ui, GuiGraphicsExtractor g, int sw) {
        render(ui, g, sw, g.guiHeight());
    }

    public static void render(Ui ui, GuiGraphicsExtractor g, int sw, int sh) {
        render(ui, g, sw, sh, false);
    }

    // cards that belong inside a menu (only drawn over container screens)
    public static final java.util.Set<String> MENU_ELEMENTS = java.util.Set.of("hoppity_cf_stats", "hoppity_collection", "stray_tracker", "cf_stray_timer", "cf_reminder");

    public static void render(Ui ui, GuiGraphicsExtractor g, int sw, int sh, boolean editing) {
        render(ui, g, sw, sh, editing, false);
    }

    private static boolean offhandShown() {
        try {
            var player = net.minecraft.client.Minecraft.getInstance().player;
            return player != null && !player.getOffhandItem().isEmpty();
        } catch (Throwable t) {
            return false;
        }
    }

    // x, y, when it showed up, when it was last drawn
    private static final Map<String, double[]> MOTION = new HashMap<>();
    private static final double APPEAR_MS = 180, EASE_MS = 70, COME_BACK_MS = 3000, SLIDE = 10;

    // index 2 = how visible
    private static float[] motion(Placed p) {
        long now = System.currentTimeMillis();
        double[] m = MOTION.get(p.id);
        if (m == null || now - m[3] > COME_BACK_MS) {
            // just showed up, slides in from its own side
            Zone z = p.element.zone;
            double dx = z == Zone.TOP_LEFT ? -SLIDE : z == Zone.TOP_RIGHT || z == Zone.BOTTOM_RIGHT ? SLIDE : 0;
            double dy = z == Zone.BOTTOM_CENTER || z == Zone.HOTBAR_LEFT || z == Zone.HOTBAR_RIGHT ? SLIDE / 2 : 0;
            m = new double[]{p.x + dx, p.y + dy, now, now};
            MOTION.put(p.id, m);
        }
        double k = 1 - Math.exp(-(now - m[3]) / EASE_MS);
        m[0] += (p.x - m[0]) * k;
        m[1] += (p.y - m[1]) * k;
        if (Math.abs(p.x - m[0]) < 0.5) m[0] = p.x;
        if (Math.abs(p.y - m[1]) < 0.5) m[1] = p.y;
        m[3] = now;
        return new float[]{(float) m[0], (float) m[1], (float) Math.min(1, (now - m[2]) / APPEAR_MS)};
    }

    // a card slid or faded this frame, so draw the hud fresh next frame instead of replaying
    public static boolean moving;

    public static void render(Ui ui, GuiGraphicsExtractor g, int sw, int sh, boolean editing, boolean menuOnly) {
        moving = false;
        for (Placed p : layout(sw, sh, editing)) {
            HudElement e = p.element;
            if (e == null) continue;
            boolean menuEl = MENU_ELEMENTS.contains(e.id);
            if (!editing && (menuOnly ? !menuEl && !Config.I.hudInInventory : menuEl)) continue;
            // each card on its own frame layer. placing a piece means checking every piece in its layer
            // one layer for all cards = every rect checked against all the others. cards never overlap so it looks the same
            g.nextStratum();
            ui.newLayer();
            float[] at = editing || p.pinned || !Config.I.hudAnimations ? new float[]{p.x, p.y, 1f} : motion(p);
            if (at[2] < 1f || at[0] != p.x || at[1] != p.y) moving = true;
            var pose = g.pose();
            pose.pushMatrix();
            pose.translate(at[0], at[1]);
            pose.scale(p.scale, p.scale);
            ui.resetText();
            ui.opacity = at[2];
            long t0 = io.muzy.sbc.core.Perf.begin();
            Feature f = e.feature();
            if (f != null) Features.guard(f, () -> e.drawWhole(ui, g, 0, 0));
            else {
                try {
                    e.drawWhole(ui, g, 0, 0);
                } catch (Throwable t) {
                    io.muzy.sbc.SbcMod.LOG.warn("HUD element {} failed", e.id, t);
                }
            }
            if (io.muzy.sbc.core.Perf.enabled) io.muzy.sbc.core.Perf.end("hud:" + e.id, t0);
            ui.opacity = 1f;
            pose.popMatrix();
        }
    }
}
