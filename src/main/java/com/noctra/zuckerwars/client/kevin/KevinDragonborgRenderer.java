package com.noctra.zuckerwars.client.kevin;

import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.admiral.ZuckerGlowLayer;
import com.noctra.zuckerwars.entity.boss.kevindragonborg.KevinDragonborg;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** update9: GeckoLib 4 renderer for Enderborg Dragon. */
public class KevinDragonborgRenderer extends GeoEntityRenderer<KevinDragonborg> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "enderborg_dragon");

    public KevinDragonborgRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
        this.shadowRadius = 2.8f;
    }
}
