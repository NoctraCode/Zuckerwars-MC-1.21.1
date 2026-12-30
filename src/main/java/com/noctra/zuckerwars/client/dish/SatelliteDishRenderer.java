package com.noctra.zuckerwars.client.dish;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.block.dish.SatelliteDishBlockEntity;
import com.noctra.zuckerwars.client.admiral.ZuckerGlowLayer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** update6: GeckoLib 4 renderer for the Satellite Dish. */
public class SatelliteDishRenderer extends GeoBlockRenderer<SatelliteDishBlockEntity> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "satellite_dish");

    public SatelliteDishRenderer(BlockEntityRendererProvider.Context ctx) {
        super(new DefaultedBlockGeoModel<>(ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
    }

    @Override
    public void preRender(PoseStack poseStack, SatelliteDishBlockEntity be, BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, be, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
        if (!isReRender) {
            try { DishClient.seen(be); } catch (Throwable ignored) {}
            model.getBone("emitter").ifPresent(b -> b.setTrackingMatrices(true));
        }
    }

    @Override
    public void renderFinal(PoseStack poseStack, SatelliteDishBlockEntity be, BakedGeoModel model, MultiBufferSource bufferSource,
                            VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.renderFinal(poseStack, be, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, colour);
        model.getBone("emitter").ifPresent(b -> {
            var wp = b.getWorldPosition();
            DishClient.emitter(be.getBlockPos(), new Vec3(wp.x, wp.y, wp.z));
        });
    }

    @Override
    public AABB getRenderBoundingBox(SatelliteDishBlockEntity be) {
        BlockPos p = be.getBlockPos();
        return new AABB(p.getX() - 2, p.getY(), p.getZ() - 2, p.getX() + 3, p.getY() + 6, p.getZ() + 3);
    }

    @Override
    public int getViewDistance() { return 128; }
}
