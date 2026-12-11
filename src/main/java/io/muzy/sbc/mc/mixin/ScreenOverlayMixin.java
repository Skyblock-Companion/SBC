// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc.mixin;

import io.muzy.sbc.SbcMod;
import io.muzy.sbc.core.Safe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// buttons, item list and value panel of a container go down right before the game draws its tooltip so the
// tooltip ends up on top
// fabrics afterExtract only comes after that tooltip, anything drawn there covers it
@Mixin(Screen.class)
public abstract class ScreenOverlayMixin {
    //? if >=26.4 {
    /*@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;extractDeferredElements()V"), require = 0)
    private void sbc$overlays(GuiGraphicsExtractor g, CallbackInfo ci) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();
    *///?} else {
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;extractDeferredElements(IIF)V"), require = 0)
    private void sbc$overlays(GuiGraphicsExtractor g, int mouseX, int mouseY, float a, CallbackInfo ci) {
    //?}
        if (Safe.resting("ScreenOverlayMixin.overlays")) return;
        try {
            SbcMod.containerOverlays((Screen) (Object) this, g, mouseX, mouseY);
        } catch (Throwable t) {
            Safe.caught("ScreenOverlayMixin.overlays", t);
        }
    }
}
