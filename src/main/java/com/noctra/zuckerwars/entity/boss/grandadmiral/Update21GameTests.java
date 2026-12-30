package com.noctra.zuckerwars.entity.boss.grandadmiral;

import java.util.ArrayList;
import java.util.List;

import com.mojang.authlib.GameProfile;
import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.combat.ZuckerborgDeathMessages;
import com.noctra.zuckerwars.config.ZuckerwarsConfig;
import com.noctra.zuckerwars.entity.airship.ZbGalleonMusicLogic;
import com.noctra.zuckerwars.entity.airship.ZuckerborgAirshipEntity;
import com.noctra.zuckerwars.entity.zborg.ZborgEntities;
import com.noctra.zuckerwars.item.ZuckerborgAirshipPowerCoreItem;
import com.noctra.zuckerwars.registry.ModDamageTypes;
import com.noctra.zuckerwars.registry.ModDataComponents;
import com.noctra.zuckerwars.registry.ModEntities;
import com.noctra.zuckerwars.registry.ModItems;
import com.noctra.zuckerwars.simulation.SimulationIslandSpawner;
import com.noctra.zuckerwars.simulation.ZborgFaction;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Update 21 GameTests:
 * 1. Every zuckerwars:* recipe has a loaded recipe-unlock advancement and unlocks when picking up an ingredient.
 * 2. Zuckerborg Airship Galleon music radius is 320b with full volume <= 220b and linear drop-off 220..320b.
 * 3. All 96 custom Zuckerborg player death messages resolve cleanly with victim & killer names.
 * 4. Simulation Zuckerborg Enderman spawns are rare (biome weight <= 2, maxCount <= 1, island cap <= 2).
 * 5. Zuckerborg Airship Power Core holds 2,000,000 FE (16,000 in / 8,000 out) via STORED_ENERGY + Energy capability,
 *    and is dropped at full capacity by the Zuckerborg Airship Galleon.
 * 6. Both Zuckerborg Grand Admiral and Zuckerborg Airship Galleon spawn dropped ItemEntities with gravity enabled.
 */
final class Update21GameTests {
    static void init() {
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_recipe_unlock_advancements", () -> Update21GameTests::recipeUnlockAdvancements);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_zb_galleon_music_range", () -> Update21GameTests::zbGalleonMusicRange);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_zuckerborg_death_messages", () -> Update21GameTests::zuckerborgDeathMessages);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_sim_enderman_rare_spawn", () -> Update21GameTests::simEndermanRareSpawn);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_power_core_fe_and_drop", () -> Update21GameTests::powerCoreFeAndDrop);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_boss_drops_gravity", () -> Update21GameTests::bossDropsGravity);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_fix1_zborg_and_sim_blocks", () -> Update21GameTests::fix1ZborgAndSimBlocks);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_fix3_zborg_slime_revival_and_attributes", () -> Update21GameTests::fix3ZborgSlimeRevivalAndAttributes);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_fix4_airship_wheel_right_click", () -> Update21GameTests::fix4AirshipWheelRightClick);
        AdmiralGameTests.TEST_FUNCTIONS.register("u21_fix5_zborg_and_turret_textures", () -> Update21GameTests::fix5ZborgAndTurretTextures);
    }

    /** 1. Every zuckerwars:* recipe has a loaded advancement and unlocks on ingredient pickup. */
    private static void recipeUnlockAdvancements(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        var server = sl.getServer();
        var recipes = server.getRecipeManager().getRecipes().stream()
            .filter(rh -> Zuckerwars.MODID.equals(rh.id().getNamespace()))
            .toList();
        h.assertTrue(recipes.size() >= 16, "expected at least 16 zuckerwars recipes, got " + recipes.size());

        List<String> missing = new ArrayList<>();
        for (RecipeHolder<?> rh : recipes) {
            ResourceLocation advId = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "recipes/" + rh.id().getPath());
            AdvancementHolder adv = server.getAdvancements().get(advId);
            if (adv == null) missing.add(advId.toString());
        }
        h.assertTrue(missing.isEmpty(), "missing recipe unlock advancements: " + missing);

        // Verify picking up an ingredient triggers the advancement and unlocks the recipe in a ServerPlayer's recipe book
        @SuppressWarnings("removal")
        ServerPlayer sp = (ServerPlayer) h.makeMockServerPlayerInLevel();
        ItemStack barrel = new ItemStack(ModItems.ZUCKERBORG_TURRET_BARREL.get());
        ItemStack barrelCopy = barrel.copy();
        sp.getInventory().add(barrel);
        CriteriaTriggers.INVENTORY_CHANGED.trigger(sp, sp.getInventory(), barrelCopy);

        AdvancementHolder sentryAdv = server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "recipes/portable_ai_sentry_turret"));
        h.assertTrue(sentryAdv != null && sp.getAdvancements().getOrStartProgress(sentryAdv).isDone(),
            "picking up zuckerborg_turret_barrel should grant recipes/portable_ai_sentry_turret");

        var sentryRecipeId = ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "portable_ai_sentry_turret");
        h.assertTrue(sp.getRecipeBook().contains(sentryRecipeId),
            "portable_ai_sentry_turret should be unlocked in player's recipe book");
        h.succeed();
    }

    /** 2. Galleon music 320b range with linear drop-off after 220b. */
    private static void zbGalleonMusicRange(GameTestHelper h) {
        h.assertTrue(ZuckerwarsConfig.CONFIG_VERSION >= 24, "CONFIG_VERSION should be >= 24");
        h.assertTrue(Math.abs(ZuckerwarsConfig.zbGalleonMusicRadius() - 320.0) < 1e-6, "music radius default 320");
        h.assertTrue(Math.abs(ZuckerwarsConfig.zbGalleonMusicFullRadius() - 220.0) < 1e-6, "music full-volume radius default 220");

        h.assertTrue(ZbGalleonMusicLogic.withinRadius(320.0 * 320.0, 320.0), "320b is inside range");
        h.assertTrue(!ZbGalleonMusicLogic.withinRadius(320.5 * 320.5, 320.0), "320.5b is outside range");

        h.assertTrue(Math.abs(ZbGalleonMusicLogic.distanceVolume(0.0, 220.0, 320.0) - 1.0f) < 1e-5f, "0b -> 1.0");
        h.assertTrue(Math.abs(ZbGalleonMusicLogic.distanceVolume(150.0, 220.0, 320.0) - 1.0f) < 1e-5f, "150b -> 1.0");
        h.assertTrue(Math.abs(ZbGalleonMusicLogic.distanceVolume(220.0, 220.0, 320.0) - 1.0f) < 1e-5f, "220b -> 1.0");
        h.assertTrue(Math.abs(ZbGalleonMusicLogic.distanceVolume(245.0, 220.0, 320.0) - 0.75f) < 1e-5f, "245b -> 0.75");
        h.assertTrue(Math.abs(ZbGalleonMusicLogic.distanceVolume(270.0, 220.0, 320.0) - 0.50f) < 1e-5f, "270b -> 0.50");
        h.assertTrue(Math.abs(ZbGalleonMusicLogic.distanceVolume(295.0, 220.0, 320.0) - 0.25f) < 1e-5f, "295b -> 0.25");
        h.assertTrue(Math.abs(ZbGalleonMusicLogic.distanceVolume(320.0, 220.0, 320.0) - 0.0f) < 1e-5f, "320b -> 0.0");
        h.assertTrue(Math.abs(ZbGalleonMusicLogic.distanceVolume(400.0, 220.0, 320.0) - 0.0f) < 1e-5f, "400b -> 0.0");
        h.succeed();
    }

    /** 3. All Zuckerborg-affiliated entities have valid translated custom player death messages. */
    private static void zuckerborgDeathMessages(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        var victim = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);

        // Check every single category & variant (16 * 6 = 96 messages)
        for (String cat : ZuckerborgDeathMessages.ALL_CATEGORIES) {
            for (int v = 0; v < ZuckerborgDeathMessages.VARIANTS_PER_CATEGORY; v++) {
                String key = ZuckerborgDeathMessages.translationKey(cat, v);
                String rendered = Component.translatable(key, Component.literal("TestPlayer"), Component.literal("ZuckerborgBot")).getString();
                h.assertTrue(!rendered.startsWith("death.attack."), "untranslated death message key: " + key);
                h.assertTrue(rendered.contains("TestPlayer"), "missing victim name in " + key + ": " + rendered);
                h.assertTrue(rendered.contains("ZuckerborgBot"), "missing killer name in " + key + ": " + rendered);
            }
        }

        // Check live entity mapping & ZuckerborgDeathSource formatting for representative entities
        EntityType<?>[] samples = {
            ModEntities.KEVIN_DRAGONBORG.get(),
            ZborgEntities.ENDERMAN.get(),
            ZborgEntities.CREEPER.get(),
            ZborgEntities.SKELETON.get(),
            ZborgEntities.ZOMBIE.get(),
            ZborgEntities.WARDEN.get(),
            ModEntities.ZUCKERBORG_CUBE.get()
        };
        for (EntityType<?> et : samples) {
            Entity e = et.create(sl);
            h.assertTrue(e != null, "failed to instantiate " + et);
            h.assertTrue(ZuckerborgDeathMessages.isZuckerborgKiller(e), "expected Zuckerborg killer: " + et);
            DamageSource base = sl.damageSources().generic();
            String key = ZuckerborgDeathMessages.translationKey(ZuckerborgDeathMessages.categoryFor(et), 0);
            var custom = new ZuckerborgDeathMessages.ZuckerborgDeathSource(base, key, e.getDisplayName());
            String msg = custom.getLocalizedDeathMessage(victim).getString();
            h.assertTrue(!msg.startsWith("death.attack."), "untranslated live message for " + et + ": " + msg);
            e.discard();
        }

        // Verify existing Grand Admiral / Galleon custom damage sources are preserved (not overridden)
        var admiral = ModEntities.ZUCKERBORG_GRAND_ADMIRAL.get().create(sl);
        h.assertTrue(admiral != null, "admiral created");
        DamageSource jab = ModDamageTypes.source(admiral, ModDamageTypes.ADMIRAL_JAB);
        h.assertTrue(ZuckerborgDeathMessages.hasExistingCustomDeathMessage(jab), "admiral_jab should be recognized as existing custom");
        admiral.discard();
        h.succeed();
    }

    /** 4. Simulation Zuckerborg Enderman spawns are rare (biome weight <= 2, maxCount <= 1, island cap <= 2). */
    private static void simEndermanRareSpawn(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        var biomeReg = sl.registryAccess().lookupOrThrow(Registries.BIOME);
        int checkedBiomes = 0;
        for (var entry : biomeReg.listElements().toList()) {
            ResourceLocation id = entry.key().location();
            if (!Zuckerwars.MODID.equals(id.getNamespace()) || !id.getPath().startsWith("sim_")) continue;
            checkedBiomes++;
            Biome biome = entry.value();
            var monsters = biome.getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
            for (var weighted : monsters) {
                if (weighted.type == ZborgEntities.ENDERMAN.get()) {
                    h.assertTrue(weighted.getWeight().asInt() <= 2,
                        "expected rare zuckerborg_enderman weight <= 2 in " + id + ", got " + weighted.getWeight().asInt());
                    h.assertTrue(weighted.maxCount <= 1,
                        "expected zuckerborg_enderman maxCount <= 1 in " + id + ", got " + weighted.maxCount);
                }
            }
        }
        h.assertTrue(checkedBiomes >= 12, "expected at least 12 sim_* biomes, checked " + checkedBiomes);

        // Verify SimulationIslandSpawner area cap for Zuckerborg Endermen
        BlockPos center = h.absolutePos(new BlockPos(4, 2, 4));
        List<Mob> spawned = new ArrayList<>();
        for (int i = 0; i < SimulationIslandSpawner.SIM_MAX_ENDERMEN_IN_RADIUS; i++) {
            Mob e = ZborgEntities.ENDERMAN.get().create(sl);
            h.assertTrue(e != null, "enderman created");
            e.setPos(center.getX() + 0.5 + i, center.getY(), center.getZ() + 0.5);
            sl.addFreshEntity(e);
            spawned.add(e);
        }
        h.assertTrue(!SimulationIslandSpawner.canSpawnZborgAt(sl, center, ZborgEntities.ENDERMAN.get()),
            "SimulationIslandSpawner should block additional Zuckerborg Endermen once cap is reached");
        for (Mob m : spawned) m.discard();
        h.succeed();
    }

    /** 5. Power Core DataComponentType STORED_ENERGY + NeoForge 26.2 Energy capability + Galleon full drop. */
    private static void powerCoreFeAndDrop(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        ItemStack empty = new ItemStack(ModItems.ZUCKERBORG_AIRSHIP_POWER_CORE.get());
        h.assertTrue(empty.getOrDefault(ModDataComponents.STORED_ENERGY.get(), -1) == 0, "default STORED_ENERGY should be 0");

        // Test Energy capability insert (clamped to MAX_RECEIVE = 16,000)
        IEnergyStorage emptyHandler = empty.getCapability(Capabilities.EnergyStorage.ITEM);
        h.assertTrue(emptyHandler != null, "Power Core must expose Capabilities.EnergyStorage.ITEM");
        h.assertTrue(emptyHandler.getMaxEnergyStored() == 2_000_000, "capacity must be 2,000,000 FE");
        int inserted = emptyHandler.receiveEnergy(50_000, false);
        h.assertTrue(inserted == 16_000, "insert must clamp to maxReceive 16,000 FE/t, got " + inserted);
        h.assertTrue(ZuckerborgAirshipPowerCoreItem.getStoredEnergy(empty) == 16_000, "STORED_ENERGY component must persist 16,000");

        // Test Energy capability extract on full core (clamped to MAX_EXTRACT = 8,000)
        ItemStack full = ZuckerborgAirshipPowerCoreItem.createFull();
        h.assertTrue(ZuckerborgAirshipPowerCoreItem.getStoredEnergy(full) == 2_000_000, "createFull must hold 2,000,000 FE");
        IEnergyStorage fullHandler = full.getCapability(Capabilities.EnergyStorage.ITEM);
        h.assertTrue(fullHandler != null, "full Power Core handler");
        int extracted = fullHandler.extractEnergy(50_000, false);
        h.assertTrue(extracted == 8_000, "extract must clamp to maxExtract 8,000 FE/t, got " + extracted);
        h.assertTrue(ZuckerborgAirshipPowerCoreItem.getStoredEnergy(full) == 1_992_000, "STORED_ENERGY must be 1,992,000 after extract");

        // Verify Zuckerborg Airship Galleon drops a full Power Core on crash death
        BlockPos pos = h.absolutePos(new BlockPos(8, 12, 8));
        ZuckerborgAirshipEntity ship = ModEntities.ZUCKERBORG_AIRSHIP_GALLEON.get().create(sl);
        h.assertTrue(ship != null, "galleon created");
        ship.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        sl.addFreshEntity(ship);
        ship.hurt(sl.damageSources().genericKill(), 1_000_000.0f);
        for (int i = 0; i < 200 && !ship.isRemoved(); i++) {
            ship.tick();
        }
        List<ItemEntity> drops = sl.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(24.0));
        ItemEntity coreDrop = drops.stream()
            .filter(it -> it.getItem().is(ModItems.ZUCKERBORG_AIRSHIP_POWER_CORE.get()))
            .findFirst().orElse(null);
        h.assertTrue(coreDrop != null, "Zuckerborg Airship Galleon must drop Zuckerborg Airship Power Core");
        h.assertTrue(ZuckerborgAirshipPowerCoreItem.getStoredEnergy(coreDrop.getItem()) == 2_000_000,
            "dropped Power Core must be at full 2,000,000 FE capacity, got " + ZuckerborgAirshipPowerCoreItem.getStoredEnergy(coreDrop.getItem()));
        for (ItemEntity it : drops) it.discard();
        if (!ship.isRemoved()) ship.discard();
        h.succeed();
    }

    /** 6. Drops from both Zuckerborg Grand Admiral and Zuckerborg Airship Galleon have gravity enabled and fall. */
    private static void bossDropsGravity(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        BlockPos airPos = h.absolutePos(new BlockPos(8, 20, 8));

        // 1) Grand Admiral spawnAtLocation drop
        ZuckerborgGrandAdmiral admiral = ModEntities.ZUCKERBORG_GRAND_ADMIRAL.get().create(sl);
        h.assertTrue(admiral != null, "admiral created");
        admiral.setPos(airPos.getX() + 0.5, airPos.getY(), airPos.getZ() + 0.5);
        sl.addFreshEntity(admiral);
        ItemEntity admDrop = admiral.spawnAtLocation(new ItemStack(ModItems.SCU_BEACON.get()), 0f);
        try {
            h.assertTrue(admDrop != null, "admiral drop created");
            h.assertTrue(!admDrop.isNoGravity(), "Grand Admiral dropped ItemEntity must have gravity enabled (!isNoGravity)");
            admDrop.setDeltaMovement(Vec3.ZERO);
            double admY0 = admDrop.getY();
            for (int t = 0; t < 15; t++) admDrop.tick();
            h.assertTrue(admDrop.getY() < admY0 - 0.5, "Grand Admiral drop must fall under gravity: y0=" + admY0 + " y1=" + admDrop.getY());
        } finally {
            if (admDrop != null) admDrop.discard();
            admiral.discard();
        }

        // 2) Zuckerborg Airship Galleon crash drops
        ZuckerborgAirshipEntity ship = ModEntities.ZUCKERBORG_AIRSHIP_GALLEON.get().create(sl);
        h.assertTrue(ship != null, "galleon created");
        ship.setPos(airPos.getX() + 0.5, airPos.getY(), airPos.getZ() + 0.5);
        sl.addFreshEntity(ship);
        List<ItemEntity> shipDrops = List.of();
        try {
            ship.hurt(sl.damageSources().genericKill(), 1_000_000.0f);
            for (int i = 0; i < 200 && !ship.isRemoved(); i++) {
                ship.tick();
            }
            shipDrops = sl.getEntitiesOfClass(ItemEntity.class, new AABB(airPos).inflate(28.0),
                it -> it.getItem().is(ModItems.SATELLITE_DISH.get()) || it.getItem().is(ModItems.ZUCKERBORG_AIRSHIP_POWER_CORE.get()));
            h.assertTrue(shipDrops.size() >= 2, "expected at least 2 drops from Galleon (Satellite Dish + Power Core), got " + shipDrops.size());
            for (ItemEntity it : shipDrops) {
                h.assertTrue(!it.isNoGravity(), "Galleon dropped ItemEntity must have gravity enabled: " + it.getItem());
                it.setPos(airPos.getX() + 0.5, airPos.getY() + 6.0, airPos.getZ() + 0.5);
                it.setOnGround(false);
                it.setDeltaMovement(Vec3.ZERO);
                double y0 = it.getY();
                for (int k = 0; k < 15; k++) it.tick();
                h.assertTrue(it.getY() < y0 - 0.5, "Galleon drop must fall under gravity: item=" + it.getItem() + " y0=" + y0 + " y1=" + it.getY() + " removed=" + it.isRemoved());
            }
        } finally {
            for (ItemEntity it : shipDrops) it.discard();
            if (!ship.isRemoved()) ship.discard();
        }
        h.succeed();
    }


    /** 7 (fix1 regression): All EntityType-map Zuckerborg mobs (donkey/mule/undead horses/piglins) spawn & tick cleanly, and simulated_chain + simulated_white_bed exist. */
    private static void fix1ZborgAndSimBlocks(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        BlockPos pos = h.absolutePos(new BlockPos(6, 4, 6));
        EntityType<?>[] types = new EntityType<?>[] {
            ZborgEntities.DONKEY.get(),
            ZborgEntities.MULE.get(),
            ZborgEntities.ZOMBIE_HORSE.get(),
            ZborgEntities.SKELETON_HORSE.get(),
            ZborgEntities.PIGLIN.get(),
            ZborgEntities.PIGLIN_BRUTE.get(),
            ZborgEntities.ZOMBIFIED_PIGLIN.get(),
            ZborgEntities.COW.get(),
            ZborgEntities.PIG.get(),
            ZborgEntities.CHICKEN.get(),
            ZborgEntities.CAT.get(),
            ZborgEntities.VILLAGER.get(),
            ZborgEntities.SPIDER.get(),
            ZborgEntities.CAVE_SPIDER.get()
        };
        List<Entity> spawned = new ArrayList<>();
        try {
            for (EntityType<?> t : types) {
                Entity e = t.create(sl);
                h.assertTrue(e != null, "failed to create " + t);
                e.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                sl.addFreshEntity(e);
                e.tick();
                spawned.add(e);
            }
            var simChain = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "simulated_chain"));
            h.assertTrue(simChain != net.minecraft.world.level.block.Blocks.AIR, "simulated_chain block must be registered");
            var simBed = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "simulated_white_bed"));
            h.assertTrue(simBed != net.minecraft.world.level.block.Blocks.AIR, "simulated_white_bed block must be registered");
        } finally {
            for (Entity e : spawned) e.discard();
        }
        h.succeed();
    }


    /** 8 (fix3 regression): ZborgSlime / ZborgMagmaCube / ZborgPhantom have ATTACK_DAMAGE via DefaultAttributes, finalizeSpawn cleanly, and vanilla Slime/MagmaCube killed by a Zuckerborg revive without NPE. */
    private static void fix3ZborgSlimeRevivalAndAttributes(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        BlockPos pos = h.absolutePos(new BlockPos(6, 4, 6));
        ZborgEntities.ensureLinked();
        List<Entity> spawned = new ArrayList<>();
        try {
            // 1) Direct finalizeSpawn + ATTACK_DAMAGE check on Slime, MagmaCube, Phantom
            EntityType<?>[] checkTypes = new EntityType<?>[] {
                ZborgEntities.SLIME.get(),
                ZborgEntities.MAGMA_CUBE.get(),
                ZborgEntities.PHANTOM.get()
            };
            for (EntityType<?> t : checkTypes) {
                Entity e = t.create(sl);
                h.assertTrue(e instanceof Mob, "expected Mob for " + t);
                Mob m = (Mob) e;
                h.assertTrue(m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) != null,
                    "missing ATTACK_DAMAGE attribute on " + t);
                m.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0f, 0f);
                m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
                sl.addFreshEntity(m);
                m.tick();
                spawned.add(m);
            }

            // 2) End-to-end ZborgFaction revival path: vanilla Slime & MagmaCube killed by a Zuckerborg mob
            Mob zbKiller = ZborgEntities.ZOMBIE.get().create(sl);
            h.assertTrue(zbKiller != null, "zborg killer created");
            zbKiller.moveTo(pos.getX() + 2.5, pos.getY(), pos.getZ() + 0.5, 0f, 0f);
            sl.addFreshEntity(zbKiller);
            spawned.add(zbKiller);

            net.minecraft.world.entity.monster.Slime vSlime = EntityType.SLIME.create(sl);
            net.minecraft.world.entity.monster.MagmaCube vMagma = EntityType.MAGMA_CUBE.create(sl);
            h.assertTrue(vSlime != null && vMagma != null, "vanilla slime & magma cube created");
            vSlime.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 2.5, 0f, 0f);
            vMagma.moveTo(pos.getX() + 2.5, pos.getY(), pos.getZ() + 2.5, 0f, 0f);
            sl.addFreshEntity(vSlime);
            sl.addFreshEntity(vMagma);
            // Kill both with Zuckerborg attacker to trigger ZborgFaction.onDeath -> 40-tick revival -> onServerTick finalizeSpawn
            vSlime.hurt(sl.damageSources().mobAttack(zbKiller), 1000.0f);
            vMagma.hurt(sl.damageSources().mobAttack(zbKiller), 1000.0f);
            spawned.add(vSlime);
            spawned.add(vMagma);
        } catch (Throwable t) {
            for (Entity e : spawned) if (!e.isRemoved()) e.discard();
            throw t;
        }
        // Wait 45 ticks so ZborgFaction.onServerTick actually runs finalizeSpawn on both revived slimes
        h.runAfterDelay(45, () -> {
            List<Entity> revived = sl.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(10.0),
                en -> en.getType() == ZborgEntities.SLIME.get() || en.getType() == ZborgEntities.MAGMA_CUBE.get());
            for (Entity e : spawned) if (!e.isRemoved()) e.discard();
            for (Entity e : revived) if (!e.isRemoved()) e.discard();
            h.assertTrue(revived.size() >= 2, "expected revived ZborgSlime & ZborgMagmaCube, found " + revived.size());
            h.succeed();
        });
    }


    /** 9 (fix4 regression): Right-clicking the SCU Airship Galleon steering wheel (at yaw=0 and yaw=90) hits HELM via ProjectileUtil raycast (not occluded by hull_stern) and opens AirshipNavMenu. */
    private static void fix4AirshipWheelRightClick(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        BlockPos base = h.absolutePos(new BlockPos(10, 12, 10));
        for (float yaw : new float[] { 0.0f, 90.0f }) {
            com.noctra.zuckerwars.entity.airship.AirshipEntity ship = ModEntities.SCU_AIRSHIP_GALLEON.get().create(sl);
            h.assertTrue(ship != null, "airship created for yaw=" + yaw);
            ship.moveTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, yaw, 0f);
            sl.addFreshEntity(ship);
            @SuppressWarnings("removal")
            ServerPlayer sp = (ServerPlayer) h.makeMockServerPlayerInLevel();
            try {
                // Verify contiguous part IDs match parent + i + 1
                var parts = ship.getParts();
                for (int i = 0; i < parts.length; i++) {
                    h.assertTrue(parts[i].getId() == ship.getId() + i + 1,
                        "part[" + i + "] id mismatch: got " + parts[i].getId() + " want " + (ship.getId() + i + 1));
                }
                ship.tick();

                // Stand on the upper stern deck directly behind the wheel and look straight at the wheel center
                Vec3 standPos = ship.localToWorld(new Vec3(0.0, 8.0, 13.0));
                Vec3 wheelCenter = ship.localToWorld(new Vec3(0.0, 9.3, 11.5));
                sp.setPos(standPos.x, standPos.y, standPos.z);
                Vec3 eye = sp.getEyePosition();
                Vec3 dir = wheelCenter.subtract(eye).normalize();
                float lookYaw = (float) (Math.toDegrees(Math.atan2(-dir.x, dir.z)));
                float lookPitch = (float) (Math.toDegrees(-Math.asin(dir.y)));
                sp.setYRot(lookYaw);
                sp.setXRot(lookPitch);

                Vec3 end = eye.add(dir.scale(4.5));
                var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
                    sl, sp, eye, end, new AABB(eye, end).inflate(1.0),
                    en -> !en.isSpectator() && en.isPickable());
                h.assertTrue(hit != null && hit.getEntity() instanceof com.noctra.zuckerwars.entity.airship.AirshipPartEntity ap
                    && ap.role == com.noctra.zuckerwars.entity.airship.AirshipPartEntity.Role.HELM,
                    "yaw=" + yaw + " raycast must hit HELM, got: " + (hit == null ? "null" : hit.getEntity()));

                h.assertTrue(ship.isPlayerLookingAtHelm(sp), "yaw=" + yaw + " isPlayerLookingAtHelm must be true");
                // Verify interact on HELM consumes action (use mock Player to avoid NeoForge mock-connection payload negotiation error on advanced_open_screen)
                var mockP = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
                mockP.setPos(standPos.x, standPos.y, standPos.z);
                mockP.setYRot(lookYaw);
                mockP.setXRot(lookPitch);
                var res = hit.getEntity().interact(mockP, net.minecraft.world.InteractionHand.MAIN_HAND);
                h.assertTrue(res.consumesAction(), "yaw=" + yaw + " interact on HELM must consume action, got " + res);
                // Verify AirshipNavMenu opens and handles button clicks for ServerPlayer
                var navMenu = new com.noctra.zuckerwars.entity.airship.AirshipNavMenu(1, sp.getInventory(), ship);
                h.assertTrue(navMenu.stillValid(sp), "yaw=" + yaw + " AirshipNavMenu.stillValid must be true");
                boolean btnOk = navMenu.clickMenuButton(sp, 1);
                h.assertTrue(btnOk, "yaw=" + yaw + " AirshipNavMenu button click failed");
            } finally {
                if (!ship.isRemoved()) ship.discard();
            }
        }
        h.succeed();
    }


    /** 10 (fix5 regression): Remodeled 1.21.1 Zuckerborg mobs (pig, cow, mooshroom, rabbit, magma_cube, ghast, horse/donkey/mule/camel) and all 5 turret entities spawn cleanly & have matching 1.21.1 PNG resources on classpath. */
    private static void fix5ZborgAndTurretTextures(GameTestHelper h) {
        ServerLevel sl = h.getLevel();
        BlockPos pos = h.absolutePos(new BlockPos(6, 4, 6));
        String[] requiredPngs = new String[] {
            "assets/zuckerwars/textures/entity/zborg/pig/pig.png",
            "assets/zuckerwars/textures/entity/zborg/pig/pig_glow.png",
            "assets/zuckerwars/textures/entity/zborg/cow/cow.png",
            "assets/zuckerwars/textures/entity/zborg/cow/red_mooshroom.png",
            "assets/zuckerwars/textures/entity/zborg/ghast/ghast.png",
            "assets/zuckerwars/textures/entity/zborg/rabbit/brown.png",
            "assets/zuckerwars/textures/entity/zborg/slime/magmacube.png",
            "assets/zuckerwars/textures/entity/zborg/horse/horse_brown.png",
            "assets/zuckerwars/textures/entity/zborg/horse/donkey.png",
            "assets/zuckerwars/textures/entity/zborg/camel/camel.png",
            "assets/zuckerwars/textures/entity/zuckerborg_turret.png",
            "assets/zuckerwars/textures/entity/portable_sentry_turret.png",
            "assets/zuckerwars/textures/entity/high_voltage_turret.png",
            "assets/zuckerwars/textures/entity/ai_sentry_cannon.png"
        };
        ClassLoader cl = Update21GameTests.class.getClassLoader();
        for (String p : requiredPngs) {
            h.assertTrue(cl.getResource(p) != null, "missing texture resource: " + p);
        }
        EntityType<?>[] types = new EntityType<?>[] {
            ZborgEntities.PIG.get(), ZborgEntities.COW.get(), ZborgEntities.MOOSHROOM.get(),
            ZborgEntities.RABBIT.get(), ZborgEntities.MAGMA_CUBE.get(), ZborgEntities.GHAST.get(),
            ZborgEntities.HORSE.get(), ZborgEntities.DONKEY.get(), ZborgEntities.MULE.get(), ZborgEntities.CAMEL.get(),
            ModEntities.ZUCKERBORG_TURRET.get(), ModEntities.PORTABLE_SENTRY_TURRET.get(),
            ModEntities.ZUCKERBORG_HIGH_VOLTAGE_TURRET.get(), ModEntities.HIGH_VOLTAGE_SENTRY_TURRET.get(),
            ModEntities.AI_SENTRY_CANNON.get()
        };
        List<Entity> spawned = new ArrayList<>();
        try {
            for (EntityType<?> t : types) {
                Entity e = t.create(sl);
                h.assertTrue(e != null, "failed to create " + t);
                e.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0f, 0f);
                sl.addFreshEntity(e);
                e.tick();
                spawned.add(e);
            }
        } finally {
            for (Entity e : spawned) if (!e.isRemoved()) e.discard();
        }
        h.succeed();
    }

    private Update21GameTests() {}
}
