package com.github.arrivedbog593.borderlesswindow.visual;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;

import java.util.Optional;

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
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            // The light map's own alpha stays as it is.
            .withColorTargetState(new ColorTargetState(new BlendFunction(
                    BlendFactor.ONE, BlendFactor.SRC_ALPHA, BlendFactor.ZERO, BlendFactor.ONE)))
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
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
                    GpuFormat.RGBA8_UNORM, SIZE, SIZE, 1, 1);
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
                () -> "Borderless Window brightness", lightmap, Optional.empty())) {
            pass.setPipeline(PIPELINE);
            RenderSystem.bindDefaultUniforms(pass);
            pass.bindTexture("InSampler", textureView,
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.draw(3, 1, 0, 0);
        }
    }
}
