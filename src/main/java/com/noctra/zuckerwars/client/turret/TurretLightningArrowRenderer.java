package com.noctra.zuckerwars.client.turret;

import com.noctra.zuckerwars.entity.turret.TurretLightningArrow;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** update8: Renders TurretLightningArrow; its blue lightning VFX aura is drawn via Iris-hooked VfxRenderTypes in TurretVfxClient. */
public class TurretLightningArrowRenderer extends ArrowRenderer<TurretLightningArrow> {
    private static final ResourceLocation ARROW_TEX = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/arrow.png");

    public TurretLightningArrowRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public ResourceLocation getTextureLocation(TurretLightningArrow entity) { return ARROW_TEX; }
}
