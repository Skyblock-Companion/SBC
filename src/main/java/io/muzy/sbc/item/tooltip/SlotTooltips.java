// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.item.tooltip;

import io.muzy.sbc.events.hoppity.CFHelpers;
import io.muzy.sbc.garden.greenhouse.DnaSolver;
import io.muzy.sbc.item.menus.MenuExtras;
import io.muzy.sbc.mc.Compat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

// the tooltip of a menu slot: hidden where it's in the way, drawn by FancyTooltip when that's on, moved by
// TooltipScroll when it's taller than the screen, and to the side in the Chocolate Factory. anything else is the
// game's own
public final class SlotTooltips {
    private SlotTooltips() {}

    // true = we drew it or it stays hidden, the game's own doesn't draw. placesOwn: the game can't be told where its
    // tooltip goes (26.4), so a moved one is drawn here too
    public static boolean draw(GuiGraphicsExtractor g, Screen screen, Slot hovered, ItemStack carried, int mouseX, int mouseY, boolean placesOwn) {
        int x = CFHelpers.tipX(mouseX), y = CFHelpers.tipY(mouseY);
        boolean moved = placesOwn && (x != mouseX || y != mouseY);
        if (MenuExtras.noTooltip(hovered)) return true;
        if (hovered != null && DnaSolver.hidesTip(screen.getTitle().getString().trim(), hovered.index)) return true;
        boolean fancy = FancyTooltip.active(), scroll = TooltipScroll.active();
        if (!fancy && !scroll && !moved) return false;
        if (hovered == null || !hovered.hasItem() || !carried.isEmpty()) return false;
        ItemStack st = hovered.getItem();
        Font f = Minecraft.getInstance().font;
        List<Component> lines = Screen.getTooltipFromItem(Minecraft.getInstance(), st);
        int dy = scroll ? TooltipScroll.offsetY(st, hovered.index) : 0, dx = scroll ? TooltipScroll.offsetX() : 0;
        List<ClientTooltipComponent> comps = fancy ? FancyTooltip.build(st, lines) : null;
        if (comps != null) {
            TooltipScroll.lastHeight = FancyTooltip.height(comps, f);
            int w = 0;
            for (ClientTooltipComponent c : comps) w = Math.max(w, c.getWidth(f));
            TooltipScroll.lastWidth = w + 8;
            // drawn at the very end of the frame like vanilla tooltips, over the item list, buttons, everything
            Compat.tooltipLast(g, f, comps, x + dx, y, TooltipScroll.positioner(dy), FancyTooltip.style());
            return true;
        }
        List<ClientTooltipComponent> plain = new ArrayList<>();
        for (Component c : lines) plain.add(ClientTooltipComponent.create(c.getVisualOrderText()));
        st.getTooltipImage().ifPresent(img -> plain.add(Math.min(1, plain.size()), ClientTooltipComponent.create(img)));
        // measured the way vanilla measures it (10 a line, not the font's 9)
        int h = plain.size() == 1 ? -2 : 0, w = 0;
        for (ClientTooltipComponent c : plain) {
            h += c.getHeight(f);
            w = Math.max(w, c.getWidth(f));
        }
        if (scroll) {
            TooltipScroll.lastHeight = h + 8;
            TooltipScroll.lastWidth = w + 8;
        }
        // taller than the screen: vanilla would pin the bottom to the screen and drop the scroll, so we place it here
        if (moved || dy != 0 || dx != 0 || (scroll && TooltipScroll.tall(g.guiHeight()))) {
            Compat.tooltipLast(g, f, plain, x + dx, y, TooltipScroll.positioner(dy), st.get(DataComponents.TOOLTIP_STYLE));
            return true;
        }
        return false;
    }
}
