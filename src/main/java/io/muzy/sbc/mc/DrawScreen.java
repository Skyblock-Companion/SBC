// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// a screen of ours. 26.4 hands a screen only the graphics, with the mouse and the frame's tick on them; our screens
// draw with all four like before, and this is the one place that knows the difference
public abstract class DrawScreen extends Screen {
    protected DrawScreen(Component title) {
        super(title);
    }

    // the screen (extractRenderState). without an override the game's own, and super.draw from one
    protected void draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        //? if >=26.4 {
        /*super.extractRenderState(g);
        *///?} else {
        super.extractRenderState(g, mouseX, mouseY, a);
        //?}
    }

    // what is behind it (extractBackground), the same way
    protected void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        //? if >=26.4 {
        /*super.extractBackground(g);
        *///?} else {
        super.extractBackground(g, mouseX, mouseY, a);
        //?}
    }

    //? if >=26.4 {
    /*@Override
    public final void extractRenderState(GuiGraphicsExtractor g) {
        draw(g, g.mouseX(), g.mouseY(), g.partialTicks());
    }

    @Override
    public final void extractBackground(GuiGraphicsExtractor g) {
        drawBackground(g, g.mouseX(), g.mouseY(), g.partialTicks());
    }
    *///?} else {
    @Override
    public final void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        draw(g, mouseX, mouseY, a);
    }

    @Override
    public final void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        drawBackground(g, mouseX, mouseY, a);
    }
    //?}
}
