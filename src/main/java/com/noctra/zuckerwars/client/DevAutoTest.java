package com.noctra.zuckerwars.client;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.vfx.IrisCompat;
import com.noctra.zuckerwars.client.vfx.VfxRenderTypes;
import com.noctra.zuckerwars.entity.zborg.ZborgEntities;
import com.noctra.zuckerwars.registry.ModEntities;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class DevAutoTest {
    private static final String TAG = System.getProperty("zuckerwars.devAutoTest.tag", "fix5");
    private static boolean startedWorld = false;
    private static int phase = 0;
    private static int waitTicks = 0;
    private static final List<Entity> spawned = new ArrayList<>();

    public static void install() {
        Zuckerwars.LOGGER.info("[DEVAUTOTEST] Installed (tag={})", TAG);
        NeoForge.EVENT_BUS.addListener(DevAutoTest::onTick);
    }

    private static void clearSpawned() {
        for (Entity e : spawned) if (!e.isRemoved()) e.discard();
        spawned.clear();
    }

    private static Entity spawnAt(ServerLevel sl, EntityType<?> type, double x, double y, double z, float yaw, boolean noGravity) {
        Entity e = type.create(sl);
        if (e != null) {
            e.setPos(x, y, z);
            e.setYRot(yaw);
            e.yRotO = yaw;
            e.setNoGravity(noGravity);
            if (e instanceof LivingEntity le) {
                le.setYBodyRot(yaw);
                le.yBodyRotO = yaw;
                le.setYHeadRot(yaw);
                le.yHeadRotO = yaw;
                if (e instanceof Mob mob) mob.setNoAi(true);
            }
            sl.addFreshEntity(e);
            spawned.add(e);
        }
        return e;
    }

    private static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            if (!startedWorld && (mc.screen instanceof TitleScreen || mc.screen instanceof AccessibilityOnboardingScreen)) {
                startedWorld = true;
                String worldName = "zw_fix5_" + TAG + "_" + (System.currentTimeMillis() % 100000);
                LevelSettings ls = new LevelSettings(worldName, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel(
                    worldName, ls, WorldOptions.defaultWithRandomSeed(),
                    reg -> reg.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), mc.screen
                );
            }
            return;
        }
        if (mc.player == null || mc.getSingleplayerServer() == null) return;
        if (waitTicks > 0) { waitTicks--; return; }

        MinecraftServer srv = mc.getSingleplayerServer();
        switch (phase) {
            case 0 -> { phase = 1; waitTicks = 25; }
            case 1 -> {
                // TURRETS: Spawn all 5 turrets elevated 3 blocks in air so we can inspect front, back, above, AND below!
                srv.execute(() -> {
                    clearSpawned();
                    ServerLevel sl = srv.overworld();
                    ServerPlayer sp = srv.getPlayerList().getPlayers().get(0);
                    int gy = sl.getHeight(Heightmap.Types.WORLD_SURFACE, 0, 0);
                    double ty = gy + 3.5;
                    spawnAt(sl, ModEntities.ZUCKERBORG_TURRET.get(), -6.0, ty, 0.0, 0f, true);
                    spawnAt(sl, ModEntities.PORTABLE_SENTRY_TURRET.get(), -3.0, ty, 0.0, 0f, true);
                    spawnAt(sl, ModEntities.ZUCKERBORG_HIGH_VOLTAGE_TURRET.get(), 0.0, ty, 0.0, 0f, true);
                    spawnAt(sl, ModEntities.HIGH_VOLTAGE_SENTRY_TURRET.get(), 3.0, ty, 0.0, 0f, true);
                    spawnAt(sl, ModEntities.AI_SENTRY_CANNON.get(), 6.5, ty, 0.0, 0f, true);
                    sp.getAbilities().flying = true; sp.onUpdateAbilities();
                    // Angle 1: Front-3/4
                    sp.teleportTo(sl, 0.0, ty + 2.0, 10.5, 180f, 12f);
                });
                phase = 2; waitTicks = 25;
            }
            case 2 -> {
                grabShot(mc, "fix5-" + TAG + "-01-turrets-front.png");
                // Angle 2: Back-3/4 & Above
                srv.execute(() -> {
                    ServerLevel sl = srv.overworld();
                    ServerPlayer sp = srv.getPlayerList().getPlayers().get(0);
                    int gy = sl.getHeight(Heightmap.Types.WORLD_SURFACE, 0, 0);
                    sp.teleportTo(sl, -2.0, gy + 10.5, -8.5, -12f, 40f);
                });
                phase = 3; waitTicks = 20;
            }
            case 3 -> {
                grabShot(mc, "fix5-" + TAG + "-02-turrets-back-above.png");
                // Angle 3: Directly Below looking up at turret undersides
                srv.execute(() -> {
                    ServerLevel sl = srv.overworld();
                    ServerPlayer sp = srv.getPlayerList().getPlayers().get(0);
                    int gy = sl.getHeight(Heightmap.Types.WORLD_SURFACE, 0, 0);
                    sp.teleportTo(sl, 0.0, gy + 0.2, 6.0, 180f, -34f);
                });
                phase = 4; waitTicks = 20;
            }
            case 4 -> {
                grabShot(mc, "fix5-" + TAG + "-03-turrets-below.png");
                // ZUCKERBORG MOBS: All remodeled / fixed 1.21.1 mobs elevated 3 blocks so we can inspect front, back, above, AND below!
                srv.execute(() -> {
                    clearSpawned();
                    ServerLevel sl = srv.overworld();
                    ServerPlayer sp = srv.getPlayerList().getPlayers().get(0);
                    int gy = sl.getHeight(Heightmap.Types.WORLD_SURFACE, 40, 0);
                    double my = gy + 3.5;
                    spawnAt(sl, ZborgEntities.PIG.get(), 32.0, my, 0.0, 0f, true);
                    spawnAt(sl, ZborgEntities.COW.get(), 34.5, my, 0.0, 0f, true);
                    spawnAt(sl, ZborgEntities.MOOSHROOM.get(), 37.0, my, 0.0, 0f, true);
                    spawnAt(sl, ZborgEntities.RABBIT.get(), 39.2, my, 0.0, 0f, true);
                    spawnAt(sl, ZborgEntities.MAGMA_CUBE.get(), 41.0, my, 0.0, 0f, true);
                    spawnAt(sl, ZborgEntities.HORSE.get(), 43.5, my, 0.0, 0f, true);
                    spawnAt(sl, ZborgEntities.DONKEY.get(), 46.0, my, 0.0, 0f, true);
                    spawnAt(sl, ZborgEntities.CAMEL.get(), 49.0, my, 0.0, 0f, true);
                    spawnAt(sl, ZborgEntities.GHAST.get(), 40.5, my + 4.5, -5.0, 0f, true);
                    sp.getAbilities().flying = true; sp.onUpdateAbilities();
                    // Angle 1: Front-3/4
                    sp.teleportTo(sl, 40.5, my + 2.5, 13.5, 180f, 10f);
                });
                phase = 5; waitTicks = 25;
            }
            case 5 -> {
                grabShot(mc, "fix5-" + TAG + "-04-zborg-front.png");
                // Angle 2: Back-3/4 & Above
                srv.execute(() -> {
                    ServerLevel sl = srv.overworld();
                    ServerPlayer sp = srv.getPlayerList().getPlayers().get(0);
                    int gy = sl.getHeight(Heightmap.Types.WORLD_SURFACE, 40, 0);
                    sp.teleportTo(sl, 40.5, gy + 12.0, -13.0, 0f, 34f);
                });
                phase = 6; waitTicks = 20;
            }
            case 6 -> {
                grabShot(mc, "fix5-" + TAG + "-05-zborg-back-above.png");
                // Angle 3: Below looking up at undersides of Pig, Cow, Mooshroom, Horse, Donkey, Camel, Ghast
                srv.execute(() -> {
                    ServerLevel sl = srv.overworld();
                    ServerPlayer sp = srv.getPlayerList().getPlayers().get(0);
                    int gy = sl.getHeight(Heightmap.Types.WORLD_SURFACE, 40, 0);
                    sp.teleportTo(sl, 40.5, gy + 0.2, 8.5, 180f, -28f);
                });
                phase = 7; waitTicks = 20;
            }
            case 7 -> {
                grabShot(mc, "fix5-" + TAG + "-06-zborg-below.png");
                Zuckerwars.LOGGER.info("[DEVAUTOTEST] PASS tag={} plainSubmits={} packSubmits={} irisPresent={} shaderPackActive={}",
                    TAG, VfxRenderTypes.plainSubmits, VfxRenderTypes.packSubmits, IrisCompat.irisPresent(), IrisCompat.shaderPackActive());
                phase = 8; waitTicks = 5;
            }
            case 8 -> { mc.stop(); phase = 9; }
        }
    }

    private static void grabShot(Minecraft mc, String fileName) {
        File dir = new File(mc.gameDirectory, "screenshots");
        dir.mkdirs();
        Screenshot.grab(mc.gameDirectory, fileName, mc.getMainRenderTarget(), msg ->
            Zuckerwars.LOGGER.info("[DEVAUTOTEST] Saved screenshot {}: {}", fileName, msg.getString())
        );
    }

    private DevAutoTest() {}
}
