package com.noctra.zuckerwars.client.vfx;

import java.util.LinkedHashSet;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * 1.21.1 world-render event adapter matching 26.2's SubmitCustomGeometryEvent + SubmitNodeCollector API.
 * Tracks every RenderType submitted during the stage and flushes them in submission order via {@link #flush()}
 * so world VFX draw immediately in the active translucent/world pass (compatible with vanilla, Sodium, and Iris).
 */
public final class WorldRenderCompat {
    @FunctionalInterface
    public interface CustomGeometryRenderer {
        void render(PoseStack.Pose pose, VertexConsumer vc);
    }

    public static final class Collector {
        private final MultiBufferSource.BufferSource bufferSource;
        private final Set<RenderType> usedTypes = new LinkedHashSet<>();

        public Collector(MultiBufferSource.BufferSource bufferSource) {
            this.bufferSource = bufferSource;
        }

        public void submitCustomGeometry(PoseStack pose, RenderType type, CustomGeometryRenderer renderer) {
            if (type == null) return;
            usedTypes.add(type);
            VertexConsumer vc = bufferSource.getBuffer(type);
            renderer.render(pose.last(), vc);
        }

        public void flush() {
            for (RenderType type : usedTypes) {
                bufferSource.endBatch(type);
            }
            usedTypes.clear();
        }
    }

    private final PoseStack poseStack;
    private final Vec3 cameraPos;
    private final Collector collector;
    private final float partialTick;

    public WorldRenderCompat(RenderLevelStageEvent event) {
        this.poseStack = event.getPoseStack();
        this.cameraPos = event.getCamera().getPosition();
        this.collector = new Collector(Minecraft.getInstance().renderBuffers().bufferSource());
        this.partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
    }

    public PoseStack getPoseStack() { return poseStack; }
    public Vec3 getCameraPosition() { return cameraPos; }
    public Collector getSubmitNodeCollector() { return collector; }
    public float getPartialTick() { return partialTick; }

    /** Flushes all RenderTypes submitted through this collector during the current render stage. */
    public void flush() {
        collector.flush();
    }
}
