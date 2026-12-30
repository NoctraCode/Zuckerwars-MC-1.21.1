package com.noctra.zuckerwars.entity.airship;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.entity.player.Player;

/** Non-client weapon-bar parsing and visibility rules (safe on dedicated server & GameTests). */
public final class ZbGalleonWeaponBarLogic {
    public record Entry(String label, float hp, float maxHp, boolean alive) {
        public float frac() { return maxHp > 0f ? Math.max(0f, Math.min(1f, hp / maxHp)) : 0f; }
    }

    public static List<Entry> parse(String raw) {
        List<Entry> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String part : raw.split(";")) {
            String[] f = part.split(":");
            if (f.length < 4) continue;
            try {
                float hp = Float.parseFloat(f[1]);
                float maxHp = Float.parseFloat(f[2]);
                boolean alive = "1".equals(f[3]);
                out.add(new Entry(f[0], hp, maxHp, alive));
            } catch (NumberFormatException ignored) {}
        }
        return out;
    }

    public static boolean shouldRenderFor(Player player, ZuckerborgAirshipEntity ship) {
        if (player == null || ship == null || ship.isRemoved() || !ship.isAlive() || ship.isCrashing()) return false;
        if (!ship.isAttackerSynced(player.getUUID())) return false;
        double r = ship.getWeaponBarRadius();
        return player.distanceToSqr(ship) <= r * r;
    }

    private ZbGalleonWeaponBarLogic() {}
}
