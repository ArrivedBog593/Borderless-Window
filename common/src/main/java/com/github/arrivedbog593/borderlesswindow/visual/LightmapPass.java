package com.github.arrivedbog593.borderlesswindow.visual;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.Identifier;

import java.util.OptionalInt;

/**
 * Draws LightmapHandler's cells over Minecraft's finished light map, which
 * since 1.21.2 is drawn by a shader instead of being an image in memory.
 * <p>
 * The cells go into a texture of the same 16x16 size, laid over the light
 * map with a blend that does both jobs: each color keeps as much as the
 * cell's alpha says, and gets the cell's color added.
 * <p>
 * Only Minecraft's own copy shaders are used, and its light map shader is
 * left alone, so a resource pack or a mod that replaces it still counts.
 */
public final class LightmapPass {

    private static final int SIZE = 16;

    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("borderlesswindow", "pipeline/brightness"))
            .withVertexShader("core/screenquad")
            .withFragmentShader("core/blit_screen")
            .withSampler("InSampler")
            // The light map's own alpha stays as it is.
            .withBlend(new BlendFunction(
                    SourceFactor.ONE, DestFactor.SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE))
            .withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
            .build();

    // Made on first use and kept for the whole session: 1 KB each.
    private static NativeImage image;
    private static GpuTexture texture;
    private static GpuTextureView textureView;

    private LightmapPass() {
    }

    public static void draw(GpuTextureView lightmap) {
        if (texture == null) {
            image = new NativeImage(SIZE, SIZE, false);
            texture = RenderSystem.getDevice().createTexture("Borderless Window brightness",
                    GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                    TextureFormat.RGBA8, SIZE, SIZE, 1, 1);
            textureView = RenderSystem.getDevice().createTextureView(texture);
        }
        for (int skyLight = 0; skyLight < SIZE; skyLight++) {
            for (int blockLight = 0; blockLight < SIZE; blockLight++) {
                image.setPixel(blockLight, skyLight, LightmapHandler.cell(blockLight, skyLight));
            }
        }

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.writeToTexture(texture, image);
        try (RenderPass pass = encoder.createRenderPass(
                () -> "Borderless Window brightness", lightmap, OptionalInt.empty())) {
            pass.setPipeline(PIPELINE);
            RenderSystem.bindDefaultUniforms(pass);
            pass.bindTexture("InSampler", textureView,
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.draw(0, 3);
        }
    }
}
