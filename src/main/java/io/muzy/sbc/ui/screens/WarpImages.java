// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.ui.screens;

import com.mojang.blaze3d.platform.NativeImage;
import io.muzy.sbc.SbcMod;
import io.muzy.sbc.core.data.DataImages;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// warp menu island pictures: the skyblock wiki renders (CC BY-NC-SA 3.0). theyre big so they live in the data
// repo not the jar. each loads under the same texture name the layout uses
public final class WarpImages {
    private static final String TEXTURE_FOLDER = "textures/gui/warp/islands/";
    private static final Set<String> uploaded = ConcurrentHashMap.newKeySet(), loading = ConcurrentHashMap.newKeySet();
    // read off the game thread, waiting for the graphics card: Warmup's tick uploads one a tick, never all in one frame
    private record Read(Identifier id, String name, NativeImage image) {}

    private static final java.util.Queue<Read> READ = new java.util.concurrent.ConcurrentLinkedQueue<>();

    private WarpImages() {}

    // picture file name if this is a downloaded texture, else null
    static String fileOf(Identifier id) {
        if (!"sbcompanion".equals(id.getNamespace()) || !id.getPath().startsWith(TEXTURE_FOLDER)) return null;
        return id.getPath().substring(TEXTURE_FOLDER.length());
    }

    // can it be drawn. first ask starts fetching + reading it off the game thread
    static boolean ready(Identifier id) {
        String name = fileOf(id);
        if (name == null || uploaded.contains(name)) return true;
        if (loading.add(name)) DataImages.fetch("islands/" + name).whenComplete((file, problem) -> {
            if (problem != null) {
                SbcMod.LOG.info("Could not get the island picture {}: {}", name, problem.toString());
                return;
            }
            try (InputStream in = Files.newInputStream(file)) {
                NativeImage image = NativeImage.read(in);
                READ.add(new Read(id, name, image));
            } catch (Exception e) {
                SbcMod.LOG.info("Could not read the island picture {}: {}", name, e.toString());
            }
        });
        return false;
    }

    // game thread, every tick: the next picture that is read goes up
    public static void uploadOne() {
        Read r = READ.poll();
        if (r != null) upload(r.id(), r.name(), r.image());
    }

    // game thread: starts fetching and reading every island picture of both warp menus, before anyone opens one
    public static void preload() {
        for (boolean rift : new boolean[] {false, true}) {
            WarpLayout layout = WarpLayout.get(rift);
            if (layout == null) continue;
            for (WarpLayout.Island island : layout.islands) {
                if (island.texture() != null) ready(island.texture().id());
                if (island.hover() != null) ready(island.hover().id());
            }
        }
    }

    private static void upload(Identifier id, String name, NativeImage image) {
        DynamicTexture texture = new DynamicTexture(() -> "sbcompanion warp " + name, image);
        // picture is on the gpu now, theyre big so drop the copy in memory
        texture.setPixels(new NativeImage(1, 1, false));
        Minecraft.getInstance().getTextureManager().register(id, texture);
        uploaded.add(name);
    }
}
