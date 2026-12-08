/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package peakeordevelopment.peakeorclient.renderer;

import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public class Texture implements AutoCloseable {
    private final GpuTexture texture;
    private final GpuTextureView textureView;
    private final GpuSampler sampler;

    public Texture(int width, int height, GpuFormat format, FilterMode min, FilterMode mag) {
        texture = RenderSystem.getDevice().createTexture("", 15, format, width, height, 1, 1);
        sampler = RenderSystem.getSamplerCache().getSampler(AddressMode.REPEAT, AddressMode.REPEAT, min, mag, false);

        textureView = RenderSystem.getDevice().createTextureView(texture);
    }

    public int getWidth() {
        return texture.getWidth(0);
    }

    public int getHeight() {
        return texture.getHeight(0);
    }

    public GpuTextureView getTextureView() {
        return textureView;
    }

    public GpuSampler getSampler() {
        return sampler;
    }

    @Override
    public void close() {
        textureView.close();
        texture.close();
    }

    public void upload(byte[] bytes) {
        upload(BufferUtils.createByteBuffer(bytes.length).put(bytes));
    }

    public void upload(ByteBuffer buffer) {
        buffer.rewind();
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture, buffer, 0, 0, 0, 0, getWidth(), getHeight());
    }

    public static Texture readResource(String path, boolean flipY, FilterMode filter) {
        try (var in = Texture.class.getResourceAsStream(path)) {
            if (in == null) return null;

            var data = TextureUtil.readResource(in).rewind();

            try (MemoryStack stack = MemoryStack.stackPush()) {
                IntBuffer width = stack.mallocInt(1);
                IntBuffer height = stack.mallocInt(1);
                IntBuffer comp = stack.mallocInt(1);

                STBImage.stbi_set_flip_vertically_on_load(flipY);
                ByteBuffer image = STBImage.stbi_load_from_memory(data, width, height, comp, 4);

                var texture = new Texture(width.get(0), height.get(0), GpuFormat.RGBA8_UNORM, filter, filter);
                texture.upload(image);

                STBImage.stbi_image_free(image);
                STBImage.stbi_set_flip_vertically_on_load(false);

                return texture;
            }
        } catch (IOException _) {
            return null;
        }
    }
}
