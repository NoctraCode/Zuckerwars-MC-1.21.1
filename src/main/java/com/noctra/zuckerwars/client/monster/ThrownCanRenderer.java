package com.noctra.zuckerwars.client.monster;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.noctra.zuckerwars.entity.monster.ThrownMonsterCan;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** update7: the thrown M0N5T3R can tumbles end over end in flight. */
public class ThrownCanRenderer extends ThrownItemRenderer<ThrownMonsterCan> {
    private final ItemRenderer itemRenderer;

    public ThrownCanRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, 1.1f, false);
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public void render(ThrownMonsterCan entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(1.1f, 1.1f, 1.1f);
        float t = entity.tickCount + partialTicks;
        poseStack.mulPose(Axis.YP.rotationDegrees(t * 14f));
        poseStack.mulPose(Axis.XP.rotationDegrees(t * 23f));
        this.itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
    }
}
