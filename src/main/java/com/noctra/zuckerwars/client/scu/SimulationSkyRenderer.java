package com.noctra.zuckerwars.client.scu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** update8: Simulation space sky (responds to day/night; VFX dome rendered via SimulationSkyVfx). */
public final class SimulationSkyRenderer extends DimensionSpecialEffects {
    public SimulationSkyRenderer() {
        super(Float.NaN, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return fogColor.multiply(brightness * 0.65F + 0.35F, brightness * 0.65F + 0.35F, brightness * 0.75F + 0.25F);
    }

    @Override
    public boolean isFoggyAt(int x, int y) { return false; }

    public static float dayFactor(Minecraft mc) {
        if (mc == null || mc.level == null) return 0.5f;
        float sunAngle = mc.level.getSunAngle(0f);
        return Mth.clamp((float) (0.5 + 0.5 * Math.cos(sunAngle)), 0f, 1f);
    }
}
