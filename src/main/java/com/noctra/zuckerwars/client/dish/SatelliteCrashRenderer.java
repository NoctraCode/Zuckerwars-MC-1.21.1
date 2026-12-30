package com.noctra.zuckerwars.client.dish;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.admiral.ZuckerGlowLayer;
import com.noctra.zuckerwars.entity.satellite.SatelliteCrash;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** update6: GeckoLib 4 renderer for the falling satellite. */
public class SatelliteCrashRenderer extends GeoEntityRenderer<SatelliteCrash> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "satellite");

    public SatelliteCrashRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
        this.shadowRadius = 0f;
    }

    @Override
    public boolean shouldRender(SatelliteCrash s, Frustum frustum, double x, double y, double z) {
        var off = s.visualOffset(0);
        AABB box = s.getBoundingBox().move(off).minmax(s.getBoundingBox()).inflate(10, 6, 10);
        return frustum.isVisible(box);
    }

    @Override
    protected void applyRotations(SatelliteCrash s, PoseStack ps, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        var off = s.visualOffset(partialTick);
        ps.translate(off.x, off.y, off.z);
        float yaw = Mth.rotLerp(partialTick, s.yRotO, s.getYRot());
        super.applyRotations(s, ps, ageInTicks, yaw, partialTick, nativeScale);
        if (s.phase() == SatelliteCrash.FALL) {
            ps.translate(0, 1.5f, 0);
            ps.mulPose(Axis.XP.rotationDegrees(s.divePitch() * 0.6f));
            ps.mulPose(Axis.ZP.rotationDegrees(ageInTicks * 1.5f));
            ps.translate(0, -1.5f, 0);
        } else if (s.clientPhaseTicks > SatelliteCrash.SHATTER_TICKS + 4) {
            ps.scale(0.0001f, 0.0001f, 0.0001f);
        }
    }
}
