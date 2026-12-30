package com.noctra.zuckerwars.entity.boss.kevindragonborg;

import net.minecraft.util.Mth;

/** 1.21.1 backport of 1.21.2+ DragonFlightHistory ring buffer for KevinDragonborg smooth tail/wing motion. */
public final class DragonFlightHistory {
    public static final int LENGTH = 64;
    private static final int MASK = 63;
    private final Sample[] samples = new Sample[LENGTH];
    private int head = -1;

    public DragonFlightHistory() {
        for (int i = 0; i < LENGTH; i++) samples[i] = new Sample(0.0, 0.0f);
    }

    public void copyFrom(DragonFlightHistory other) {
        System.arraycopy(other.samples, 0, this.samples, 0, LENGTH);
        this.head = other.head;
    }

    public void record(double y, float yRot) {
        Sample s = new Sample(y, yRot);
        if (head < 0) {
            for (int i = 0; i < LENGTH; i++) samples[i] = s;
        }
        if (++head == LENGTH) head = 0;
        samples[head] = s;
    }

    public Sample get(int ticksAgo) {
        return samples[(head - ticksAgo) & MASK];
    }

    public Sample get(int ticksAgo, float partialTick) {
        Sample a = get(ticksAgo);
        Sample b = get(ticksAgo + 1);
        return new Sample(Mth.lerp(partialTick, b.y, a.y), Mth.rotLerp(partialTick, b.yRot, a.yRot));
    }

    public record Sample(double y, float yRot) {}
}
