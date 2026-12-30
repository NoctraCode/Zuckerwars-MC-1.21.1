package com.noctra.zuckerwars.client.admiral;

import com.mojang.blaze3d.vertex.PoseStack;
import com.noctra.zuckerwars.client.vfx.VfxManager;
import com.noctra.zuckerwars.client.vfx.VfxRenderTypes;
import com.noctra.zuckerwars.entity.boss.grandadmiral.AdmiralBolt;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Laser bolt: a GPU energy streak along its velocity (no texture, no particles). */
public class AdmiralBoltRenderer extends EntityRenderer<AdmiralBolt> {
    private static final ResourceLocation BLANK = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public AdmiralBoltRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0;
    }

    @Override
    public ResourceLocation getTextureLocation(AdmiralBolt bolt) { return BLANK; }

    @Override
    public void render(AdmiralBolt bolt, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (VfxRenderTypes.mode() == com.noctra.zuckerwars.vfx.VfxMode.VANILLA) {
            super.render(bolt, entityYaw, partialTicks, poseStack, buffer, packedLight);
            return;
        }
        double x = Mth.lerp(partialTicks, bolt.xo, bolt.getX());
        double y = Mth.lerp(partialTicks, bolt.yo, bolt.getY());
        double z = Mth.lerp(partialTicks, bolt.zo, bolt.getZ());
        Vec3 camLocal = this.entityRenderDispatcher.camera.getPosition().subtract(x, y, z);
        Vec3 v = bolt.getDeltaMovement();
        Vec3 dir = v.lengthSqr() > 1.0E-6 ? v.normalize() : bolt.getLookAngle();
        int phase = bolt.phase();
        VfxRenderTypes.submit(buffer, poseStack, VfxRenderTypes.energy(), (pose, vc) -> {
            try {
                VfxManager.Geo g = new VfxManager.Geo(pose, vc, camLocal);
                Vec3 head = dir.scale(0.4), tail = dir.scale(-1.6);
                g.strip(head, tail, 0.22f, VfxManager.core(phase), 0.75f);
                g.strip(head, tail.scale(0.6), 0.08f, VfxManager.hot(phase), 1f);
                g.glow(head, 0.35f, VfxManager.hot(phase), 0.8f);
            } catch (Throwable ignored) {}
        });
        super.render(bolt, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
