package com.noctra.zuckerwars.client.zborg;

import com.mojang.blaze3d.vertex.PoseStack;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import com.noctra.zuckerwars.client.admiral.ZuckerGlowLayer;
import com.noctra.zuckerwars.simulation.SimulationZCube;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** update7 / 1.21.1 fix2: GeckoLib 4 renderer for Simulation Z Cube with entity yaw rotation. */
public class SimulationZCubeRenderer extends GeoEntityRenderer<SimulationZCube> {
    public SimulationZCubeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(com.noctra.zuckerwars.client.admiral.ZuckerborgCubeRenderer.ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
    }

    @Override
    protected void applyRotations(SimulationZCube animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        float yaw = Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot());
        super.applyRotations(animatable, poseStack, ageInTicks, yaw, partialTick, nativeScale);
    }
}
