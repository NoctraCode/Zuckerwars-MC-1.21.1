package com.noctra.zuckerwars.client.zborg;

import java.lang.reflect.Field;
import java.util.Map;

import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.entity.zborg.ZborgEntities;

import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.CaveSpiderRenderer;
import net.minecraft.client.renderer.entity.ChestedHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.PiglinRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * update7 / 1.21.1 fix1: Zuckerborg mobs reuse the 1.21.1 vanilla renderer of their counterpart; ZborgSkinLayer repaints them.
 * Explicit overrides are registered for vanilla 1.21.1 renderers that key texture maps on EntityType (ChestedHorseRenderer,
 * UndeadHorseRenderer, PiglinRenderer) so Zuckerborg subclasses never return null or throw IllegalArgumentException,
 * plus Zuckerborg villager profession and spider eye layers.
 */
public final class ZborgClient {
    private static final ResourceLocation TEX_DONKEY = ZborgSkinLayer.remap(ResourceLocation.withDefaultNamespace("textures/entity/horse/donkey.png"));
    private static final ResourceLocation TEX_MULE = ZborgSkinLayer.remap(ResourceLocation.withDefaultNamespace("textures/entity/horse/mule.png"));
    private static final ResourceLocation TEX_ZOMBIE_HORSE = ZborgSkinLayer.remap(ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_zombie.png"));
    private static final ResourceLocation TEX_SKELETON_HORSE = ZborgSkinLayer.remap(ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_skeleton.png"));
    private static final ResourceLocation TEX_PIGLIN = ZborgSkinLayer.remap(ResourceLocation.withDefaultNamespace("textures/entity/piglin/piglin.png"));
    private static final ResourceLocation TEX_PIGLIN_BRUTE = ZborgSkinLayer.remap(ResourceLocation.withDefaultNamespace("textures/entity/piglin/piglin_brute.png"));
    private static final ResourceLocation TEX_ZOMBIFIED_PIGLIN = ZborgSkinLayer.remap(ResourceLocation.withDefaultNamespace("textures/entity/piglin/zombified_piglin.png"));
    private static final RenderType ZBORG_SPIDER_EYES = RenderType.eyes(
        ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/entity/zborg/spider/spider_eyes_glow.png")
    );

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        if (ZborgEntities.VANILLA_OF.isEmpty()) ZborgEntities.ensureLinked();
        Map<EntityType<?>, EntityRendererProvider<?>> providers = getVanillaProviders();
        for (var entry : ZborgEntities.VANILLA_OF.entrySet()) {
            EntityType<?> zborgType = entry.getKey();
            EntityType<?> vanillaType = entry.getValue();
            EntityRendererProvider override = customProviderFor(zborgType);
            if (override != null) {
                e.registerEntityRenderer((EntityType) zborgType, (EntityRendererProvider) override);
                continue;
            }
            EntityRendererProvider<?> provider = providers != null ? providers.get(vanillaType) : null;
            if (provider != null) {
                e.registerEntityRenderer((EntityType) zborgType, (EntityRendererProvider) provider);
            } else {
                Zuckerwars.LOGGER.warn("[Zuckerwars] No vanilla renderer provider found for {} (vanilla {})", zborgType, vanillaType);
            }
        }
    }

    @SuppressWarnings("rawtypes")
    private static EntityRendererProvider customProviderFor(EntityType<?> zborgType) {
        if (zborgType == ZborgEntities.DONKEY.get()) {
            return ctx -> new ChestedHorseRenderer<AbstractChestedHorse>(ctx, 0.87F, ModelLayers.DONKEY) {
                @Override public ResourceLocation getTextureLocation(AbstractChestedHorse entity) { return TEX_DONKEY; }
            };
        }
        if (zborgType == ZborgEntities.MULE.get()) {
            return ctx -> new ChestedHorseRenderer<AbstractChestedHorse>(ctx, 0.92F, ModelLayers.MULE) {
                @Override public ResourceLocation getTextureLocation(AbstractChestedHorse entity) { return TEX_MULE; }
            };
        }
        if (zborgType == ZborgEntities.ZOMBIE_HORSE.get()) {
            return ctx -> new UndeadHorseRenderer(ctx, ModelLayers.ZOMBIE_HORSE) {
                @Override public ResourceLocation getTextureLocation(AbstractHorse entity) { return TEX_ZOMBIE_HORSE; }
            };
        }
        if (zborgType == ZborgEntities.SKELETON_HORSE.get()) {
            return ctx -> new UndeadHorseRenderer(ctx, ModelLayers.SKELETON_HORSE) {
                @Override public ResourceLocation getTextureLocation(AbstractHorse entity) { return TEX_SKELETON_HORSE; }
            };
        }
        if (zborgType == ZborgEntities.PIGLIN.get()) {
            return ctx -> new PiglinRenderer(ctx, ModelLayers.PIGLIN, ModelLayers.PIGLIN_INNER_ARMOR, ModelLayers.PIGLIN_OUTER_ARMOR, false) {
                @Override public ResourceLocation getTextureLocation(Mob entity) { return TEX_PIGLIN; }
            };
        }
        if (zborgType == ZborgEntities.PIGLIN_BRUTE.get()) {
            return ctx -> new PiglinRenderer(ctx, ModelLayers.PIGLIN_BRUTE, ModelLayers.PIGLIN_BRUTE_INNER_ARMOR, ModelLayers.PIGLIN_BRUTE_OUTER_ARMOR, false) {
                @Override public ResourceLocation getTextureLocation(Mob entity) { return TEX_PIGLIN_BRUTE; }
            };
        }
        if (zborgType == ZborgEntities.ZOMBIFIED_PIGLIN.get()) {
            return ctx -> new PiglinRenderer(ctx, ModelLayers.ZOMBIFIED_PIGLIN, ModelLayers.ZOMBIFIED_PIGLIN_INNER_ARMOR, ModelLayers.ZOMBIFIED_PIGLIN_OUTER_ARMOR, true) {
                @Override public ResourceLocation getTextureLocation(Mob entity) { return TEX_ZOMBIFIED_PIGLIN; }
            };
        }
        if (zborgType == ZborgEntities.SPIDER.get()) {
            return ctx -> new SpiderRenderer<Spider>(ctx) {
                {
                    this.layers.removeIf(l -> l instanceof SpiderEyesLayer);
                    this.addLayer(zborgSpiderEyes(this));
                }
                @Override public ResourceLocation getTextureLocation(Spider entity) { return ZborgSkinLayer.remap(super.getTextureLocation(entity)); }
            };
        }
        if (zborgType == ZborgEntities.CAVE_SPIDER.get()) {
            return ctx -> new CaveSpiderRenderer(ctx) {
                {
                    this.layers.removeIf(l -> l instanceof SpiderEyesLayer);
                    this.addLayer(zborgSpiderEyes(this));
                }
                @Override public ResourceLocation getTextureLocation(CaveSpider entity) { return ZborgSkinLayer.remap(super.getTextureLocation(entity)); }
            };
        }
        if (zborgType == ZborgEntities.VILLAGER.get()) {
            return ctx -> new VillagerRenderer(ctx) {
                {
                    this.layers.removeIf(l -> l instanceof VillagerProfessionLayer);
                    this.addLayer(new ZborgVillagerProfessionLayer<>(this, ctx.getResourceManager(), "villager"));
                }
                @Override public ResourceLocation getTextureLocation(Villager entity) { return ZborgSkinLayer.remap(super.getTextureLocation(entity)); }
            };
        }
        if (zborgType == ZborgEntities.COW.get()) {
            return ctx -> new net.minecraft.client.renderer.entity.CowRenderer(ctx) {
                @Override public ResourceLocation getTextureLocation(net.minecraft.world.entity.animal.Cow entity) { return ZborgSkinLayer.remap(super.getTextureLocation(entity)); }
            };
        }
        if (zborgType == ZborgEntities.PIG.get()) {
            return ctx -> new net.minecraft.client.renderer.entity.PigRenderer(ctx) {
                @Override public ResourceLocation getTextureLocation(net.minecraft.world.entity.animal.Pig entity) { return ZborgSkinLayer.remap(super.getTextureLocation(entity)); }
            };
        }
        return null;
    }

    private static <T extends Spider, M extends SpiderModel<T>> EyesLayer<T, M> zborgSpiderEyes(RenderLayerParent<T, M> parent) {
        return new EyesLayer<>(parent) {
            @Override public RenderType renderType() { return ZBORG_SPIDER_EYES; }
        };
    }

    @SuppressWarnings("unchecked")
    private static Map<EntityType<?>, EntityRendererProvider<?>> getVanillaProviders() {
        try {
            Field f = EntityRenderers.class.getDeclaredField("PROVIDERS");
            f.setAccessible(true);
            return (Map<EntityType<?>, EntityRendererProvider<?>>) f.get(null);
        } catch (Throwable t) {
            Zuckerwars.LOGGER.error("[Zuckerwars] Failed to access EntityRenderers.PROVIDERS", t);
            return null;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void addLayers(EntityRenderersEvent.AddLayers e) {
        if (ZborgEntities.VANILLA_OF.isEmpty()) ZborgEntities.ensureLinked();
        for (EntityType<?> z : ZborgEntities.VANILLA_OF.keySet()) {
            try {
                Object r = e.getRenderer((EntityType) z);
                if (r instanceof LivingEntityRenderer lr) {
                    lr.addLayer(new ZborgSkinLayer(lr));
                }
            } catch (Throwable t) {
                Zuckerwars.LOGGER.warn("Zuckerborg skin layer failed for {}", z, t);
            }
        }
    }

    private ZborgClient() {}
}
