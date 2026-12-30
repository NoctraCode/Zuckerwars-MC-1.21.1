package com.noctra.zuckerwars.client.admiral;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.vfx.VfxManager;
import com.noctra.zuckerwars.client.vfx.VfxRenderTypes;
import com.noctra.zuckerwars.entity.boss.grandadmiral.ZuckerborgGrandAdmiral;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** GeckoLib 4 renderer for Zuckerborg Grand Admiral. */
public class GrandAdmiralRenderer extends GeoEntityRenderer<ZuckerborgGrandAdmiral> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "zuckerborg_grand_admiral");
    static final String[] LOCATORS = {"aura_center", "eye_left", "eye_right", "fist_left", "fist_right", "foot_left", "foot_right",
        "ground_impact", "laser_muzzle_left", "laser_muzzle_right", "trail_origin"};
    static final String[] VFX_BONES = {"vfx_hand_right", "vfx_hand_left", "vfx_foot_right", "vfx_foot_left",
        "vfx_back_thruster_right", "vfx_back_thruster_left", "vfx_chest_core"};

    public GrandAdmiralRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
        this.shadowRadius = 1.2f;
    }

    @Override
    public RenderType getRenderType(ZuckerborgGrandAdmiral animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        if (animatable.isDistantProxy()) return VfxRenderTypes.distantEntity(texture);
        return super.getRenderType(animatable, texture, bufferSource, partialTick);
    }

    @Override
    public void preRender(PoseStack poseStack, ZuckerborgGrandAdmiral boss, BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, boss, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
        if (!isReRender && !boss.isDistantProxy()) {
            VfxManager.seen(boss);
            for (String n : LOCATORS) model.getBone(n).ifPresent(b -> b.setTrackingMatrices(true));
            for (String n : VFX_BONES) model.getBone(n).ifPresent(b -> b.setTrackingMatrices(true));
        }
    }

    @Override
    public void renderFinal(PoseStack poseStack, ZuckerborgGrandAdmiral boss, BakedGeoModel model, MultiBufferSource bufferSource,
                            VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.renderFinal(poseStack, boss, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, colour);
        if (boss.isDistantProxy()) return;
        int id = boss.getId();
        for (String n : LOCATORS) recordBone(id, n, model);
        for (String n : VFX_BONES) recordBone(id, n, model);
    }

    private static void recordBone(int id, String name, BakedGeoModel model) {
        model.getBone(name).ifPresent(b -> {
            var wp = b.getWorldPosition();
            LocatorCache.put(id, name, new Vec3(wp.x, wp.y, wp.z));
        });
    }
}
