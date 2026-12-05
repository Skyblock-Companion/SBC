// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

//? if >=26.4 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
*///?} else {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}

// a picture we draw ourselves (maps, warp pictures, wiki pictures, slot frames), kept on the graphics card under an
// id. before 26.4 a DynamicTexture; 26.4 has no such class, the picture is made with TextureResources and handed to
// the texture manager, and released here since the manager only forgets it
public final class ImageTexture {
    private NativeImage pixels;
    //? if >=26.4 {
    /*private final TextureResources gpu;
    private static final Map<Identifier, ImageTexture> REGISTERED = new ConcurrentHashMap<>();
    *///?} else {
    private final DynamicTexture texture;
    //?}

    private ImageTexture(String label, NativeImage pixels) {
        this.pixels = pixels;
        //? if >=26.4 {
        /*this.gpu = TextureResources.from2dImage(() -> label, pixels);
        *///?} else {
        this.texture = new DynamicTexture(() -> label, pixels);
        //?}
    }

    // a picture of what the image holds
    public static ImageTexture of(String label, NativeImage pixels) {
        return new ImageTexture(label, pixels);
    }

    // an empty picture to draw into with pixels() and upload()
    public static ImageTexture blank(String label, int width, int height) {
        return new ImageTexture(label, new NativeImage(width, height, true));
    }

    public NativeImage pixels() {
        return pixels;
    }

    // the picture stays on the graphics card, the copy in memory goes: for big pictures that never change
    public void dropPixels() {
        //? if >=26.4 {
        /*pixels.close();
        *///?} else {
        texture.setPixels(new NativeImage(1, 1, false));
        //?}
        pixels = null;
    }

    // what was drawn into pixels() onto the graphics card
    public void upload() {
        //? if >=26.4 {
        /*pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), gpu.texture());
        *///?} else {
        texture.upload();
        //?}
    }

    // drawn by its id from now on. an id that had a picture lets the old one go
    public void register(Identifier id) {
        //? if >=26.4 {
        /*Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(gpu));
        ImageTexture old = REGISTERED.put(id, this);
        if (old != null && old != this) old.close();
        *///?} else {
        Minecraft.getInstance().getTextureManager().register(id, texture);
        //?}
    }

    public static void release(Identifier id) {
        Minecraft.getInstance().getTextureManager().release(id);
        //? if >=26.4 {
        /*ImageTexture t = REGISTERED.remove(id);
        if (t != null) t.close();
        *///?}
    }

    //? if >=26.4 {
    /*private void close() {
        gpu.close();
        if (pixels != null) pixels.close();
    }
    *///?}
}
