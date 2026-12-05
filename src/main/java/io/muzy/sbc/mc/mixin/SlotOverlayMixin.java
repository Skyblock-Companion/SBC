// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc.mixin;

import io.muzy.sbc.core.Safe;
import io.muzy.sbc.item.SlotInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// rarity glow behind, level numbers + lock marks on top, every slot of every container screen
//? if >=26.4 {
/*@Mixin(net.minecraft.client.gui.components.inventory.SlotWidget.class)
public abstract class SlotOverlayMixin {
    // 26.4 draws each slot through its widget
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), require = 0)
    private void sbc$back(GuiGraphicsExtractor g, CallbackInfo ci) {
        var self = (net.minecraft.client.gui.components.inventory.SlotWidget) (Object) this;
        if (!self.slot().isActive()) return;
        io.muzy.sbc.mc.Compat.slotOrigin(g, self);
        sbc$drawBack(g, self.slot());
        g.pose().popMatrix();
    }

    @Inject(method = "extractWidgetRenderState", at = @At("RETURN"), require = 0)
    private void sbc$front(GuiGraphicsExtractor g, CallbackInfo ci) {
        var self = (net.minecraft.client.gui.components.inventory.SlotWidget) (Object) this;
        if (!self.slot().isActive()) return;
        io.muzy.sbc.mc.Compat.slotOrigin(g, self);
        sbc$drawFront(g, self.slot());
        g.pose().popMatrix();
    }
*///?} else {
@Mixin(AbstractContainerScreen.class)
public abstract class SlotOverlayMixin {
    @Inject(method = "extractSlot", at = @At("HEAD"), require = 0)
    private void sbc$back(GuiGraphicsExtractor g, Slot slot, int mx, int my, CallbackInfo ci) {
        sbc$drawBack(g, slot);
    }

    @Inject(method = "extractSlot", at = @At("TAIL"), require = 0)
    private void sbc$front(GuiGraphicsExtractor g, Slot slot, int mx, int my, CallbackInfo ci) {
        sbc$drawFront(g, slot);
    }
//?}

    private static void sbc$drawBack(GuiGraphicsExtractor g, Slot slot) {
        if (Safe.resting("SlotOverlayMixin.back")) return;
        try {
            SlotInfo.back(g, slot);
        } catch (Throwable t) {
            Safe.caught("SlotOverlayMixin.back", t);
        }
    }

    private static void sbc$drawFront(GuiGraphicsExtractor g, Slot slot) {
        if (Safe.resting("SlotOverlayMixin.front")) return;
        try {
            SlotInfo.front(g, slot);
            io.muzy.sbc.item.InventorySearch.slot(g, slot);
            io.muzy.sbc.item.MarketOverlay.draw(g, slot);
            io.muzy.sbc.dungeon.DungeonExtras.slot(g, slot);
            io.muzy.sbc.events.hoppity.Hoppity.slot(g, slot);
            io.muzy.sbc.rift.Rift.slot(g, slot);
            io.muzy.sbc.crimson.Crimson.slot(g, slot);
            io.muzy.sbc.item.market.Market.slot(g, slot);
            io.muzy.sbc.item.sacks.Sacks.slot(g, slot);
            io.muzy.sbc.commands.CompactorKey.slot(g, slot);
        } catch (Throwable t) {
            Safe.caught("SlotOverlayMixin.front", t);
        }
    }
}
