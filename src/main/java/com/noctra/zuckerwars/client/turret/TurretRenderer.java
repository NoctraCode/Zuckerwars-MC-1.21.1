package com.noctra.zuckerwars.client.turret;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.entity.turret.PortableSentryTurret;
import com.noctra.zuckerwars.entity.turret.ZuckerborgTurret;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * update8 (Steps 6 & 7): 2-block-tall futuristic turret renderer with stationary armored base,
 * 360-degree rotating yoke, and pitching dispenser-style turret head on top with glowing blue circuits.
 */
public class TurretRenderer<T extends Mob> extends EntityRenderer<T> {
    public static final ResourceLocation TEX_HOSTILE = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/entity/zuckerborg_turret.png");
    public static final ResourceLocation TEX_SENTRY = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/entity/portable_sentry_turret.png");

    private final boolean sentry;

    public TurretRenderer(EntityRendererProvider.Context ctx, boolean sentry) {
        super(ctx);
        this.sentry = sentry;
        this.shadowRadius = 0.55f;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) { return sentry ? TEX_SENTRY : TEX_HOSTILE; }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack ps, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, ps, buffer, packedLight);
        float turretYaw = 0f, turretPitch = 0f;
        boolean locked = false, powered = true;
        int flash = 0;
        if (entity instanceof ZuckerborgTurret zt) {
            turretYaw = zt.turretYaw(); turretPitch = zt.turretPitch(); locked = zt.isLocked(); flash = zt.fireFlash(); powered = true;
        } else if (entity instanceof PortableSentryTurret pst) {
            turretYaw = pst.turretYaw(); turretPitch = pst.turretPitch(); locked = pst.isLocked(); flash = pst.fireFlash(); powered = pst.isPowered();
        }
        boolean hurt = entity.hurtTime > 0;
        int light = packedLight;
        ResourceLocation tex = sentry ? TEX_SENTRY : TEX_HOSTILE;
                int overlay = OverlayTexture.pack(OverlayTexture.u(0f), OverlayTexture.v(hurt));
        int tint = hurt ? 0xFFFF8888 : 0xFFFFFFFF;

        ps.pushPose();
        // 1. Stationary armored base pedestal (y = 0.0 .. 0.95)
        { var vc = buffer.getBuffer(RenderType.entityCutout(tex)); var pose = ps.last();
            // Wide lower footplate
            box(pose, vc, -0.46f, 0.00f, -0.46f, 0.46f, 0.18f, 0.46f, 0f, 0f, 0.5f, 0.25f, light, overlay, tint);
            // Armored core column
            box(pose, vc, -0.28f, 0.18f, -0.28f, 0.28f, 0.88f, 0.28f, 0f, 0.25f, 0.5f, 0.75f, light, overlay, tint);
            // 4 corner stabilizer struts
            box(pose, vc, -0.42f, 0.18f, -0.42f, -0.26f, 0.62f, -0.26f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            box(pose, vc,  0.26f, 0.18f, -0.42f,  0.42f, 0.62f, -0.26f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            box(pose, vc, -0.42f, 0.18f,  0.26f, -0.26f, 0.62f,  0.42f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            box(pose, vc,  0.26f, 0.18f,  0.26f,  0.42f, 0.62f,  0.42f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            // Glowing blue tech ring collar at base of swivel (dimmed when unpowered)
            int ringLight = powered ? 0xF000F0 : light;
            int ringTint = powered ? tint : 0xFF607080;
            box(pose, vc, -0.34f, 0.86f, -0.34f, 0.34f, 0.96f, 0.34f, 0.5f, 0.5f, 1.0f, 1.0f, ringLight, overlay, ringTint);
        }

        // 2. Rotating base / swivel yoke (rotates 360 degrees around Y)
        ps.translate(0.0f, 0.96f, 0.0f);
        ps.mulPose(Axis.YP.rotationDegrees(-turretYaw));
        { var vc = buffer.getBuffer(RenderType.entityCutout(tex)); var pose = ps.last();
            // Rotating turntable disk
            box(pose, vc, -0.36f, 0.00f, -0.36f, 0.36f, 0.14f, 0.36f, 0f, 0f, 0.5f, 0.25f, light, overlay, tint);
            // Twin vertical yoke arms supporting the dispenser head
            box(pose, vc, -0.38f, 0.14f, -0.14f, -0.28f, 0.66f, 0.14f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            box(pose, vc,  0.28f, 0.14f, -0.14f,  0.38f, 0.66f, 0.14f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
        }

        // 3. Futuristic dispenser-style turret head on top (y ~ 1.35..2.0, pitches +-90 deg)
        ps.translate(0.0f, 0.56f, 0.0f);
        ps.mulPose(Axis.XP.rotationDegrees(turretPitch));
        { var vc = buffer.getBuffer(RenderType.entityCutout(tex)); var pose = ps.last();
            // Main dispenser-cube turret housing (0.64 x 0.64 x 0.68)
            box(pose, vc, -0.32f, -0.32f, -0.34f, 0.32f, 0.32f, 0.34f, 0f, 0.25f, 0.5f, 0.75f, light, overlay, tint);
            // Glowing electric-blue circuit armor bands on left & right of dispenser head
            box(pose, vc, -0.34f, -0.12f, -0.26f, -0.32f, 0.12f, 0.26f, 0.5f, 0.5f, 1.0f, 1.0f, 0xF000F0, overlay, tint);
            box(pose, vc,  0.32f, -0.12f, -0.26f,  0.34f, 0.12f, 0.26f, 0.5f, 0.5f, 1.0f, 1.0f, 0xF000F0, overlay, tint);
            // Top sensor fin / optic lens (glows brighter when target locked)
            int opticTint = locked ? 0xFF80F8FF : tint;
            box(pose, vc, -0.12f, 0.32f, -0.18f, 0.12f, 0.44f, 0.22f, 0.5f, 0.5f, 1.0f, 1.0f, 0xF000F0, overlay, opticTint);
            // Forward dispenser aperture & futuristic turret barrel (+Z is forward in entity space)
            float recoil = flash > 0 ? -0.07f * (flash / 6.0f) : 0f;
            box(pose, vc, -0.16f, -0.16f, 0.34f, 0.16f, 0.16f, 0.42f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            box(pose, vc, -0.09f, -0.09f, 0.40f + recoil, 0.09f, 0.09f, 0.88f + recoil, 0f, 0.75f, 0.5f, 1.0f, light, overlay, tint);
            // Glowing blue lightning emitter muzzle tip
            box(pose, vc, -0.11f, -0.11f, 0.84f + recoil, 0.11f, 0.11f, 0.94f + recoil, 0.5f, 0.5f, 1.0f, 1.0f, 0xF000F0, overlay, 0xFFFFFFFF);
        }
        ps.popPose();
    }

    static void v(PoseStack.Pose pose, VertexConsumer vc, float x, float y, float z, float u, float vv, int light, int overlay, int col, float nx, float ny, float nz) {
        vc.addVertex(pose, x, y, z).setColor(col).setUv(u, vv).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }

    static void box(PoseStack.Pose pose, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1,
            float u0, float v0, float u1, float v1, int light, int overlay, int col) {
        // Outward CCW winding for all 6 faces (fixes backface culling on RenderType.entityCutout)
        // North (-Z)
        v(pose, vc, x1, y0, z0, u0, v0, light, overlay, col, 0, 0, -1); v(pose, vc, x0, y0, z0, u1, v0, light, overlay, col, 0, 0, -1);
        v(pose, vc, x0, y1, z0, u1, v1, light, overlay, col, 0, 0, -1); v(pose, vc, x1, y1, z0, u0, v1, light, overlay, col, 0, 0, -1);
        // South (+Z)
        v(pose, vc, x0, y0, z1, u0, v0, light, overlay, col, 0, 0, 1);  v(pose, vc, x1, y0, z1, u1, v0, light, overlay, col, 0, 0, 1);
        v(pose, vc, x1, y1, z1, u1, v1, light, overlay, col, 0, 0, 1);  v(pose, vc, x0, y1, z1, u0, v1, light, overlay, col, 0, 0, 1);
        // West (-X)
        v(pose, vc, x0, y0, z0, u0, v0, light, overlay, col, -1, 0, 0); v(pose, vc, x0, y0, z1, u1, v0, light, overlay, col, -1, 0, 0);
        v(pose, vc, x0, y1, z1, u1, v1, light, overlay, col, -1, 0, 0); v(pose, vc, x0, y1, z0, u0, v1, light, overlay, col, -1, 0, 0);
        // East (+X)
        v(pose, vc, x1, y0, z1, u0, v0, light, overlay, col, 1, 0, 0);  v(pose, vc, x1, y0, z0, u1, v0, light, overlay, col, 1, 0, 0);
        v(pose, vc, x1, y1, z0, u1, v1, light, overlay, col, 1, 0, 0);  v(pose, vc, x1, y1, z1, u0, v1, light, overlay, col, 1, 0, 0);
        // Bottom (-Y)
        v(pose, vc, x0, y0, z0, u0, v0, light, overlay, col, 0, -1, 0); v(pose, vc, x1, y0, z0, u1, v0, light, overlay, col, 0, -1, 0);
        v(pose, vc, x1, y0, z1, u1, v1, light, overlay, col, 0, -1, 0); v(pose, vc, x0, y0, z1, u0, v1, light, overlay, col, 0, -1, 0);
        // Top (+Y)
        v(pose, vc, x0, y1, z1, u0, v0, light, overlay, col, 0, 1, 0);  v(pose, vc, x1, y1, z1, u1, v0, light, overlay, col, 0, 1, 0);
        v(pose, vc, x1, y1, z0, u1, v1, light, overlay, col, 0, 1, 0);  v(pose, vc, x0, y1, z0, u0, v1, light, overlay, col, 0, 1, 0);
    }
}
