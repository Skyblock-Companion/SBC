// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.core;

import io.muzy.sbc.SbcMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

// first opens without the wait. what the Item List, the warp menu and the other screens read the first time they open
// (every island's map, the warp pictures, the mod's own classes) is read once the game has loaded, on a thread of its
// own and a little at a time. a part that fails is skipped: it then loads the first time it is opened, as before
public final class Warmup {
    // after the loading screen, a few seconds so the title screen comes up first
    private static final int WAIT_TICKS = 60;
    private static boolean started;
    private static int ticks;
    private static volatile boolean done;

    private Warmup() {}

    public static void register() {
        Safe.endTick("Warmup", Warmup::tick);
    }

    public static boolean done() {
        return done;
    }

    private static void tick(Minecraft mc) {
        // a warp picture read off the game thread goes to the graphics card one a tick, never all in one frame
        io.muzy.sbc.ui.screens.WarpImages.uploadOne();
        // counts only once a screen or a world is there, the loading screen has none
        if (started || mc.gui.screen() == null && mc.level == null || ++ticks < WAIT_TICKS) return;
        started = true;
        Thread t = new Thread(Warmup::run, "SBC warm-up");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static void run() {
        long t0 = System.currentTimeMillis();
        // the island maps: the Item List's World tab and the path line read all of them the first time
        step("island maps", () -> {
            for (String island : Repo.graphIslands()) Repo.graph(island);
        });
        Minecraft mc = Minecraft.getInstance();
        // what is left is quick on the game thread now that the maps are read
        step("world index", () -> mc.execute(() -> Safe.run("Warmup.worldIndex", io.muzy.sbc.ui.WorldIndex::all)));
        // the warp menu's pictures: fetched and read here, then uploaded one a tick
        step("warp pictures", () -> mc.execute(() -> Safe.run("Warmup.warpPictures", io.muzy.sbc.ui.screens.WarpImages::preload)));
        step("classes", Warmup::loadClasses);
        done = true;
        SbcMod.LOG.info("Warm-up done in {} ms", System.currentTimeMillis() - t0);
    }

    private static void step(String what, Runnable r) {
        try {
            r.run();
        } catch (Throwable t) {
            SbcMod.LOG.info("Warm-up skipped {}: {}", what, t.toString());
        }
    }

    // every class of the mod read and checked once, without running anything in it, so a screen opened the first time
    // does not wait on that. mixins are left alone: they must never be loaded as classes
    private static void loadClasses() {
        var mod = FabricLoader.getInstance().getModContainer("sbcompanion").orElse(null);
        if (mod == null) return;
        List<String> names = new ArrayList<>();
        for (Path root : mod.getRootPaths()) {
            Path base = root.resolve("io/muzy/sbc");
            if (!Files.isDirectory(base)) continue;
            try (Stream<Path> s = Files.walk(base)) {
                s.forEach(p -> {
                    String rel = root.relativize(p).toString().replace('\\', '/');
                    if (rel.endsWith(".class") && !rel.contains("/mc/mixin/")) names.add(rel.substring(0, rel.length() - 6).replace('/', '.'));
                });
            } catch (Exception e) {
                SbcMod.LOG.info("Warm-up could not list the mod's classes: {}", e.toString());
            }
        }
        ClassLoader loader = Warmup.class.getClassLoader();
        for (String n : names) {
            try {
                Class.forName(n, false, loader);
            } catch (Throwable ignored) {
            }
        }
    }
}
