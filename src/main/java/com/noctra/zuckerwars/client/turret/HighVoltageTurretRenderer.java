package com.noctra.zuckerwars.client.turret;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.entity.turret.HighVoltageSentryTurret;
import com.noctra.zuckerwars.entity.turret.ZuckerborgHighVoltageTurret;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * update10 (Steps 1 & 2): Shared 2-block-tall futuristic High Voltage Turret renderer.
 * Stationary armored base, 360-degree rotating yoke, pitching dispenser-style turret head on top,
 * and a futuristic Tesla coil assembly mounted on the end of the barrel (primary induction windings,
 * copper/cyan coil rings, toroidal top-load capacitor ring, and glowing discharge electrode).
 */
public class HighVoltageTurretRenderer<T extends Mob> extends EntityRenderer<T> {
    public static final ResourceLocation TEX_HV = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/entity/high_voltage_turret.png");

    public HighVoltageTurretRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.55f;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) { return TEX_HV; }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack ps, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, ps, buffer, packedLight);
        float turretYaw = 0f, turretPitch = 0f;
        boolean locked = false, firing = false, powered = true;
        if (entity instanceof ZuckerborgHighVoltageTurret zt) {
            turretYaw = zt.turretYaw(); turretPitch = zt.turretPitch(); locked = zt.isLocked(); firing = zt.isFiring(); powered = true;
        } else if (entity instanceof HighVoltageSentryTurret pst) {
            turretYaw = pst.turretYaw(); turretPitch = pst.turretPitch(); locked = pst.isLocked(); firing = pst.isFiring(); powered = pst.isPowered();
        }
        boolean hurt = entity.hurtTime > 0;
        float age = entity.tickCount + partialTicks;
        int light = packedLight;
        int overlay = OverlayTexture.pack(OverlayTexture.u(0f), OverlayTexture.v(hurt));
        int tint = hurt ? 0xFFFF8888 : 0xFFFFFFFF;
        int glowLight = powered ? 0xF000F0 : light;
        int glowTint = firing ? 0xFFE8FFFF : (powered ? 0xFF88F0FF : 0xFF556677);

        ps.pushPose();
        // 1. Stationary armored base pedestal (y = 0.0 .. 0.96)
        { var vc = buffer.getBuffer(RenderType.entityCutout(TEX_HV)); var pose = ps.last();
            // Wide armored footplate
            TurretRenderer.box(pose, vc, -0.46f, 0.00f, -0.46f, 0.46f, 0.18f, 0.46f, 0f, 0f, 0.5f, 0.25f, light, overlay, tint);
            // Armored high-voltage core column
            TurretRenderer.box(pose, vc, -0.28f, 0.18f, -0.28f, 0.28f, 0.88f, 0.28f, 0f, 0.25f, 0.5f, 0.75f, light, overlay, tint);
            // 4 corner stabilizer struts with insulated capacitor fins
            TurretRenderer.box(pose, vc, -0.42f, 0.18f, -0.42f, -0.26f, 0.64f, -0.26f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            TurretRenderer.box(pose, vc,  0.26f, 0.18f, -0.42f,  0.42f, 0.64f, -0.26f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            TurretRenderer.box(pose, vc, -0.42f, 0.18f,  0.26f, -0.26f, 0.64f,  0.42f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            TurretRenderer.box(pose, vc,  0.26f, 0.18f,  0.26f,  0.42f, 0.64f,  0.42f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            // Glowing electric collar at swivel base
            TurretRenderer.box(pose, vc, -0.34f, 0.86f, -0.34f, 0.34f, 0.96f, 0.34f, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, glowTint);
        }

        // 2. Rotating base / swivel yoke (rotates 360 degrees around Y)
        ps.translate(0.0f, 0.96f, 0.0f);
        ps.mulPose(Axis.YP.rotationDegrees(-turretYaw));
        { var vc = buffer.getBuffer(RenderType.entityCutout(TEX_HV)); var pose = ps.last();
            TurretRenderer.box(pose, vc, -0.36f, 0.00f, -0.36f, 0.36f, 0.14f, 0.36f, 0f, 0f, 0.5f, 0.25f, light, overlay, tint);
            TurretRenderer.box(pose, vc, -0.38f, 0.14f, -0.14f, -0.28f, 0.66f, 0.14f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            TurretRenderer.box(pose, vc,  0.28f, 0.14f, -0.14f,  0.38f, 0.66f, 0.14f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
        }

        // 3. Dispenser-style turret head on top + futuristic Tesla coil on the end of the barrel (pitches +-90 deg)
        ps.translate(0.0f, 0.56f, 0.0f);
        ps.mulPose(Axis.XP.rotationDegrees(turretPitch));
        { var vc = buffer.getBuffer(RenderType.entityCutout(TEX_HV)); var pose = ps.last();
            // Main dispenser-style turret housing
            TurretRenderer.box(pose, vc, -0.32f, -0.32f, -0.34f, 0.32f, 0.32f, 0.34f, 0f, 0.25f, 0.5f, 0.75f, light, overlay, tint);
            // Glowing high-voltage side busbars
            TurretRenderer.box(pose, vc, -0.35f, -0.14f, -0.26f, -0.32f, 0.14f, 0.26f, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, glowTint);
            TurretRenderer.box(pose, vc,  0.32f, -0.14f, -0.26f,  0.35f, 0.14f, 0.26f, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, glowTint);
            // Top sensor fin / HV optic
            int opticTint = firing ? 0xFFFFFFFF : (locked ? 0xFF80F8FF : glowTint);
            TurretRenderer.box(pose, vc, -0.12f, 0.32f, -0.18f, 0.12f, 0.46f, 0.22f, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, opticTint);

            // Forward dispenser aperture collar
            TurretRenderer.box(pose, vc, -0.18f, -0.18f, 0.34f, 0.18f, 0.18f, 0.44f, 0.5f, 0f, 0.75f, 0.5f, light, overlay, tint);
            // Core high-voltage barrel shaft
            TurretRenderer.box(pose, vc, -0.075f, -0.075f, 0.42f, 0.075f, 0.075f, 0.92f, 0f, 0.75f, 0.5f, 1.0f, light, overlay, tint);

            // Tesla coil induction windings (3 stepped glowing coil rings along the barrel)
            TurretRenderer.box(pose, vc, -0.16f, -0.16f, 0.48f, 0.16f, 0.16f, 0.53f, 0.75f, 0f, 1.0f, 0.5f, glowLight, overlay, glowTint);
            TurretRenderer.box(pose, vc, -0.15f, -0.15f, 0.59f, 0.15f, 0.15f, 0.64f, 0.75f, 0f, 1.0f, 0.5f, glowLight, overlay, glowTint);
            TurretRenderer.box(pose, vc, -0.14f, -0.14f, 0.70f, 0.14f, 0.14f, 0.75f, 0.75f, 0f, 1.0f, 0.5f, glowLight, overlay, glowTint);

            // Tesla coil top-load toroidal ring at the end of the barrel (4 segments around the tip)
            float tz0 = 0.80f, tz1 = 0.89f;
            TurretRenderer.box(pose, vc, -0.20f,  0.12f, tz0,  0.20f,  0.20f, tz1, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, glowTint);
            TurretRenderer.box(pose, vc, -0.20f, -0.20f, tz0,  0.20f, -0.12f, tz1, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, glowTint);
            TurretRenderer.box(pose, vc, -0.20f, -0.12f, tz0, -0.12f,  0.12f, tz1, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, glowTint);
            TurretRenderer.box(pose, vc,  0.12f, -0.12f, tz0,  0.20f,  0.12f, tz1, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, glowTint);

            // Central discharge electrode needle protruding from the Tesla coil tip
            int tipTint = firing ? 0xFFFFFFFF : glowTint;
            TurretRenderer.box(pose, vc, -0.045f, -0.045f, 0.88f, 0.045f, 0.045f, 1.02f, 0.5f, 0.5f, 1.0f, 1.0f, glowLight, overlay, tipTint);
        }
        ps.popPose();
    }
}
