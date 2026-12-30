package com.noctra.zuckerwars.client.vfx;

import java.util.EnumMap;
import java.util.Map;

import org.slf4j.Logger;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.config.ZuckerwarsClientConfig;
import com.noctra.zuckerwars.vfx.VfxMode;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.21.1 VFX RenderType provider.
 * Uses Iris-native vanilla shader shards (POSITION_TEX_COLOR_SHADER for additive energy/portal,
 * RENDERTYPE_BEACON_BEAM_SHADER for translucent SCU/plasma beams & portals) with NO_CULL and COLOR_WRITE
 * so all VFX render cleanly both without shaders and with Iris 1.21.1 shader packs enabled.
 */
public final class VfxRenderTypes {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final ResourceLocation ENERGY_TEXTURE = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/vfx/energy.png");
    public static final ResourceLocation PORTAL_TEXTURE = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/vfx/portal.png");
    public static final ResourceLocation SCU_PORTAL_TEXTURE = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/vfx/scu_portal.png");
    public static final ResourceLocation SCU_RETURN_TEXTURE = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/vfx/scu_return.png");
    public static final ResourceLocation SCU_WHITE_TEXTURE = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/vfx/energy.png");
    public static final ResourceLocation SCU_BEAM_TEXTURE = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/vfx/scu_beam.png");
    public static final ResourceLocation ZCU_CORE_TEXTURE = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "textures/vfx/zcu_beam_core.png");

    public static long packSubmits, plainSubmits;

    public enum ScuTex { PORTAL, RETURN, WHITE, ZCU_CORE }

    private static final RenderType ENERGY_TYPE = createAdditiveType("zuckerwars_vfx_energy", ENERGY_TEXTURE);
    private static final RenderType PORTAL_TYPE = createAdditiveType("zuckerwars_boss_portal", PORTAL_TEXTURE);
    private static final RenderType SCU_BEAM_TYPE = createScuType("zuckerwars_scu_beam", SCU_BEAM_TEXTURE);
    private static final Map<ScuTex, RenderType> SCU_TYPES = new EnumMap<>(ScuTex.class);

    static {
        SCU_TYPES.put(ScuTex.PORTAL, createScuType("zuckerwars_scu_portal", SCU_PORTAL_TEXTURE));
        SCU_TYPES.put(ScuTex.RETURN, createScuType("zuckerwars_scu_return", SCU_RETURN_TEXTURE));
        SCU_TYPES.put(ScuTex.WHITE, createScuType("zuckerwars_scu_white", SCU_WHITE_TEXTURE));
        SCU_TYPES.put(ScuTex.ZCU_CORE, createScuType("zuckerwars_zcu_core", ZCU_CORE_TEXTURE));
    }

    private static RenderType createAdditiveType(String name, ResourceLocation texture) {
        return RenderType.create(
            name,
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            true,
            RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionTexColorShader))
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                .createCompositeState(false)
        );
    }

    private static RenderType createScuType(String name, ResourceLocation texture) {
        return RenderType.create(
            name,
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            true,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_BEACON_BEAM_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                .createCompositeState(false)
        );
    }

    public static VfxMode mode() {
        return ZuckerwarsClientConfig.useVanillaVfx() ? VfxMode.VANILLA : VfxMode.GPU;
    }

    public static void registerWithIris() {
        // In 1.21.1, POSITION_TEX_COLOR_SHADER and RENDERTYPE_BEACON_BEAM_SHADER are natively routed by Iris.
    }

    public static boolean vanillaGlow() {
        return IrisCompat.shaderPackActive();
    }

    public static void logStartup() {
        try {
            IrisCompat.shaderPackActive();
            LOGGER.info("[Zuckerwars] VFX mode: {} (Iris present: {})", mode(), IrisCompat.irisPresent());
        } catch (Throwable t) {
            LOGGER.warn("[Zuckerwars] VFX mode check failed", t);
        }
    }

    public static boolean isCustom(RenderType t) { return false; }
    public static boolean scuBeamCustom(RenderType t) { return false; }

    public static void submit(WorldRenderCompat.Collector collector, PoseStack pose, RenderType type,
                              WorldRenderCompat.CustomGeometryRenderer r) {
        if (type == null || collector == null) return;
        if (IrisCompat.shadowPass()) return;
        if (IrisCompat.shaderPackActive()) packSubmits++; else plainSubmits++;
        collector.submitCustomGeometry(pose, type, r);
    }

    public static WorldRenderCompat.CustomGeometryRenderer shadowSafe(WorldRenderCompat.CustomGeometryRenderer r) {
        return (pose, vc) -> { if (!IrisCompat.shadowPass()) r.render(pose, vc); };
    }

    public static RenderType energy() { return ENERGY_TYPE; }
    public static RenderType portal() { return PORTAL_TYPE; }
    public static RenderType scuBeam() { return SCU_BEAM_TYPE; }

    public static RenderType scu(ScuTex which) {
        return SCU_TYPES.getOrDefault(which, SCU_BEAM_TYPE);
    }

    public static RenderType distantEntity(ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    public static void reset() {}

    private VfxRenderTypes() {}

    /** 1.21.1 direct MultiBufferSource submit overload. */
    public static void submit(MultiBufferSource buffer, PoseStack pose, RenderType type,
                              WorldRenderCompat.CustomGeometryRenderer r) {
        if (type == null || buffer == null) return;
        if (IrisCompat.shadowPass()) return;
        if (IrisCompat.shaderPackActive()) packSubmits++; else plainSubmits++;
        var vc = buffer.getBuffer(type);
        r.render(pose.last(), vc);
    }
}
