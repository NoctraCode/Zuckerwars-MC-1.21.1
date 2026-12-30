package com.noctra.zuckerwars.client.zborg;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.noctra.zuckerwars.Zuckerwars;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * update7/8: paints a Zuckerborg mob with its pale-blue circuit retexture and pulsing light-blue circuit glowmask.
 */
public class ZborgSkinLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    static final Map<Class<?>, Method> TEX = new ConcurrentHashMap<>();
    static final Map<ResourceLocation, ResourceLocation> MAP = new ConcurrentHashMap<>();
    static final Map<ResourceLocation, ResourceLocation> GLOW_MAP = new ConcurrentHashMap<>();
    final LivingEntityRenderer<T, M> owner;

    public ZborgSkinLayer(LivingEntityRenderer<T, M> owner) {
        super(owner);
        this.owner = owner;
    }

    ResourceLocation vanillaTexture(T entity) {
        try {
            Method m = TEX.computeIfAbsent(owner.getClass(), c -> {
                for (Class<?> k = c; k != null; k = k.getSuperclass()) {
                    for (Method mm : k.getDeclaredMethods()) {
                        if (mm.getName().equals("getTextureLocation") && mm.getParameterCount() == 1 && mm.getReturnType() == ResourceLocation.class) {
                            mm.setAccessible(true);
                            return mm;
                        }
                    }
                }
                return null;
            });
            if (m == null) return null;
            return (ResourceLocation) m.invoke(owner, entity);
        } catch (Throwable t) {
            return null;
        }
    }

    public static ResourceLocation remapGlow(ResourceLocation v) {
        return GLOW_MAP.computeIfAbsent(v, id -> {
            ResourceLocation base = remap(id);
            String p = base.getPath();
            if (p.endsWith(".png")) return ResourceLocation.fromNamespaceAndPath(base.getNamespace(), p.substring(0, p.length() - 4) + "_glow.png");
            return base;
        });
    }

    public static ResourceLocation remap(ResourceLocation v) {
        return MAP.computeIfAbsent(v, id -> {
            String p = id.getPath();
            if (!id.getNamespace().equals("minecraft") || !p.startsWith("textures/entity/")) return id;
            return ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/entity/zborg/" + p.substring("textures/entity/".length()));
        });
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buffer, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        ResourceLocation v = vanillaTexture(entity);
        if (v == null) return;
        boolean alreadyRemapped = v.getNamespace().equals(Zuckerwars.MODID) && v.getPath().startsWith("textures/entity/zborg/");
        ResourceLocation tex = alreadyRemapped ? v : remap(v);
        ResourceLocation glowTex = remapGlow(v);
        M model = getParentModel();
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0f);
        ps.pushPose();
        if (!alreadyRemapped) {
            ps.scale(1.004f, 1.004f, 1.004f);
            VertexConsumer baseVc = buffer.getBuffer(RenderType.entityCutoutNoCull(tex));
            model.renderToBuffer(ps, baseVc, light, overlay);
        } else {
            ps.scale(1.002f, 1.002f, 1.002f);
        }
        float pulse = 0.72f + 0.28f * (float) Math.sin(ageInTicks * 0.18f);
        int a = (int) (pulse * 255);
        int col = (a << 24) | ((int) (145 * pulse) << 16) | ((int) (235 * pulse) << 8) | (int) (255 * pulse);
        VertexConsumer glowVc = buffer.getBuffer(RenderType.eyes(glowTex));
        model.renderToBuffer(ps, glowVc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, col);
        ps.popPose();
    }
}
