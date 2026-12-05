// SPDX-License-Identifier: GPL-3.0-only
// Changed in 2026 from code or data of Skyblocker; see THIRD_PARTY_NOTICES.md.
package io.muzy.sbc.mc.mixin;

import io.muzy.sbc.core.Safe;
import io.muzy.sbc.item.calc.SignCalculator;
import io.muzy.sbc.item.market.BazaarSign;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
//? if <26.4 {
import net.minecraft.client.gui.font.TextFieldHelper;
//?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// like skyblocker AbstractSignEditScreenMixin: sign calculator, enter closes a number sign, max in the
// quantity sign, quick buttons
@Mixin(AbstractSignEditScreen.class)
public abstract class SignInputMixin extends Screen {
    @Shadow
    @Final
    private String[] messages;

    //? if <26.4 {
    @Shadow
    private int line;

    @Shadow
    private TextFieldHelper signField;
    //?}

    @Shadow
    public abstract void onClose();

    protected SignInputMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"), require = 0)
    private void sbc$init(CallbackInfo ci) {
        if (Safe.resting("SignInputMixin.init")) return;
        try {
            for (Button b : BazaarSign.buttons(this.width, messages, this::onClose)) addRenderableWidget(b);
            for (Button b : io.muzy.sbc.garden.farming.FarmingSigns.buttons(messages)) addRenderableWidget(b);
        } catch (Throwable t) {
            Safe.caught("SignInputMixin.init", t);
        }
    }

    //? if >=26.4 {
    /*// 26.4: each line is an edit box and the screen no longer has charTyped or extractRenderState of its own, so they
    // are added here
    @Override
    public boolean charTyped(CharacterEvent event) {
        boolean typed = super.charTyped(event);
        if (Safe.resting("SignInputMixin.charTyped")) return typed;
        try {
            if (event.codepoint() == ' ' && getFocused() instanceof net.minecraft.client.gui.components.EditBox box) {
                int line = 0;
                for (var child : children()) {
                    if (child == box) break;
                    if (child instanceof net.minecraft.client.gui.components.EditBox) line++;
                }
                BazaarSign.Expand e = line < messages.length ? BazaarSign.expandMax(messages, line) : null;
                if (e != null) {
                    box.deleteChars(-e.delete());
                    box.insertText(e.text());
                }
            }
        } catch (Throwable t) {
            Safe.caught("SignInputMixin.charTyped", t);
        }
        return typed;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        sbc$drawCalculator(g);
    }
    *///?} else {
    @Inject(method = "charTyped", at = @At("TAIL"), require = 0)
    private void sbc$charTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (Safe.resting("SignInputMixin.charTyped")) return;
        try {
            BazaarSign.Expand e = event.codepoint() == ' ' ? BazaarSign.expandMax(messages, line) : null;
            if (e != null) {
                signField.removeCharsFromCursor(-e.delete());
                signField.insertText(e.text());
            }
        } catch (Throwable t) {
            Safe.caught("SignInputMixin.charTyped", t);
        }
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), require = 0)
    private void sbc$draw(GuiGraphicsExtractor g, int mx, int my, float a, CallbackInfo ci) {
        sbc$drawCalculator(g);
    }
    //?}

    // the sign calculator's answer above the sign
    private void sbc$drawCalculator(GuiGraphicsExtractor g) {
        if (Safe.resting("SignInputMixin.draw")) return;
        try {
            if (SignCalculator.inSkyBlock() && SignCalculator.isInputSign(messages)) SignCalculator.draw(g, this.font, messages[0], g.guiWidth() / 2, 55);
        } catch (Throwable t) {
            Safe.caught("SignInputMixin.draw", t);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), require = 0)
    private void sbc$keyPressed(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if (Safe.resting("SignInputMixin.keyPressed")) return;
        try {
            if (input.isConfirmation() && SignCalculator.closesOnEnter(messages)) this.onClose();
        } catch (Throwable t) {
            Safe.caught("SignInputMixin.keyPressed", t);
        }
    }

    @Inject(method = "onDone", at = @At("HEAD"), require = 0)
    private void sbc$finish(CallbackInfo ci) {
        if (Safe.resting("SignInputMixin.finish")) return;
        try {
            SignCalculator.finish(messages);
        } catch (Throwable t) {
            Safe.caught("SignInputMixin.finish", t);
        }
    }
}
