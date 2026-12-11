// SPDX-License-Identifier: GPL-3.0-only
// Changed in 2026 from code or data of SkyHanni, Skyblocker, SkyHelper; see THIRD_PARTY_NOTICES.md.
package io.muzy.sbc;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.muzy.sbc.core.Config;
import io.muzy.sbc.core.GameState;
import io.muzy.sbc.core.Mayor;
import io.muzy.sbc.core.Prices;
import io.muzy.sbc.core.Profile;
import io.muzy.sbc.core.Repo;
import io.muzy.sbc.core.Safe;
import io.muzy.sbc.core.Store;
import io.muzy.sbc.nav.Navigator;
import io.muzy.sbc.tasks.Routine;
import io.muzy.sbc.tasks.TaskDef;
import io.muzy.sbc.track.Tracker;
import io.muzy.sbc.track.Watcher;
import io.muzy.sbc.ui.CompanionScreen;
import io.muzy.sbc.ui.Hud;
import io.muzy.sbc.ui.Toasts;
import io.muzy.sbc.ui.Ui;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//? if <26.3 {
/*import org.lwjgl.glfw.GLFW;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

// skyblock companion: routines, planner, minions, profile viewer, navigation + stats for hypixel skyblock.
// info only, it reads the game + public hypixel data and never does actions for you
public class SbcMod implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("SkyBlockCompanion");
    public static final boolean DEV = Boolean.getBoolean("sbc.dev");
    // hud check: no menu opens so you can look at the main hud
    public static final boolean HUD_CHECK = Boolean.getBoolean("sbc.hud");
    public static final boolean CYCLE = Boolean.getBoolean("sbc.cycle");

    private static KeyMapping openKey, zoomIn, zoomOut, warpKey, mapKey, lockKey, sackKey, storageKey, hudEditKey;

    // settings key, null before the mod starts
    public static KeyMapping openKey() {
        return openKey;
    }

    // hud editor key, null before the mod starts
    public static KeyMapping hudEditKey() {
        return hudEditKey;
    }
    public static KeyMapping peekKey, radialKey, marketKey, protectKey;
    private static KeyMapping hoppityLiveKey, dianaWarpKey, corpseShareKey, rareMobShareKey, vanquisherShareKey, underbidKey, mineshaftTypeKey;
    public static boolean openNextTick;
    private static boolean overlaysDrawn;

    // value panel, item list, search + buttons around a container
    public static void containerOverlays(Screen s, net.minecraft.client.gui.GuiGraphicsExtractor g, int mx, int my) {
        if (!(s instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)) return;
        overlaysDrawn = true;
        try {
            io.muzy.sbc.item.menus.MenuMarks.overlay(s, g, mx, my);
            io.muzy.sbc.ui.ContainerValue.draw(s, g, mx, my);
            io.muzy.sbc.ui.ItemList.draw(s, g, mx, my);
            io.muzy.sbc.ui.SideHelper.draw(s, g, mx, my);
            io.muzy.sbc.ui.panels.Panels.draw(s, g, mx, my);
            io.muzy.sbc.item.InventorySearch.draw(s, g, mx, my);
            io.muzy.sbc.item.QuickNav.draw(s, g, mx, my);
            io.muzy.sbc.item.WardrobeKeys.draw(s, g);
        } catch (Throwable t) {
            Safe.caught("SbcMod.containerOverlays", t);
        }
    }
    private static int ticks;
    private static boolean wasInSkyBlock;

    @Override
    public void onInitializeClient() {
        Config.load();
        Store.load();
        io.muzy.sbc.minion.Minions.cleanup();
        Store.I.observedSkills.keySet().retainAll(GameState.REAL_SKILLS);
        Repo.load();
        io.muzy.sbc.feature.Builtin.register();
        io.muzy.sbc.mc.EmptyStands.register();
        io.muzy.sbc.ui.UiFeatures.register();
        io.muzy.sbc.map.SkyMaps.load();
        io.muzy.sbc.core.data.DataImages.prefetchAll();
        io.muzy.sbc.minion.MinionCatalog.load();
        io.muzy.sbc.minion.MinionMath.load();
        io.muzy.sbc.core.ItemRepo.load();
        io.muzy.sbc.core.RepoData.update();
        io.muzy.sbc.core.data.DataUpdater.start();
        io.muzy.sbc.tasks.FactionQuests.load();
        io.muzy.sbc.plan.Forge.load();
        io.muzy.sbc.core.ItemInfo.load();
        if (FabricLoader.getInstance().isModLoaded("hypixel-mod-api")) io.muzy.sbc.core.HypixelLocation.init();
        Safe.disconnect("SbcMod.disconnect", (handler, client) -> io.muzy.sbc.core.GameState.disconnected());

        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sbcompanion", "main"));
        io.muzy.sbc.chat.PartyCommands.keys(cat);
        io.muzy.sbc.commands.CommandPack.keys(cat);
        //? if >=26.3 {
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.open", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, cat));
        zoomIn = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.zoom_in", InputConstants.Type.KEYBOARD, InputConstants.KEY_ADD, cat));
        zoomOut = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.zoom_out", InputConstants.Type.KEYBOARD, org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_KP_MINUS, cat));
        warpKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.warp", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, cat));
        mapKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.map", InputConstants.Type.KEYBOARD, InputConstants.KEY_N, cat));
        lockKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.lock", InputConstants.Type.KEYBOARD, InputConstants.KEY_L, cat));
        protectKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.protect", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, cat));
        sackKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.sack", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, cat));
        storageKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.storage", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, cat));
        hudEditKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.hudedit", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, cat));
        marketKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.market", InputConstants.Type.KEYBOARD, InputConstants.KEY_Y, cat));
        //?} else {
        /*openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));
        zoomIn = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.zoom_in", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_ADD, cat));
        zoomOut = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.zoom_out", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_SUBTRACT, cat));
        warpKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.warp", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, cat));
        mapKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.map", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, cat));
        lockKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.lock", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, cat));
        protectKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.protect", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, cat));
        sackKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.sack", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, cat));
        storageKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.storage", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, cat));
        hudEditKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.hudedit", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, cat));
        marketKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.market", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, cat));
        *///?}
        io.muzy.sbc.item.market.BuyKey.keys(cat);
        //? if >=26.3 {
        peekKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.peek", InputConstants.Type.KEYBOARD, InputConstants.KEY_GRAVE, cat));
        radialKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.radial", InputConstants.Type.KEYBOARD, InputConstants.KEY_U, cat));
        //?} else {
        /*peekKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.peek", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_GRAVE_ACCENT, cat));
        radialKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.radial", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, cat));
        *///?}
        int unbound = InputConstants.UNKNOWN.getValue();
        //? if >=26.3 {
        dianaWarpKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.diana_warp", InputConstants.Type.KEYBOARD, unbound, cat));
        hoppityLiveKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.hoppity_live", InputConstants.Type.KEYBOARD, unbound, cat));
        corpseShareKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.share_corpse", InputConstants.Type.KEYBOARD, unbound, cat));
        rareMobShareKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.share_rare_mob", InputConstants.Type.KEYBOARD, unbound, cat));
        vanquisherShareKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.share_vanquisher", InputConstants.Type.KEYBOARD, unbound, cat));
        mineshaftTypeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.share_mineshaft", InputConstants.Type.KEYBOARD, unbound, cat));
        underbidKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.copy_underbid", InputConstants.Type.KEYBOARD, unbound, cat));
        io.muzy.sbc.dungeon.DungeonChests.favoriteKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.chest_favorite", InputConstants.Type.KEYBOARD, unbound, cat));
        //?} else {
        /*dianaWarpKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.diana_warp", InputConstants.Type.KEYSYM, unbound, cat));
        hoppityLiveKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.hoppity_live", InputConstants.Type.KEYSYM, unbound, cat));
        corpseShareKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.share_corpse", InputConstants.Type.KEYSYM, unbound, cat));
        rareMobShareKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.share_rare_mob", InputConstants.Type.KEYSYM, unbound, cat));
        vanquisherShareKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.share_vanquisher", InputConstants.Type.KEYSYM, unbound, cat));
        mineshaftTypeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.share_mineshaft", InputConstants.Type.KEYSYM, unbound, cat));
        underbidKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.copy_underbid", InputConstants.Type.KEYSYM, unbound, cat));
        io.muzy.sbc.dungeon.DungeonChests.favoriteKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.chest_favorite", InputConstants.Type.KEYSYM, unbound, cat));
        *///?}
        io.muzy.sbc.item.menus.Menus.keys(cat);
        io.muzy.sbc.garden.GardenHelpers.keys(cat);
        io.muzy.sbc.garden.GardenPack.keys(cat);
        io.muzy.sbc.crimson.Crimson.keys(cat);
        io.muzy.sbc.misc.MiscPack.keys(cat);
        //? if >=26.3 {
        io.muzy.sbc.ui.UiFeatures.wikiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.wiki_lookup", InputConstants.Type.KEYBOARD, InputConstants.KEY_F1, cat));
        io.muzy.sbc.ui.UiFeatures.priceKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.price_lookup", InputConstants.Type.KEYBOARD, InputConstants.KEY_F6, cat));
        io.muzy.sbc.item.tooltip.FancyTooltip.plainKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.plain_tooltip", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), cat));
        //?} else {
        /*io.muzy.sbc.ui.UiFeatures.wikiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.wiki_lookup", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F1, cat));
        io.muzy.sbc.ui.UiFeatures.priceKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.price_lookup", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F6, cat));
        io.muzy.sbc.item.tooltip.FancyTooltip.plainKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.sbcompanion.plain_tooltip", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));
        *///?}


        Safe.endTick("SbcMod.tick", this::tick);
        io.muzy.sbc.core.Warmup.register();
        io.muzy.sbc.core.Whispers.register();
        Safe.startTick("KeyClashes.settle", mc -> io.muzy.sbc.mc.KeyClashes.settle(mc, lockKey));
        //? if >=26.3 {
        io.muzy.sbc.mc.TextInput.register();
        //?}
        // extra tooltip lines from any feature show in vanilla inventories and our own pages the same
        Safe.tooltip("SbcMod.tooltip", (stack, ctx, flag, lines) -> io.muzy.sbc.feature.Features.tooltip(stack, lines));
        // our pages open inside a host screen (host owns the window, the page is one component)
        Safe.afterInit("SbcMod.afterInit", (client, screen, w, h) -> {
            if (screen instanceof io.muzy.sbc.ui.MarketSearchScreen || screen instanceof io.muzy.sbc.ui.RadialScreen
                    || screen instanceof io.muzy.sbc.ui.ItemScreen || screen instanceof io.muzy.sbc.ui.AccessoryScreen
                    || screen instanceof io.muzy.sbc.ui.PetsScreen || screen instanceof io.muzy.sbc.ui.BrowserScreen
                    || screen instanceof io.muzy.sbc.ui.DialogueScreen || screen instanceof io.muzy.sbc.ui.MissionScreen) {
                client.execute(() -> {
                    if (client.gui.screen() == screen) client.gui.setScreen(io.muzy.sbc.ui.screens.LegacyHost.wrap(screen));
                });
            }
        });
        // is a newer version out, asked once. the answer shows as a card on the title screen
        io.muzy.sbc.core.ProfileServer.checkVersion();
        // first start with the mod: setup page, then the update card, over the title screen. a tick not the screen
        // init bc at start the title screen gets built under the loading overlay
        Safe.endTick("SbcMod.titleScreens", io.muzy.sbc.ui.screens.SetupScreen::titleTick);
        io.muzy.sbc.ui.screens.TutorialScreen.register();
        Safe.startTick("EntityTickCache.tick", io.muzy.sbc.mc.EntityTickCache::tick);
        // the picture warp menu replaces the fast travel chest the moment it opens
        Safe.afterInit("SbcMod.afterInit#2", (client, screen, w, h) -> {
            if (GameState.inSkyBlock && screen instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen cs
                    && io.muzy.sbc.ui.screens.WarpScreen.kind(cs.getTitle().getString()) != 0) {
                client.execute(() -> {
                    if (client.gui.screen() == cs) io.muzy.sbc.ui.screens.WarpScreen.openFor(cs);
                });
            }
        });
        // inventories + chests: chest value on top, lock key over a slot
        Safe.afterInit("SbcMod.afterInit#4", (client, screen, w, h) -> {
            if (!(screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> cs)) return;
            // only if ScreenOverlayMixin didnt draw them first, thats the way that keeps the tooltip on top
            Safe.afterExtract("SbcMod.afterExtract", screen, (s, g, mx, my, delta) -> {
                if (!overlaysDrawn) containerOverlays(s, g, mx, my);
                overlaysDrawn = false;
            });
            Safe.allowMouseClick("SbcMod.allowMouseClick", screen, (s, event) ->
                    //? if >=26.3 {
                    io.muzy.sbc.ui.ItemList.click(s, event.x(), event.y(), io.muzy.sbc.mc.KeyHeld.clickButton(event.button())) && io.muzy.sbc.ui.panels.Panels.click(s, event) && io.muzy.sbc.ui.SideHelper.click(s, event.x(), event.y(), io.muzy.sbc.mc.KeyHeld.clickButton(event.button())) && io.muzy.sbc.item.QuickNav.click(s, event.x(), event.y(), io.muzy.sbc.mc.KeyHeld.clickButton(event.button())));
                    //?} else {
                    /*io.muzy.sbc.ui.ItemList.click(s, event.x(), event.y(), event.button()) && io.muzy.sbc.ui.panels.Panels.click(s, event) && io.muzy.sbc.ui.SideHelper.click(s, event.x(), event.y(), event.button()) && io.muzy.sbc.item.QuickNav.click(s, event.x(), event.y(), event.button()));
                    *///?}
            Safe.allowMouseScroll("SbcMod.allowMouseScroll", screen, (s, smx, smy, sh, sv) ->
                    io.muzy.sbc.ui.SideHelper.scroll(s, smx, smy, sv) && io.muzy.sbc.ui.ItemList.scroll(s, smx, smy, sv) && !io.muzy.sbc.item.menus.MenuExtras.scroll(s, sv));
            Safe.allowCharType("SbcMod.allowCharType", screen, (s, event) ->
                    io.muzy.sbc.ui.panels.Panels.typed(s, event.codepoint()) && io.muzy.sbc.item.InventorySearch.typed(s, event.codepoint()) && io.muzy.sbc.ui.ItemList.typed(s, event.codepoint()));
            Safe.allowKeyPress("SbcMod.allowKeyPress", screen, (s, event) -> {
                if (s instanceof io.muzy.sbc.ui.storage.StorageOverlayScreen o && o.typing()) return true;
                if (!io.muzy.sbc.item.InventorySearch.key(s, event.key(), event.modifiers())) return false;
                if (!io.muzy.sbc.ui.panels.Panels.key(cs, event)) return false;
                if (io.muzy.sbc.item.menus.MenuExtras.key(event.key(), event)) return false;
                if (!io.muzy.sbc.item.WardrobeKeys.key(s, event)) return false;
                if (!io.muzy.sbc.events.hoppity.CFHelpers.key(s, event.key())) return false;
                if (!io.muzy.sbc.dungeon.DungeonKeys.key(s, event)) return false;
                if (!io.muzy.sbc.dungeon.DungeonChests.favoriteKey(s, event)) return false;
                if (!io.muzy.sbc.garden.pests.PestTraps.key(s, event)) return false;
                if (io.muzy.sbc.ui.UiFeatures.key(cs, event)) return false;
                if (!io.muzy.sbc.item.market.BuyKey.key(s, event)) return false;
                //? if >=26.3 {
                if (!io.muzy.sbc.ui.ItemList.key(s, event.key(), (event.modifiers() & InputConstants.MOD_SHIFT) != 0)) return false;
                //?} else {
                /*if (!io.muzy.sbc.ui.ItemList.key(s, event.key(), (event.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0)) return false;
                *///?}
                if (io.muzy.sbc.feature.Features.on("market_search") && marketKey.matches(event) && io.muzy.sbc.ui.MarketSearchScreen.isMarketTitle(cs.getTitle().getString())) {
                    Minecraft.getInstance().gui.setScreen(new io.muzy.sbc.ui.MarketSearchScreen(cs, io.muzy.sbc.ui.MarketSearchScreen.modeFor(cs.getTitle().getString())));
                    return false;
                }
                if (io.muzy.sbc.feature.Features.on("radial_menu") && radialKey.matches(event) && cs instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen chest) {
                    Minecraft.getInstance().gui.setScreen(new io.muzy.sbc.ui.RadialScreen(chest, chest.getMenu(), chest.getTitle()));
                    return false;
                }
                if (io.muzy.sbc.feature.Features.on("gfs_key") && sackKey.matches(event)) {
                    var hovered = io.muzy.sbc.mc.Compat.hovered((io.muzy.sbc.mc.mixin.ContainerAccess) cs);
                    if (hovered != null) {
                        //? if >=26.3 {
                        io.muzy.sbc.item.GetFromSack.press(hovered, (event.modifiers() & InputConstants.MOD_SHIFT) != 0);
                        //?} else {
                        /*io.muzy.sbc.item.GetFromSack.press(hovered, (event.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0);
                        *///?}
                        return false;
                    }
                }
                if (underbidKey.matches(event)) {
                    io.muzy.sbc.item.market.Market.copyUnderbidHovered();
                    return false;
                }
                if (io.muzy.sbc.feature.Features.on("slotlocks") && lockKey.matches(event)) {
                    var hovered = io.muzy.sbc.mc.Compat.hovered((io.muzy.sbc.mc.mixin.ContainerAccess) cs);
                    if (hovered != null) {
                        io.muzy.sbc.item.SlotLocks.toggle(hovered, false);
                        return false;
                    }
                }
                if (io.muzy.sbc.feature.Features.on("slotlocks") && protectKey.matches(event)) {
                    var hovered = io.muzy.sbc.mc.Compat.hovered((io.muzy.sbc.mc.mixin.ContainerAccess) cs);
                    if (hovered != null) {
                        io.muzy.sbc.item.SlotLocks.toggle(hovered, true);
                        return false;
                    }
                }
                return true;
            });
        });
        Safe.game("SbcMod.game", (message, overlay) -> onMessage(message, overlay));
        io.muzy.sbc.mc.ChatHooks.register();
        Safe.afterInit("SbcMod.afterInit#5", (client, screen, w, h) -> {
            if (!(screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)) return;
            io.muzy.sbc.item.tooltip.TooltipScroll.reset();
            Safe.allowMouseScroll("SbcMod.allowMouseScroll#2", screen, (s, mx, my, hAmount, vAmount) -> {
                long win = client.getWindow().handle();
                //? if >=26.3 {
                boolean shift = InputConstants.isKeyDown(InputConstants.KEY_LSHIFT)
                        || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
                //?} else {
                /*boolean shift = org.lwjgl.glfw.GLFW.glfwGetKey(win, org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_SHIFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS
                        || org.lwjgl.glfw.GLFW.glfwGetKey(win, org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
                *///?}
                return io.muzy.sbc.item.tooltip.TooltipScroll.onScroll(s, vAmount, shift);
            });
        });
        io.muzy.sbc.mc.HudHooks.register();
        Safe.stopping("SbcMod.stopping", c -> {
            Config.save();
            Store.save();
        });

        Safe.commands("SbcMod.commands", (dispatcher, registry) -> dispatcher.register(io.muzy.sbc.nav.Destinations.command("sbnav")));
        Safe.commands("SbcMod.commands#2", (dispatcher, registry) -> dispatcher.register(literal("sbc")
                .then(literal("reset").executes(c -> {
                    io.muzy.sbc.core.Config.resetFeatures();
                    c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7fEvery feature and the HUD are back to how they start."));
                    return 1;
                }))
                .then(literal("import").executes(c -> {
                    c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7f" + io.muzy.sbc.core.ImportConfigs.skyhanniScoreboard()));
                    return 1;
                }))
                .then(literal("credits").executes(c -> {
                    Minecraft.getInstance().execute(() -> io.muzy.sbc.ui.screens.CreditsScreen.open(null));
                    return 1;
                }))
                .then(literal("setup").executes(c -> {
                    Minecraft.getInstance().execute(() -> io.muzy.sbc.ui.screens.SetupScreen.open(null));
                    return 1;
                }))
                .then(literal("whatsnew").executes(c -> {
                    Minecraft.getInstance().execute(() -> io.muzy.sbc.ui.screens.WhatsNewScreen.openLatest(null));
                    return 1;
                }))
                .then(literal("tutorial").executes(c -> {
                    Minecraft.getInstance().execute(() -> io.muzy.sbc.ui.screens.TutorialScreen.open(null));
                    return 1;
                }))
                .then(literal("discord").executes(c -> {
                    c.getSource().sendFeedback(net.minecraft.network.chat.Component.literal("§7Join the SkyBlock Companion Discord: ")
                            .append(net.minecraft.network.chat.Component.literal("§9§n" + io.muzy.sbc.ui.screens.SetupScreen.DISCORD)
                                    .withStyle(s -> s.withClickEvent(new net.minecraft.network.chat.ClickEvent.OpenUrl(java.net.URI.create(io.muzy.sbc.ui.screens.SetupScreen.DISCORD)))
                                            .withHoverEvent(new net.minecraft.network.chat.HoverEvent.ShowText(net.minecraft.network.chat.Component.literal("Click to open")))))
                            .append(net.minecraft.network.chat.Component.literal(" §8(click to open)")));
                    return 1;
                }))
                .then(literal("resetprofit").executes(c -> {
                    io.muzy.sbc.track.Profit.reset();
                    c.getSource().sendFeedback(net.minecraft.network.chat.Component.literal("§7Profit trackers start over for this session. Day, week and all-time totals keep what they have."));
                    return 1;
                }).then(argument("tracker", StringArgumentType.greedyString()).executes(c -> {
                    String tracker = StringArgumentType.getString(c, "tracker");
                    c.getSource().sendFeedback(net.minecraft.network.chat.Component.literal(io.muzy.sbc.track.Profit.resetAll(tracker) ? "§7Every total of that tracker starts over." : "§cNo tracker called " + tracker));
                    return 1;
                })))
                .then(literal("pv").executes(c -> {
                    io.muzy.sbc.core.Profile.loadSelfIfOld();
                    CompanionScreen.page = 7;
                    openNextTick = true;
                    return 1;
                }).then(argument("player", StringArgumentType.word()).executes(c -> {
                    io.muzy.sbc.core.Profile.lookup(StringArgumentType.getString(c, "player"));
                    CompanionScreen.page = 7;
                    openNextTick = true;
                    return 1;
                })))
                .then(literal("pets").executes(c -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.gui.setScreen(new io.muzy.sbc.ui.PetsScreen(mc.gui.screen())));
                    return 1;
                }))
                .then(literal("help").executes(c -> {
                    java.util.List<String> subs = new java.util.ArrayList<>();
                    for (var ch : dispatcher.getRoot().getChild("sbc").getChildren()) subs.add(ch.getName());
                    for (String l : io.muzy.sbc.core.Commands.helpLines(subs)) c.getSource().sendFeedback(Component.literal(l));
                    return 1;
                }))
                .executes(c -> {
                    openNextTick = true;
                    return 1;
                })
                .then(literal("learn").then(argument("task", StringArgumentType.word()).executes(c -> {
                    String id = StringArgumentType.getString(c, "task");
                    TaskDef t = Routine.find(id);
                    if (t == null) {
                        c.getSource().sendFeedback(Component.literal("§c[SBC] Unknown task id: " + id));
                        return 0;
                    }
                    Routine.learn(id);
                    c.getSource().sendFeedback(Component.literal("§b[SBC] §fDo \"" + t.name() + "\" now - the next game message becomes its trigger."));
                    return 1;
                })))
                .then(literal("config").executes(c -> {
                    Minecraft.getInstance().execute(() -> io.muzy.sbc.ui.screens.SettingsScreen.open(null));
                    return 1;
                }))
                .then(literal("settings").executes(c -> {
                    Minecraft.getInstance().execute(() -> io.muzy.sbc.ui.screens.SettingsScreen.open(null));
                    return 1;
                }))
                .then(literal("wiki").executes(c -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null) return 0;
                    var st = mc.player.getMainHandItem();
                    String id = io.muzy.sbc.core.Gain.sbId(st);
                    String name = id.isEmpty() ? GameState.strip(st.getHoverName().getString()) : io.muzy.sbc.core.ItemRepo.name(id);
                    if (name.isBlank()) {
                        Toasts.push("Wiki", "Hold an item first", Ui.ORANGE);
                        return 0;
                    }
                    String url = io.muzy.sbc.web.WebPage.WIKI + "/w/" + name.trim().replace(' ', '_');
                    // the in game browser takes over here when its on (OpenUriMixin)
                    //? if >=26.3 {
                    mc.execute(() -> com.mojang.blaze3d.Blaze3D.openUri(java.net.URI.create(url)));
                    //?} else {
                    /*mc.execute(() -> net.minecraft.util.Util.getPlatform().openUri(java.net.URI.create(url)));
                    *///?}
                    return 1;
                }))
                .then(literal("perf").then(literal("record").executes(c -> record(60))
                        .then(com.mojang.brigadier.builder.RequiredArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource, Integer>argument("seconds", com.mojang.brigadier.arguments.IntegerArgumentType.integer(5, 600))
                                .executes(c -> record(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "seconds")))))
                        .then(literal("stop").executes(c -> {
                            if (io.muzy.sbc.core.FrameProbe.recording()) Minecraft.getInstance().execute(() -> {
                                io.muzy.sbc.core.FrameProbe.stop();
                                io.muzy.sbc.core.FrameReport.writeNow();
                            });
                            return 1;
                        })).executes(c -> {
                    // turning it off keeps what it measured in perf-report.txt, to send with a low fps report
                    if (Config.I.perfOverlay) {
                        try {
                            java.util.List<String> lines = new java.util.ArrayList<>(io.muzy.sbc.core.Perf.report(60));
                            lines.add(1, io.muzy.sbc.ui.Ui.elements + " gui elements in the last frame from this mod, HUD as a picture " + io.muzy.sbc.ui.HudTexture.share() + ", replayed " + io.muzy.sbc.ui.HudReplay.share() + " of frames");
                            java.nio.file.Files.write(Config.DIR.resolve("perf-report.txt"), lines);
                            io.muzy.sbc.core.PerfSampler.stop();
                        } catch (java.io.IOException e) {
                            LOG.warn("Could not save the performance report", e);
                        }
                    }
                    Config.I.perfOverlay = !Config.I.perfOverlay;
                    Config.save();
                    Toasts.push("Performance overlay", Config.I.perfOverlay ? "On" : "Off - saved to perf-report.txt and perf-sample.txt", Ui.GREEN);
                    return 1;
                }))
                .then(literal("dump").executes(c -> {
                    Minecraft.getInstance().execute(() -> {
                        try {
                            var f = io.muzy.sbc.core.Dump.write(Minecraft.getInstance());
                            Toasts.push("Dump written", f.getFileName().toString() + " in config/sbcompanion/dumps", Ui.GREEN);
                        } catch (Exception e) {
                            LOG.warn("dump failed", e);
                            Toasts.push("Dump failed", String.valueOf(e.getMessage()), Ui.RED);
                        }
                    });
                    return 1;
                }))
                .then(literal("hudedit").executes(c -> {
                    Minecraft.getInstance().execute(io.muzy.sbc.ui.screens.HudEditorScreen::open);
                    return 1;
                }))
                .then(literal("storage").executes(c -> {
                    Minecraft.getInstance().execute(io.muzy.sbc.ui.storage.StorageOverlayScreen::open);
                    return 1;
                }))
                .then(io.muzy.sbc.nav.Destinations.command("nav"))
                .then(literal("route")
                        .then(literal("set").then(argument("set", StringArgumentType.word()).suggests((c, b) -> {
                            for (String s : io.muzy.sbc.dungeon.Routes.SETS) b.suggest(s);
                            return b.buildFuture();
                        }).executes(c -> {
                            String s = StringArgumentType.getString(c, "set");
                            boolean ok = io.muzy.sbc.dungeon.Routes.SETS.contains(s);
                            if (ok) {
                                Config.I.routeSet = s;
                                Config.save();
                            }
                            c.getSource().sendFeedback(Component.literal(ok ? "\u00a7b[SBC] \u00a7fRoute set: \u00a7e" + s : "\u00a7c[SBC] Sets: fow, 3ppopka, pearl, normal"));
                            return ok ? 1 : 0;
                        })))
                        .then(literal("next").executes(c -> {
                            var r = io.muzy.sbc.dungeon.Dungeon.current();
                            if (r != null) r.step++;
                            return 1;
                        }))
                        .then(literal("prev").executes(c -> {
                            var r = io.muzy.sbc.dungeon.Dungeon.current();
                            if (r != null && r.step > 0) r.step--;
                            return 1;
                        }))
                        .then(literal("reset").executes(c -> {
                            var r = io.muzy.sbc.dungeon.Dungeon.current();
                            if (r != null) r.step = 0;
                            return 1;
                        })))
                .then(literal("dye").then(argument("piece", StringArgumentType.word()).suggests((c, b) -> {
                    for (String s : io.muzy.sbc.item.ArmorDye.PIECES) b.suggest(s);
                    b.suggest("all");
                    return b.buildFuture();
                }).then(argument("colour", StringArgumentType.word()).executes(c -> {
                    c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7f" + io.muzy.sbc.item.ArmorDye.set(StringArgumentType.getString(c, "piece"), StringArgumentType.getString(c, "colour"))));
                    return 1;
                }))))
                .then(literal("found").then(literal("reset").executes(c -> {
                    c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7fForgot " + io.muzy.sbc.nav.Collectibles.reset() + " collected markers"));
                    return 1;
                })))
                .then(literal("copy").executes(c -> {
                    int n = io.muzy.sbc.chat.ChatFilters.copyRecent(10);
                    c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7fCopied the last " + n + " chat lines"));
                    return 1;
                }))
                .then(literal("backup").executes(c -> {
                    String n = io.muzy.sbc.core.Backups.make();
                    c.getSource().sendFeedback(Component.literal(n != null ? "\u00a7b[SBC] \u00a7fBackup saved: \u00a7e" + n : "\u00a7c[SBC] Backup failed"));
                    return n != null ? 1 : 0;
                }))
                .then(literal("rules").executes(c -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.gui.setScreen(new io.muzy.sbc.ui.ChatRulesScreen(null)));
                    return 1;
                }))
                .then(literal("colors").executes(c -> {
                    io.muzy.sbc.chat.ChatExtras.colors();
                    return 1;
                }))
                .then(literal("rule")
                        .then(literal("add").then(argument("action", StringArgumentType.word()).then(argument("pattern", StringArgumentType.greedyString()).executes(c -> {
                            String msg = io.muzy.sbc.chat.ChatFilters.add(StringArgumentType.getString(c, "action"), StringArgumentType.getString(c, "pattern"));
                            c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7f" + msg));
                            return 1;
                        }))))
                        .then(literal("remove").then(argument("number", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1)).executes(c -> {
                            c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7f" + io.muzy.sbc.chat.ChatFilters.remove(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "number"))));
                            return 1;
                        })))
                        .then(literal("list").executes(c -> {
                            var l = io.muzy.sbc.chat.ChatFilters.list();
                            if (l.isEmpty()) c.getSource().sendFeedback(Component.literal("\u00a77[SBC] No rules - /sbc rule add hide <pattern>"));
                            for (String s : l) c.getSource().sendFeedback(Component.literal("\u00a77" + s));
                            return 1;
                        })))
                .then(literal("wp").executes(c -> {
                            var mc = Minecraft.getInstance();
                            mc.execute(() -> mc.gui.setScreen(new io.muzy.sbc.commands.WaypointsScreen(mc.gui.screen())));
                            return 1;
                        })
                        .then(literal("next").executes(c -> io.muzy.sbc.nav.Waypoints.step(1)))
                        .then(literal("previous").executes(c -> io.muzy.sbc.nav.Waypoints.step(-1)))
                        .then(literal("first").executes(c -> io.muzy.sbc.nav.Waypoints.first()))
                        .then(literal("at").then(argument("x", com.mojang.brigadier.arguments.IntegerArgumentType.integer()).then(argument("y", com.mojang.brigadier.arguments.IntegerArgumentType.integer()).then(argument("z", com.mojang.brigadier.arguments.IntegerArgumentType.integer()).then(argument("name", StringArgumentType.greedyString()).executes(c -> {
                            String name = StringArgumentType.getString(c, "name");
                            int wx = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "x"), wy = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "y"), wz = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "z");
                            io.muzy.sbc.nav.Waypoints.add("My waypoints", name, GameState.island, new net.minecraft.world.phys.Vec3(wx + 0.5, wy, wz + 0.5));
                            c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7fWaypoint \u00a7e" + name + "\u00a7f added at " + wx + " " + wy + " " + wz));
                            return 1;
                        }))))))
                        .then(literal("add").then(argument("name", StringArgumentType.greedyString()).executes(c -> {
                            var mc = Minecraft.getInstance();
                            if (mc.player == null) return 0;
                            String name = StringArgumentType.getString(c, "name");
                            io.muzy.sbc.nav.Waypoints.add("My waypoints", name, GameState.island, mc.player.position());
                            c.getSource().sendFeedback(Component.literal("\u00a7b[SBC] \u00a7fWaypoint \u00a7e" + name + "\u00a7f saved here"));
                            return 1;
                        })))
                        .then(literal("remove").then(argument("name", StringArgumentType.greedyString()).executes(c -> {
                            boolean ok = io.muzy.sbc.nav.Waypoints.remove(StringArgumentType.getString(c, "name"));
                            c.getSource().sendFeedback(Component.literal(ok ? "\u00a7b[SBC] \u00a7fWaypoint removed" : "\u00a7c[SBC] No such waypoint"));
                            return ok ? 1 : 0;
                        })))
                        .then(literal("go").then(argument("name", StringArgumentType.greedyString()).executes(c -> {
                            boolean ok = io.muzy.sbc.nav.Waypoints.go(StringArgumentType.getString(c, "name"));
                            c.getSource().sendFeedback(Component.literal(ok ? "\u00a7b[SBC] \u00a7fNavigating" : "\u00a7c[SBC] No such waypoint"));
                            return ok ? 1 : 0;
                        })))
                        .then(literal("list").executes(c -> {
                            var all = io.muzy.sbc.nav.Waypoints.all();
                            if (all.isEmpty()) c.getSource().sendFeedback(Component.literal("\u00a77[SBC] No waypoints yet - /sbc wp add <name>"));
                            for (var p : all) c.getSource().sendFeedback(Component.literal("\u00a7b" + p.group() + " \u00a78\u00b7 \u00a7f" + p.name() + " \u00a77" + GameState.pretty(p.island())));
                            return 1;
                        }))
                        .then(literal("clear").executes(c -> {
                            io.muzy.sbc.nav.Waypoints.clear("My waypoints");
                            return 1;
                        }))
                        .then(literal("share").executes(c -> {
                            String t = io.muzy.sbc.nav.Waypoints.export("My waypoints");
                            if (!t.isEmpty()) Minecraft.getInstance().keyboardHandler.setClipboard(t);
                            c.getSource().sendFeedback(Component.literal(t.isEmpty() ? "\u00a7c[SBC] Nothing to share" : "\u00a7b[SBC] \u00a7fCopied - paste it into /sbc wp import on another PC"));
                            return 1;
                        }))
                        .then(literal("import").then(argument("text", StringArgumentType.greedyString()).executes(c -> {
                            int n = io.muzy.sbc.nav.Waypoints.importText(StringArgumentType.getString(c, "text"));
                            c.getSource().sendFeedback(Component.literal(n < 0 ? "\u00a7c[SBC] That is not a waypoint text" : "\u00a7b[SBC] \u00a7fImported " + n + " waypoint(s)"));
                            return n < 0 ? 0 : 1;
                        }))))
                .then(literal("stop").executes(c -> {
                    Navigator.stop();
                    return 1;
                }))
                .then(literal("profile").executes(c -> {
                    Profile.loadSelf();
                    return 1;
                }))));
        LOG.info("SkyBlock Companion loaded");
        Safe.commands("SbcMod.commands#3", (dispatcher, registry) -> io.muzy.sbc.core.Commands.registerAliases(dispatcher));
    }

    private Object lastLevel;

    private void tick(Minecraft mc) {
        ticks++;
        while (openKey.consumeClick()) {
            if (mc.gui.screen() != null) continue;
            // alt+K opens the small mission card, K alone the full menu
            //? if >=26.3 {
            boolean alt = InputConstants.isKeyDown(InputConstants.KEY_LALT)
                    || InputConstants.isKeyDown(InputConstants.KEY_RALT);
            //?} else {
            /*boolean alt = com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_LEFT_ALT)
                    || com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);
            *///?}
            mc.gui.setScreen(alt ? new io.muzy.sbc.ui.MissionScreen() : new CompanionScreen());
        }
        if (openNextTick && mc.gui.screen() == null) {
            openNextTick = false;
            mc.gui.setScreen(new CompanionScreen());
        }
        if (DEV) devTick(mc);

        // one part failing must not take the rest of the tick with it or put all of it to rest
        if (ticks % 5 == 0) {
            Safe.run("GameState.update", () -> GameState.update(mc));
            Safe.run("Navigator.tick", () -> Navigator.tick(mc));
        }
        if (ticks % 10 == 0) Safe.run("Tracker.tick", () -> Tracker.tick(mc));
        if (ticks % 20 == 0) {
            Safe.run("CookieBuff.tick", () -> io.muzy.sbc.core.CookieBuff.tick(mc));
            Safe.run("GrowthStage.tick", () -> io.muzy.sbc.garden.GrowthStage.tick(mc));
        }
        Safe.run("Watcher.tick", () -> Watcher.tick(mc));
        Safe.run("Features.tick", () -> io.muzy.sbc.feature.Features.tick(mc));
        Safe.run("ChatBlocks.tick", io.muzy.sbc.chat.ChatBlocks::tick);
        Safe.run("Dps.tick", () -> io.muzy.sbc.track.Dps.tick(mc));
        Safe.run("Guide.tick", () -> io.muzy.sbc.tasks.Guide.tick(mc));
        Safe.run("MinionCatalog.tick", () -> io.muzy.sbc.minion.MinionCatalog.tick(mc));
        // hypixels server pack shows up a bit after joining so look for its item models again now and then
        if (mc.level != lastLevel) {
            onWorldChange();
            Watcher.onWorldChange();
        }
        if (mc.level != lastLevel || ticks % 600 == 0) {
            lastLevel = mc.level;
            io.muzy.sbc.core.ItemIcons.reset();
        }
        if (ticks % 20 == 0) Safe.run("ItemIcons.noteSeen", () -> io.muzy.sbc.core.ItemIcons.noteSeen(mc));
        while (hudEditKey.consumeClick()) if (mc.gui.screen() == null) io.muzy.sbc.ui.screens.HudEditorScreen.open();
        io.muzy.sbc.item.SlotLocks.settleWithOtherMod(mc, lockKey);
        if (Config.keysToMove) {
            Config.keysToMove = false;
            // protection has V now, the radial menu moves off it if thats where it was saved
            if (radialKey.saveString().equals("key.keyboard.v")) {
                //? if >=26.3 {
                radialKey.setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_U));
                //?} else {
                /*radialKey.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_U));
                *///?}
                KeyMapping.resetMapping();
                mc.options.save();
            }
        }
        while (protectKey.consumeClick()) {
            // only over a slot in a screen, the key event above handles that
        }
        // L in the world: lock the held hotbar slot (from skyblocker HotbarSlotLock.handleInputEvents)
        while (lockKey.consumeClick()) if (mc.gui.screen() == null && io.muzy.sbc.feature.Features.on("slotlocks")) io.muzy.sbc.item.SlotLocks.toggleHotbar(mc.player);
        while (hoppityLiveKey.consumeClick()) io.muzy.sbc.events.hoppity.HoppitySummary.toggle();
        while (dianaWarpKey.consumeClick()) if (mc.gui.screen() == null) io.muzy.sbc.events.diana.BurrowWarpHelper.onKeyPress();
        while (corpseShareKey.consumeClick()) if (mc.gui.screen() == null) io.muzy.sbc.mining.Mineshaft.shareNearest();
        while (rareMobShareKey.consumeClick()) if (mc.gui.screen() == null) io.muzy.sbc.events.diana.RareMobWaypointShare.onKeyPress();
        while (vanquisherShareKey.consumeClick()) if (mc.gui.screen() == null) io.muzy.sbc.crimson.VanquisherWaypointShare.sendSpawn();
        while (mineshaftTypeKey.consumeClick()) if (mc.gui.screen() == null) io.muzy.sbc.mining.Mineshaft.sendType();
        if (ticks % 40 == 0) {
            io.muzy.sbc.events.diana.Diana.boundKeyName = dianaWarpKey.isUnbound() ? "" : dianaWarpKey.getTranslatedKeyMessage().getString();
            io.muzy.sbc.crimson.VanquisherWaypointShare.keyName = vanquisherShareKey.isUnbound() ? "the share key" : vanquisherShareKey.getTranslatedKeyMessage().getString();
            io.muzy.sbc.mining.Mineshaft.typeKeyName = mineshaftTypeKey.isUnbound() ? "the share key" : mineshaftTypeKey.getTranslatedKeyMessage().getString();
            io.muzy.sbc.mining.Mineshaft.corpseKeyName = corpseShareKey.isUnbound() ? "the share key" : corpseShareKey.getTranslatedKeyMessage().getString();
        }
        while (marketKey.consumeClick()) if (mc.gui.screen() == null && io.muzy.sbc.feature.Features.on("market_search")) mc.gui.setScreen(new io.muzy.sbc.ui.MarketSearchScreen(null, 0));
        while (storageKey.consumeClick()) if (mc.gui.screen() == null && io.muzy.sbc.feature.Features.on("storage_overlay")) io.muzy.sbc.ui.storage.StorageOverlayScreen.open();
        while (mapKey.consumeClick()) if (mc.gui.screen() == null) {
            // straight to the map of your island
            CompanionScreen.devViewIsland(GameState.island);
            CompanionScreen.page = 9;
            mc.gui.setScreen(new CompanionScreen());
        }
        while (warpKey.consumeClick()) if (mc.gui.screen() == null && !Navigator.warpNow() && Navigator.target() != null) Toasts.push("Already here", "The target is on this island", Ui.MUTED);
        while (zoomIn.consumeClick()) setRadius(Config.I.minimapRadius * 4 / 5);
        while (zoomOut.consumeClick()) setRadius(Config.I.minimapRadius * 5 / 4);
        if (ticks % 20 == 0) {
            if (GameState.onHypixel || DEV) {
                Safe.run("Prices.tick", Prices::tick);
                Safe.run("AuctionPrices.tick", io.muzy.sbc.core.AuctionPrices::tick);
                Safe.run("SoldPrices.tick", io.muzy.sbc.core.SoldPrices::tick);
                Safe.run("Profile.refresh", io.muzy.sbc.core.Profile::refreshTick);
                Safe.run("SkyHelperPrices.tick", io.muzy.sbc.core.SkyHelperPrices::tick);
                Safe.run("Mayor.tick", Mayor::tick);
            }
            Safe.run("Routine.tickAlerts", Routine::tickAlerts);
            if (GameState.inSkyBlock && !wasInSkyBlock) onJoinSkyBlock();
            wasInSkyBlock = GameState.inSkyBlock;
        }
        if (ticks % 1200 == 0) Store.saveIfDirty();
    }

    private static void setRadius(int r) {
        Config.I.minimapRadius = Math.max(16, Math.min(256, r));
        Config.save();
        Toasts.push("Minimap zoom", Config.I.minimapRadius + " blocks to the edge", Ui.CYAN);
    }

    private static int worldTicks;

    // dev only check in a local world: open the menu once loaded and flip through every page for screenshots
    private static void devTick(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        worldTicks++;
        io.muzy.sbc.core.Vitals.devFill();
        if (HUD_CHECK && worldTicks == 220) {
            try {
                net.minecraft.client.Screenshot.grab(mc, false);
            } catch (Throwable t) {
                LOG.warn("screenshot failed", t);
            }
        }
        if (worldTicks == 100 && !HUD_CHECK) mc.gui.setScreen(new CompanionScreen());
        if (CYCLE && CompanionScreen.page == 9 && worldTicks % 100 == 50) CompanionScreen.devViewIsland("HUB");
        if (CYCLE && worldTicks > 100 && worldTicks % 100 == 0 && io.muzy.sbc.ui.screens.LegacyHost.unwrap(mc.gui.screen()) instanceof CompanionScreen && CompanionScreen.page < CompanionScreen.TABS.length - 1)
            CompanionScreen.page++;
    }

    private static void onJoinSkyBlock() {
        long now = System.currentTimeMillis();
        // the game went straight into a server and never showed the title screen
        Minecraft game = Minecraft.getInstance();
        if (game.gui.screen() == null) io.muzy.sbc.ui.screens.UpdateScreen.maybeShow(game, null);
        if (Config.I.loginBriefing && now - Store.I.lastLoginBriefing > 30 * 60_000) {
            Store.I.lastLoginBriefing = now;
            Hud.showBriefing();
        }
        if (Profile.serverUp() && Profile.current == null) Profile.loadSelf();
        // auto routine: start guiding once a day when you join skyblock with dailies still open
        String day = io.muzy.sbc.core.SbTime.periodKey(io.muzy.sbc.core.SbTime.Period.DAILY, now);
        int[] c = io.muzy.sbc.tasks.Routine.counts();
        if (Config.I.autoGuide && !io.muzy.sbc.tasks.Guide.active && !day.equals(Store.I.autoGuidedDay) && c[0] < c[1]) {
            Store.I.autoGuidedDay = day;
            io.muzy.sbc.tasks.Guide.start();
            Toasts.push("Auto routine started", "Follow the line · Alt+K for the mission card", Ui.GREEN);
        } else Toasts.push("SkyBlock Companion", "K = menu · Alt+K = current mission", Ui.VIOLET);
    }

    // /sbc perf record, the report goes to config/sbcompanion/perf
    private static int record(int seconds) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (io.muzy.sbc.core.FrameProbe.recording()) return;
            io.muzy.sbc.core.FrameProbe.start(seconds);
            if (mc.player != null) mc.player.sendSystemMessage(Component.literal("§b[SBC] §7Recording §f" + seconds + " §7seconds of frames. Play as usual; §f/sbc perf stop §7ends it early."));
        });
        return 1;
    }

    private static void onMessage(Component message, boolean overlay) {
        String plain = GameState.strip(message.getString());
        if (overlay) return; // the action bar gets read in ChatHooks before any filtering
        lastServerMessage = System.currentTimeMillis();
        handle(plain);
    }

    // last chat message from the server + last world join
    private static long lastServerMessage, joinedAt;
    private static int burst;
    private static long burstStart, mutedUntil;

    // every line added to the chat box (see ChatComponentMixin), this also sees lines other mods rewrite like
    // skyhannis compact visitor message. chat history mods paste thousands of old lines, those get muted
    public static void onChatLine(Component message) {
        long now = System.currentTimeMillis();
        if (now - burstStart > 250) {
            burstStart = now;
            burst = 0;
        }
        if (++burst > 25) mutedUntil = now + 3000; // a restore pastes hundreds of lines at once
        if (now < mutedUntil || now - joinedAt < 15_000 || now - lastServerMessage > 1500) return;
        handle(GameState.strip(message.getString()));
    }

    // same gate as onChatLine. true = npc talk now shown as a dialogue that should stay out of chat
    public static boolean consumeChat(Component message) {
        long now = System.currentTimeMillis();
        if (now < mutedUntil || now - joinedAt < 15_000) return false;
        return io.muzy.sbc.ui.Dialogue.onMessage(message);
    }

    // world changed (joining a server, switching islands)
    public static void onWorldChange() {
        joinedAt = System.currentTimeMillis();
    }

    private static final java.util.Map<String, Long> recent = new java.util.LinkedHashMap<>();

    // the network event + the chat box hook both deliver the same line, handle each once
    private static void handle(String plain) {
        long now = System.currentTimeMillis();
        recent.values().removeIf(t -> now - t > 800);
        for (String line : plain.split("\n")) {
            if (line.isBlank() || recent.containsKey(line)) continue;
            recent.put(line, now);
            // inside the chat packet: a throw would disconnect, and one reader failing must not cost the others the line
            Safe.run("GameState.onChat", () -> GameState.onChat(line));
            Safe.run("Routine.onChat", () -> Routine.onChat(line));
            Safe.run("Tracker.onChat", () -> Tracker.onChat(line));
            Safe.run("Features.chat", () -> io.muzy.sbc.feature.Features.chat(line));
        }
    }

}
