package com.noctra.zuckerwars.client.monster;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.noctra.zuckerwars.config.ZuckerwarsClientConfig;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** update6: chromatic outline around a player on a M0N5T3R rush. */
public class MonsterOutlineLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final ResourceLocation SWIRL = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");
    final PlayerModel<AbstractClientPlayer> outer;

    public MonsterOutlineLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, boolean slim) {
        super(parent);
        outer = new PlayerModel<>(LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(0.58f), slim), 64, 64).bakeRoot(), slim);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!ZuckerwarsClientConfig.MONSTER_OUTLINE.get()) return;
        float k = MonsterClient.strength(entity.getId(), partialTicks);
        if (k <= 0.01f) return;
        getParentModel().copyPropertiesTo(outer);
        outer.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        outer.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float t = ageInTicks;
        float jitter = 0.022f + 0.012f * (float) Math.sin(t * 1.9f);
        int a = Math.min(255, Math.max(20, (int) (k * 200)));
        int red = (a << 24) | 0xFF2848;
        int cyan = (a << 24) | 0x28F0FF;
        RenderType rt = RenderType.energySwirl(SWIRL, (t * 0.015f) % 1.0f, (t * 0.01f) % 1.0f);
        poseStack.pushPose();
        poseStack.translate(-jitter, 0, 0);
        VertexConsumer vc1 = buffer.getBuffer(rt);
        outer.renderToBuffer(poseStack, vc1, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, red);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(jitter, 0, 0);
        VertexConsumer vc2 = buffer.getBuffer(rt);
        outer.renderToBuffer(poseStack, vc2, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, cyan);
        poseStack.popPose();
    }
}
