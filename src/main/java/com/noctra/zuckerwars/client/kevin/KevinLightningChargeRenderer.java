package com.noctra.zuckerwars.client.kevin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.noctra.zuckerwars.client.vfx.VfxRenderTypes;
import com.noctra.zuckerwars.entity.boss.kevindragonborg.KevinLightningCharge;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** update9 (Step 4): Iris-hooked glowing blue electric orb renderer for KevinLightningCharge. */
public class KevinLightningChargeRenderer extends EntityRenderer<KevinLightningCharge> {
    private static final ResourceLocation BLANK = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public KevinLightningChargeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(KevinLightningCharge entity) { return BLANK; }

    @Override
    public void render(KevinLightningCharge entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, pose, buffer, packedLight);
        VfxRenderTypes.submit(buffer, pose, VfxRenderTypes.energy(), (entry, vc) -> {
            float r = 0.55f;
            float[][] pts = {
                {0, r, 0}, {0, -r, 0}, {r, 0, 0}, {-r, 0, 0}, {0, 0, r}, {0, 0, -r}
            };
            int[][] quads = {
                {0, 2, 4, 3}, {0, 4, 3, 5}, {1, 4, 2, 5}, {1, 3, 4, 2}
            };
            for (int[] q : quads) {
                for (int idx : q) {
                    float[] p = pts[idx];
                    vc.addVertex(entry, p[0], p[1], p[2])
                      .setColor(0.35f, 0.88f, 1.0f, 0.92f)
                      .setUv(0.5f, 0.5f)
                      .setLight(15728880);
                }
            }
        });
    }
}
