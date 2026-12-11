// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.ui.hud;

import io.muzy.sbc.rift.RichCard;
import io.muzy.sbc.ui.HudLayout.Zone;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.Locale;

// the status bars hide the game's hearts, hunger, armor and air. the air bubbles say how long you can stay under
// water, so while the bars hide them this card shows it instead: only once air starts running out
public final class AirCard extends RichCard {
    public static final AirCard I = new AirCard();
    private static final int AIR = 0xFF55C8FF, LOW = 0xFFFF5555;

    private AirCard() {
        super("air", "Air", "HUD", Zone.BOTTOM_CENTER, 41, "bars");
    }

    // {air, max} while it runs out with the vanilla bubbles hidden, else null
    private static int[] air() {
        var p = Minecraft.getInstance().player;
        if (p == null || !BarsElement.hidesVanilla()) return null;
        int air = p.getAirSupply(), max = p.getMaxAirSupply();
        return max > 0 && air < max ? new int[]{Math.max(0, air), max} : null;
    }

    // "7.5s" of air left: a bubble is 30 ticks, the whole bar 15 seconds without Respiration. pure, for tests
    static String seconds(int air) {
        return String.format(Locale.ROOT, "%.1fs", Math.max(0, air) / 20.0);
    }

    private static Content card(int air, int max) {
        double left = max <= 0 ? 0 : (double) air / max;
        int color = left < 0.3 ? LOW : AIR;
        return new Content("", List.of(Line.row("Air", (left < 0.3 ? "§c" : "§b") + seconds(air)).raw().meter(left, color)));
    }

    @Override
    public boolean visible() {
        return air() != null;
    }

    @Override
    protected Content live() {
        int[] a = air();
        return a == null ? new Content("", List.of()) : card(a[0], a[1]);
    }

    @Override
    protected Content sample() {
        return card(150, 300);
    }

    @Override
    protected List<Row> classicRows() {
        int[] a = air();
        return a == null ? List.of() : List.of(new Row("Air", seconds(a[0]), a[0] < a[1] * 0.3 ? LOW : AIR));
    }

    @Override
    protected List<Row> classicDemo() {
        return List.of(new Row("Air", seconds(150), AIR));
    }
}
