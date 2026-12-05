// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc.mixin;

import io.muzy.sbc.core.Safe;
import io.muzy.sbc.item.tooltip.SlotTooltips;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// item tooltip of every container screen. drawn by FancyTooltip when thats on, moved by TooltipScroll when
// its taller than the screen
// everything else falls through to vanilla
//? if >=26.4 {
/*@Mixin(net.minecraft.client.gui.components.inventory.SlotWidget.class)
public abstract class TooltipMixin {
    // 26.4: each slot shows its own tooltip, where the mouse is
    @Inject(method = "extractTooltipForNextRenderPass", at = @At("HEAD"), cancellable = true, require = 0)
    private void sbc$tooltip(GuiGraphicsExtractor g, CallbackInfo ci) {
        if (Safe.resting("TooltipMixin.tooltip")) return;
        try {
            var self = (net.minecraft.client.gui.components.inventory.SlotWidget) (Object) this;
            var mc = Minecraft.getInstance();
            if (!self.slot().isActive() || !self.isHovered() || mc.gui.screen() == null || mc.player == null) return;
            if (SlotTooltips.draw(g, mc.gui.screen(), self.slot(), mc.player.containerMenu.getCarried(), g.mouseX(), g.mouseY(), true)) ci.cancel();
        } catch (Throwable t) {
            Safe.caught("TooltipMixin.tooltip", t);
        }
    }
}
*///?} else {
@Mixin(AbstractContainerScreen.class)
public abstract class TooltipMixin extends Screen {
    @Shadow protected Slot hoveredSlot;
    @Shadow protected AbstractContainerMenu menu;

    protected TooltipMixin(Component title) {
        super(title);
    }

    // vanillas own tooltip follows these
    @org.spongepowered.asm.mixin.injection.ModifyVariable(method = "extractTooltip", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private int sbc$tipX(int mouseX) {
        if (Safe.resting("TooltipMixin.tipX")) return mouseX;
        try {
            return io.muzy.sbc.events.hoppity.CFHelpers.tipX(mouseX);
        } catch (Throwable t) {
            Safe.caught("TooltipMixin.tipX", t);
            return mouseX;
        }
    }

    @org.spongepowered.asm.mixin.injection.ModifyVariable(method = "extractTooltip", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private int sbc$tipY(int mouseY) {
        if (Safe.resting("TooltipMixin.tipY")) return mouseY;
        try {
            return io.muzy.sbc.events.hoppity.CFHelpers.tipY(mouseY);
        } catch (Throwable t) {
            Safe.caught("TooltipMixin.tipY", t);
            return mouseY;
        }
    }

    @Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true, require = 0)
    private void sbc$tooltip(GuiGraphicsExtractor g, int mouseX, int mouseY, CallbackInfo ci) {
        if (Safe.resting("TooltipMixin.tooltip")) return;
        try {
            if (SlotTooltips.draw(g, this, hoveredSlot, menu.getCarried(), mouseX, mouseY, false)) ci.cancel();
        } catch (Throwable t) {
            Safe.caught("TooltipMixin.tooltip", t);
        }
    }
}
//?}
