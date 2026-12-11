// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

// what the Minecraft versions do differently, in one place: the rest of the code calls the same thing on each.
// the other versions' lines are in comments (Stonecutter)
public final class Compat {
    private Compat() {}

    // a text's parts with their style. 26.4 calls it visitUnbounded
    public static <T> Optional<T> visit(FormattedText text, FormattedText.StyledContentConsumer<T> parts, Style style) {
        //? if >=26.4 {
        /*return text.visitUnbounded(parts, style);
        *///?} else {
        return text.visit(parts, style);
        //?}
    }

    public static <T> Optional<T> visit(FormattedText text, FormattedText.ContentConsumer<T> parts) {
        //? if >=26.4 {
        /*return text.visitUnbounded(parts);
        *///?} else {
        return text.visit(parts);
        //?}
    }

    // the text of a component's own part, without what follows it
    public static <T> Optional<T> visit(net.minecraft.network.chat.ComponentContents contents, FormattedText.ContentConsumer<T> parts) {
        //? if >=26.4 {
        /*return contents.visitUnbounded(parts);
        *///?} else {
        return contents.visit(parts);
        //?}
    }

    // a key press, for code that presses one itself. 26.4 adds whether it is a repeat
    public static net.minecraft.client.input.KeyEvent key(int key, int scancode, int modifiers) {
        //? if >=26.4 {
        /*return new net.minecraft.client.input.KeyEvent(key, scancode, modifiers, false);
        *///?} else {
        return new net.minecraft.client.input.KeyEvent(key, scancode, modifiers);
        //?}
    }

    // a text as one component for each part, each with its whole style: what toFlatList gave before 26.4
    public static List<Component> flat(Component text) {
        List<Component> out = new ArrayList<>();
        visit(text, (style, part) -> {
            if (!part.isEmpty()) out.add(Component.literal(part).setStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    // a menu sound like a click, at the game's own volume for those. 26.4 takes a Holder, then pitch and volume
    public static SimpleSoundInstance uiSound(SoundEvent sound, float pitch) {
        //? if >=26.4 {
        /*return SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), pitch, 0.25f);
        *///?} else {
        return SimpleSoundInstance.forUI(sound, pitch);
        //?}
    }

    public static SimpleSoundInstance uiSound(Holder<SoundEvent> sound, float pitch) {
        //? if >=26.4 {
        /*return SimpleSoundInstance.forUI(sound, pitch, 0.25f);
        *///?} else {
        return SimpleSoundInstance.forUI(sound, pitch);
        //?}
    }

    // the player model that looks at the mouse, like the inventory's. 26.4 reads the mouse from the graphics, so
    // mouseX and mouseY only count before it
    public static void entity(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int size, float yOffset, float mouseX, float mouseY, LivingEntity who) {
        //? if >=26.4 {
        /*net.minecraft.client.gui.screens.social.EntityPortraitWidget.extractEntityInInventoryFollowsMouse(g, x0, y0, x1, y1, size, yOffset, who);
        *///?} else {
        net.minecraft.client.gui.screens.inventory.InventoryScreen.extractEntityInInventoryFollowsMouse(g, x0, y0, x1, y1, size, yOffset, mouseX, mouseY, who);
        //?}
    }

    // the colour of stained glass or a pane, from its id ("red_stained_glass"): 26.4 gives the block a number
    // instead of a DyeColor. null for any other block
    public static DyeColor glassColor(Block block) {
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
        int at = path.indexOf("_stained_glass");
        return at <= 0 ? null : DyeColor.byName(path.substring(0, at), null);
    }

    // command suggestions from a list, the way the game's own matched them: the start of the name or of a part
    // after _ (SharedSuggestionProvider.suggest, which 26.4 no longer has)
    public static CompletableFuture<Suggestions> suggest(Iterable<String> names, SuggestionsBuilder b) {
        String typed = b.getRemaining().toLowerCase(Locale.ROOT);
        for (String name : names) if (matches(typed, name.toLowerCase(Locale.ROOT))) b.suggest(name);
        return b.buildFuture();
    }

    // the ids of a game registry the server sent, like the trim materials, as command suggestions: typed as the whole
    // id or only its name
    public static <T> CompletableFuture<Suggestions> suggestIds(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends T>> registry, SuggestionsBuilder b) {
        var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
        if (connection == null) return b.buildFuture();
        String typed = b.getRemaining().toLowerCase(Locale.ROOT);
        for (net.minecraft.resources.Identifier id : connection.registryAccess().lookupOrThrow(registry).keySet()) {
            if (matches(typed, id.toString()) || matches(typed, id.getPath())) b.suggest(id.toString());
        }
        return b.buildFuture();
    }

    // a slot like another, somewhere else. 26.4 gives each slot the section it belongs to (container, inventory...)
    public static Slot slot(Container container, int index, int x, int y, Slot like) {
        //? if >=26.4 {
        /*return new Slot(container, index, x, y, like.getSection());
        *///?} else {
        return new Slot(container, index, x, y);
        //?}
    }

    // a slot of our own for drawing, like the remembered items of a closed storage page
    public static Slot slot(Container container, int index, int x, int y) {
        //? if >=26.4 {
        /*return new Slot(container, index, x, y, Slot.Section.CONTAINER);
        *///?} else {
        return new Slot(container, index, x, y);
        //?}
    }

    // a tooltip drawn at the very end of the frame like the game's own, over everything, with the gap under its
    // first line
    public static void tooltipLast(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> lines, int x, int y,
                                   net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner positioner, net.minecraft.resources.Identifier style) {
        var a = (io.muzy.sbc.mc.mixin.GuiGraphicsAccessor) g;
        //? if >=26.4 {
        /*a.sbc$tooltipLast(font, lines, x, y, positioner, style, true, 1);
        *///?} else if >=26.3 {
        a.sbc$tooltipLast(font, lines, x, y, positioner, style, true, true);
        //?} else {
        /*a.sbc$tooltipLast(font, lines, x, y, positioner, style, true);
        *///?}
    }

    // the slot under the mouse in a container screen, null for none
    public static Slot hovered(io.muzy.sbc.mc.mixin.ContainerAccess screen) {
        //? if >=26.4 {
        /*var w = screen.sbc$hoveredWidget();
        return w == null ? null : w.slot();
        *///?} else {
        return screen.sbc$hoveredSlot();
        //?}
    }

    //? if >=26.4 {
    /*// 26.4 draws, hovers and clicks each slot of a container screen through a widget, in a group for each section
    public static List<net.minecraft.client.gui.components.inventory.SlotWidget> slotWidgets(net.minecraft.client.gui.screens.Screen screen) {
        List<net.minecraft.client.gui.components.inventory.SlotWidget> out = new ArrayList<>();
        for (var child : screen.children()) {
            if (child instanceof net.minecraft.client.gui.components.inventory.SlotGroup group) out.addAll(group.children());
            else if (child instanceof net.minecraft.client.gui.components.inventory.SlotWidget w) out.add(w);
        }
        return out;
    }

    // a slot widget is put where its slot was when the screen opened. after slots moved, they go where the slots are now
    public static void placeSlots(net.minecraft.client.gui.screens.Screen screen, int leftPos, int topPos) {
        for (var child : screen.children()) {
            if (!(child instanceof net.minecraft.client.gui.components.inventory.SlotGroup group)) continue;
            for (var w : group.children()) w.setY(topPos + w.slot().y - 1);
            group.updateX(leftPos);
        }
    }

    // what draws on a slot does it at the slot's place in the menu, like before 26.4, where the drawing started at
    // the menu's corner. 26.4 draws a slot where its widget is on the screen. g.pose().popMatrix() after
    public static void slotOrigin(GuiGraphicsExtractor g, net.minecraft.client.gui.components.inventory.SlotWidget w) {
        Slot slot = w.slot();
        g.pose().pushMatrix();
        g.pose().translate(w.getX() + 1 - slot.x, w.getY() + 1 - slot.y);
    }

    public static net.minecraft.client.gui.components.inventory.SlotWidget slotWidget(net.minecraft.client.gui.screens.Screen screen, Slot slot) {
        for (var w : slotWidgets(screen)) if (w.slot() == slot) return w;
        return null;
    }
    *///?}

    static boolean matches(String typed, String name) {
        for (int at = 0; ; ) {
            if (name.startsWith(typed, at)) return true;
            at = name.indexOf('_', at);
            if (at < 0) return false;
            at++;
        }
    }
}
