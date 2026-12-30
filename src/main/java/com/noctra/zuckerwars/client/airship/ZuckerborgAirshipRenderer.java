package com.noctra.zuckerwars.client.airship;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.admiral.ZuckerGlowLayer;
import com.noctra.zuckerwars.entity.airship.ZuckerborgAirshipEntity;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** update15 / 1.21.1 fix2: GeckoLib 4 renderer for Zuckerborg Airship Galleon with entity yaw rotation. */
public class ZuckerborgAirshipRenderer extends GeoEntityRenderer<ZuckerborgAirshipEntity> {
    public static final ResourceLocation MODEL_ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "scu_airship_galleon");
    public static final ResourceLocation TEXTURE_ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/entity/zuckerborg_airship_galleon.png");

    public ZuckerborgAirshipRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(MODEL_ID) {
            @Override
            public ResourceLocation getTextureResource(ZuckerborgAirshipEntity animatable) {
                return TEXTURE_ID;
            }
        });
        addRenderLayer(new ZuckerGlowLayer<>(this));
        this.shadowRadius = 0.0f;
    }

    @Override
    protected void applyRotations(ZuckerborgAirshipEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        float yaw = Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot());
        super.applyRotations(animatable, poseStack, ageInTicks, yaw, partialTick, nativeScale);
        poseStack.mulPose(Axis.YP.rotationDegrees(AirshipRenderer.MODEL_FLIP_DEG));
    }

    @Override
    public boolean shouldRender(ZuckerborgAirshipEntity entity, Frustum frustum, double x, double y, double z) {
        return entity.distanceToSqr(x, y, z) < 512.0 * 512.0;
    }
}
