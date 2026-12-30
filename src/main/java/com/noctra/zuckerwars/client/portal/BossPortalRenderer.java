package com.noctra.zuckerwars.client.portal;

import com.mojang.blaze3d.vertex.PoseStack;
import com.noctra.zuckerwars.client.vfx.VfxRenderTypes;
import com.noctra.zuckerwars.world.portal.BossPortalBlock;
import com.noctra.zuckerwars.world.portal.BossPortalBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Boss portal interior cell: one swirling additive quad in the portal plane; UVs span the whole 5x8 interior so the swirl is continuous. */
public class BossPortalRenderer implements BlockEntityRenderer<BossPortalBlockEntity> {
    public BossPortalRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(BossPortalBlockEntity be, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState bs = be.getBlockState();
        Direction.Axis axis = bs.hasProperty(BossPortalBlock.AXIS) ? bs.getValue(BossPortalBlock.AXIS) : Direction.Axis.X;
        int pu = bs.hasProperty(BossPortalBlock.PU) ? bs.getValue(BossPortalBlock.PU) : 0;
        int pv = bs.hasProperty(BossPortalBlock.PV) ? bs.getValue(BossPortalBlock.PV) : 0;
        RenderType type = VfxRenderTypes.portal();
        boolean bothSides = type == RenderType.lightning();
        float u0 = pu / 5f, u1 = (pu + 1) / 5f, v0 = 1f - (pv + 1) / 8f, v1 = 1f - pv / 8f;
        boolean xAxis = axis == Direction.Axis.X;
        VfxRenderTypes.submit(buffer, poseStack, type, (pose, vc) -> {
            try {
                float[][] q = xAxis
                    ? new float[][] {{0, 0, 0.5f}, {1, 0, 0.5f}, {1, 1, 0.5f}, {0, 1, 0.5f}}
                    : new float[][] {{0.5f, 0, 0}, {0.5f, 0, 1}, {0.5f, 1, 1}, {0.5f, 1, 0}};
                float[][] uv = {{u0, v1}, {u1, v1}, {u1, v0}, {u0, v0}};
                int[] order = {0, 1, 2, 3};
                for (int pass = 0; pass < (bothSides ? 2 : 1); pass++) {
                    for (int k = 0; k < 4; k++) {
                        int i = pass == 0 ? order[k] : order[3 - k];
                        vc.addVertex(pose, q[i][0], q[i][1], q[i][2]).setUv(uv[i][0], uv[i][1]).setColor(0x7F, 0xD8, 0xFF, 210);
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    @Override
    public int getViewDistance() { return 160; }
}
