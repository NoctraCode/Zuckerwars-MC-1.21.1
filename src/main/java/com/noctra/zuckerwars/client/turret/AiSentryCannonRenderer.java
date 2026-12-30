package com.noctra.zuckerwars.client.turret;

import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.admiral.ZuckerGlowLayer;
import com.noctra.zuckerwars.entity.turret.AiSentryCannon;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** update11: GeckoLib 4 renderer for the AI Sentry Cannon. */
public class AiSentryCannonRenderer extends GeoEntityRenderer<AiSentryCannon> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "ai_sentry_cannon");

    public AiSentryCannonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(ID));
        addRenderLayer(new ZuckerGlowLayer<>(this));
        this.shadowRadius = 1.2f;
    }
}
