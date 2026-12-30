package com.noctra.zuckerwars.client.zcube;

import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.block.zcube.SimulatedZCubeBlockEntity;
import com.noctra.zuckerwars.client.admiral.ZuckerGlowLayer;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** update9: GeckoLib 4 block entity renderer for the 3x3 rotating Simulated Z Cube. */
public class SimulatedZCubeBlockRenderer extends GeoBlockRenderer<SimulatedZCubeBlockEntity> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "simulated_z_cube");

    public SimulatedZCubeBlockRenderer(BlockEntityRendererProvider.Context ctx) {
        super(new DefaultedBlockGeoModel<>(ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
    }

    @Override
    public AABB getRenderBoundingBox(SimulatedZCubeBlockEntity be) {
        BlockPos p = be.getBlockPos();
        return new AABB(p.getX() - 2, p.getY() - 1, p.getZ() - 2, p.getX() + 3, p.getY() + 4, p.getZ() + 3);
    }

    @Override
    public int getViewDistance() { return 128; }
}
