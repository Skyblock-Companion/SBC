// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// pos, size and hovered slot of any container screen
@Mixin(AbstractContainerScreen.class)
public interface ContainerAccess {
    @Accessor("leftPos")
    int sbc$left();

    @Accessor("topPos")
    int sbc$top();

    @Accessor("imageWidth")
    int sbc$width();

    @Accessor("imageHeight")
    int sbc$height();

    // the slot under the mouse: io.muzy.sbc.mc.Compat.hovered. 26.4 keeps it as a widget
    //? if >=26.4 {
    /*@org.spongepowered.asm.mixin.gen.Invoker("getHoveredSlot")
    net.minecraft.client.gui.components.inventory.SlotWidget sbc$hoveredWidget();
    *///?} else {
    @Accessor("hoveredSlot")
    Slot sbc$hoveredSlot();
    //?}
}
