// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// where the cursor is in window pixels, for the storage overlay to put it back after a page switch. 26.4 has no
// xpos() and ypos() of its own
@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {
    @Accessor("xpos")
    double sbc$xpos();

    @Accessor("ypos")
    double sbc$ypos();
}
