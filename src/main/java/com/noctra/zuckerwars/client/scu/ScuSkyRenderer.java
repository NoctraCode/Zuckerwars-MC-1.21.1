package com.noctra.zuckerwars.client.scu;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/** update5: SCU dimension sky (no dark void disc below horizon). */
public final class ScuSkyRenderer extends DimensionSpecialEffects {
    public ScuSkyRenderer() {
        super(192.0F, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return fogColor.multiply(brightness * 0.94F + 0.06F, brightness * 0.94F + 0.06F, brightness * 0.91F + 0.09F);
    }

    @Override
    public boolean isFoggyAt(int x, int y) { return false; }
}
