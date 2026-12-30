package com.noctra.zuckerwars.client.admiral;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Glowmask layer for all zuckerwars GeckoLib 4 entities/blocks using Iris-safe RenderType.eyes. */
public class ZuckerGlowLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {
    private final Map<ResourceLocation, ResourceLocation> glowmasks = new HashMap<>();

    public ZuckerGlowLayer(GeoRenderer<T> renderer) { super(renderer); }

    @Override
    protected ResourceLocation getTextureResource(T animatable) {
        return glowmasks.computeIfAbsent(getRenderer().getTextureLocation(animatable), AutoGlowingTexture::getEmissiveResource);
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType,
                       MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        ResourceLocation tex = getTextureResource(animatable);
        RenderType glowType = RenderType.eyes(tex);
        getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glowType,
            bufferSource.getBuffer(glowType), partialTick, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }
}
