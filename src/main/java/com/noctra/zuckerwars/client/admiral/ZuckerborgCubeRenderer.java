package com.noctra.zuckerwars.client.admiral;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.vfx.VfxManager;
import com.noctra.zuckerwars.entity.boss.grandadmiral.ZuckerborgCube;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** update3: GeckoLib 4 renderer for the Zuckerborg Cube. */
public class ZuckerborgCubeRenderer extends GeoEntityRenderer<ZuckerborgCube> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "zuckerborg_cube");
    public static final String[] VFX_BONES = {"vfx_core", "vfx_impact", "vfx_face_north", "vfx_face_east", "vfx_face_south", "vfx_face_west", "vfx_face_up", "vfx_face_down"};

    @Override
    protected void applyRotations(ZuckerborgCube animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        float yaw = Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot());
        super.applyRotations(animatable, poseStack, ageInTicks, yaw, partialTick, nativeScale);
    }

    public ZuckerborgCubeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
        this.shadowRadius = 2.5f;
    }

    @Override
    public void preRender(PoseStack poseStack, ZuckerborgCube cube, BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, cube, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
        if (!isReRender) {
            try { VfxManager.seenCube(cube.getId(), cube.getPosition(partialTick).add(0, ZuckerborgCube.SIZE / 2, 0), ZuckerborgCube.SIZE / 2, cube.stage()); } catch (Throwable ignored) {}
            for (String b : VFX_BONES) model.getBone(b).ifPresent(bone -> bone.setTrackingMatrices(true));
        }
    }

    @Override
    public void renderFinal(PoseStack poseStack, ZuckerborgCube cube, BakedGeoModel model, MultiBufferSource bufferSource,
                            VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.renderFinal(poseStack, cube, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, colour);
        int id = cube.getId();
        for (String b : VFX_BONES) {
            model.getBone(b).ifPresent(bone -> {
                var wp = bone.getWorldPosition();
                LocatorCache.put(id, b, new Vec3(wp.x, wp.y, wp.z));
            });
        }
    }
}
