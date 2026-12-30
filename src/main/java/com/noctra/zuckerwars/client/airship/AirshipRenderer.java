package com.noctra.zuckerwars.client.airship;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.admiral.ZuckerGlowLayer;
import com.noctra.zuckerwars.entity.airship.AirshipEntity;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** update11 / 1.21.1 fix2: GeckoLib 4 renderer for SCU Airship: Galleon with Iris-safe ZuckerGlowLayer, entity yaw rotation, and 180-deg bow/ramp alignment. */
public class AirshipRenderer extends GeoEntityRenderer<AirshipEntity> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "scu_airship_galleon");
    public static final float MODEL_FLIP_DEG = 180.0f;

    public AirshipRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
        this.shadowRadius = 0.0f;
    }

    @Override
    protected void applyRotations(AirshipEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        float yaw = Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot());
        super.applyRotations(animatable, poseStack, ageInTicks, yaw, partialTick, nativeScale);
        poseStack.mulPose(Axis.YP.rotationDegrees(MODEL_FLIP_DEG));
    }

    @Override
    public boolean shouldRender(AirshipEntity entity, Frustum frustum, double x, double y, double z) {
        return entity.distanceToSqr(x, y, z) < 512.0 * 512.0;
    }
}
