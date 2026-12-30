package com.noctra.zuckerwars.client.turret;

import com.noctra.zuckerwars.entity.turret.PlasmaCannonOrb;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** update11 Step 2: EntityRenderer for PlasmaCannonOrb (Iris-hooked GPU plasma lightning VFX rendered in PlasmaCannonVfxClient). */
public class PlasmaCannonOrbRenderer extends EntityRenderer<PlasmaCannonOrb> {
    private static final ResourceLocation BLANK = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public PlasmaCannonOrbRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public ResourceLocation getTextureLocation(PlasmaCannonOrb entity) { return BLANK; }
}
