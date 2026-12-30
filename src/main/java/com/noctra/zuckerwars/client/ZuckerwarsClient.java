package com.noctra.zuckerwars.client;

import com.noctra.zuckerwars.Zuckerwars;
import com.noctra.zuckerwars.client.admiral.AdmiralBoltRenderer;
import com.noctra.zuckerwars.client.admiral.AdmiralClientFx;
import com.noctra.zuckerwars.client.admiral.BossMusicClient;
import com.noctra.zuckerwars.client.admiral.GrandAdmiralRenderer;
import com.noctra.zuckerwars.client.admiral.LocatorCache;
import com.noctra.zuckerwars.client.distant.DistantClient;
import com.noctra.zuckerwars.client.portal.BossPortalRenderer;
import com.noctra.zuckerwars.client.vfx.VfxManager;
import com.noctra.zuckerwars.client.vfx.VfxRenderTypes;
import com.noctra.zuckerwars.client.vfx.WorldRenderCompat;
import com.noctra.zuckerwars.network.*;
import com.noctra.zuckerwars.registry.ModBlocks;
import com.noctra.zuckerwars.registry.ModEntities;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client entry point: renderers, payload handlers, GPU VFX, distant proxies, keyframe hooks. Never loaded on a dedicated server. */
@Mod(value = Zuckerwars.MODID, dist = Dist.CLIENT)
public class ZuckerwarsClient {
    public ZuckerwarsClient(IEventBus modBus, ModContainer container) {
        ModNetwork.CLIENT_DISPATCH = ZuckerwarsClient::dispatchClientPayload;
        modBus.addListener(ZuckerwarsClient::onRenderers);

        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor e) -> com.noctra.zuckerwars.client.scu.ZcuFxClient.onFogColor(e));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> com.noctra.zuckerwars.client.scu.ZcuFxClient.tick());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles e) -> {
            try {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                var pl = mc.player;
                if (pl == null || !pl.isFallFlying() || !com.noctra.zuckerwars.client.propulsion.PropulsionClient.boosting(pl)) return;
                double amt = com.noctra.zuckerwars.config.ZuckerwarsClientConfig.propulsionScreenShake();
                if (amt <= 0) return;
                float pt = (float) e.getPartialTick();
                float k = com.noctra.zuckerwars.client.propulsion.PropulsionClient.intensity(pl, pt);
                float t = (pl.tickCount + pt);
                float a = (float) (amt * 1.6 * k * k);
                e.setYaw(e.getYaw() + a * (float) Math.sin(t * 2.9));
                e.setPitch(e.getPitch() + a * 0.7f * (float) Math.sin(t * 3.7 + 1.3));
                e.setRoll(e.getRoll() + a * 0.8f * (float) Math.sin(t * 2.3 + 0.4));
            } catch (Throwable ignored) {}
        });

        modBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent e) -> {
            e.register(com.noctra.zuckerwars.registry.ModMenus.SCU_BEACON.get(), com.noctra.zuckerwars.client.scu.ScuBeaconScreen::new);
            e.register(com.noctra.zuckerwars.registry.ModMenus.SENTRY_TURRET.get(), com.noctra.zuckerwars.client.turret.SentryTurretScreen::new);
            e.register(com.noctra.zuckerwars.registry.ModMenus.AIRSHIP.get(), com.noctra.zuckerwars.client.airship.AirshipScreen::new);
            e.register(com.noctra.zuckerwars.registry.ModMenus.AIRSHIP_NAV.get(), com.noctra.zuckerwars.client.airship.AirshipNavScreen::new);
        });

        modBus.addListener((EntityRenderersEvent.AddLayers e) -> {
            com.noctra.zuckerwars.client.zborg.ZborgClient.addLayers(e);
            for (PlayerSkin.Model skin : e.getSkins()) {
                PlayerRenderer r = e.getSkin(skin);
                if (r != null) {
                    r.addLayer(new com.noctra.zuckerwars.client.propulsion.PropulsionRocketLayer(r));
                    r.addLayer(new com.noctra.zuckerwars.client.chromatic.ChromaticArmorLayer(r));
                    r.addLayer(new com.noctra.zuckerwars.client.monster.MonsterOutlineLayer(r, skin == PlayerSkin.Model.SLIM));
                }
            }
        });

        modBus.addListener((net.neoforged.neoforge.client.event.RegisterGuiLayersEvent e) -> {
            e.registerAbove(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "propulsion_meter"), com.noctra.zuckerwars.client.propulsion.PropulsionClient::renderHud);
            e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "scu_glitch"), com.noctra.zuckerwars.client.scu.ScuGlitchOverlay::render);
            e.registerBelowAll(ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "m0n5t3r"), com.noctra.zuckerwars.client.monster.MonsterScreenFx::render);
            e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(Zuckerwars.MODID, "dish_flash"), com.noctra.zuckerwars.client.dish.DishClient::renderFlash);
        });

        modBus.addListener((net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent e) -> {
            e.register(com.noctra.zuckerwars.client.scu.GlitchNameTooltip.Name.class, com.noctra.zuckerwars.client.scu.GlitchNameTooltip::create);
            e.register(com.noctra.zuckerwars.client.scu.GlitchNameTooltip.MonsterName.class, com.noctra.zuckerwars.client.scu.GlitchNameTooltip::createMonster);
        });

        NeoForge.EVENT_BUS.addListener(com.noctra.zuckerwars.client.monster.MonsterClient::onFov);
        com.noctra.zuckerwars.vfx.VfxSide.vanilla = () -> VfxRenderTypes.mode() != com.noctra.zuckerwars.vfx.VfxMode.GPU;

        modBus.addListener((RegisterDimensionSpecialEffectsEvent e) -> {
            e.register(com.noctra.zuckerwars.world.scu.ScuDimension.SKYBOX, new com.noctra.zuckerwars.client.scu.ScuSkyRenderer());
            e.register(com.noctra.zuckerwars.simulation.SimulationDimension.SKYBOX, new com.noctra.zuckerwars.client.scu.SimulationSkyRenderer());
        });

        NeoForge.EVENT_BUS.addListener(com.noctra.zuckerwars.client.scu.GlitchNameTooltip::onGather);
        NeoForge.EVENT_BUS.addListener(com.noctra.zuckerwars.client.airship.ZbGalleonWeaponBarsHud::onBossBar);
        AdmiralClientFx.install();
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() -> { VfxRenderTypes.registerWithIris(); VfxRenderTypes.logStartup(); }));
        if (Boolean.getBoolean("zuckerwars.devAutoTest")) DevAutoTest.install();
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, com.noctra.zuckerwars.config.ZuckerwarsClientConfig.SPEC);
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Loading e) -> com.noctra.zuckerwars.config.ZuckerwarsClientConfig.onConfig(e));
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Reloading e) -> com.noctra.zuckerwars.config.ZuckerwarsClientConfig.onConfig(e));
        container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class, (mod, parent) -> new ZuckerwarsConfigScreen(mod, parent));
        com.noctra.zuckerwars.entity.boss.grandadmiral.AdmiralAnim.resolver = ZuckerwarsClient::resolveAnim;

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            BossMusicClient.tick();
            com.noctra.zuckerwars.client.airship.ZbGalleonMusicClient.tick();
            com.noctra.zuckerwars.client.airship.AirshipJukeboxClient.tick();
            com.noctra.zuckerwars.client.chromatic.ChromaticClient.tick();
            com.noctra.zuckerwars.client.propulsion.PropulsionClient.tick();
            VfxManager.tick();
            DistantClient.tick();
            com.noctra.zuckerwars.client.scu.ScuBeamClient.tick();
            com.noctra.zuckerwars.client.scu.ScuPortalClient.tick();
            com.noctra.zuckerwars.client.scu.ScuGlitchOverlay.tick();
            com.noctra.zuckerwars.client.monster.MonsterClient.tick();
            com.noctra.zuckerwars.client.dish.DishClient.tick();
            com.noctra.zuckerwars.client.airship.AirshipInputClient.tick();
            syncSimulationClouds();
        });

        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent ev) -> {
            if (ev.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
            WorldRenderCompat e = new WorldRenderCompat(ev);
            com.noctra.zuckerwars.client.scu.ZcuFxClient.onSubmit(e);
            VfxManager.onSubmit(e);
            DistantClient.onSubmit(e);
            com.noctra.zuckerwars.client.scu.ScuBeamClient.onSubmit(e);
            com.noctra.zuckerwars.client.scu.ScuPortalClient.onSubmit(e);
            com.noctra.zuckerwars.client.monster.MonsterClient.onSubmit(e);
            com.noctra.zuckerwars.client.dish.DishClient.onSubmit(e);
            com.noctra.zuckerwars.client.scu.SimulationSkyVfx.onSubmit(e);
            com.noctra.zuckerwars.client.turret.TurretVfxClient.onSubmit(e);
            com.noctra.zuckerwars.client.chromatic.ChromaticWorldVfx.onSubmit(e);
            com.noctra.zuckerwars.client.turret.HighVoltageVfxClient.onSubmit(e);
            com.noctra.zuckerwars.client.airship.AirshipVfxClient.onSubmit(e);
            com.noctra.zuckerwars.client.turret.PlasmaCannonVfxClient.onSubmit(e);
            e.flush();
        });

        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderHandEvent e) -> {
            if (e.getItemStack().is(com.noctra.zuckerwars.registry.ModItems.ROTARY_ARROW_MINIGUN.get())) e.setCanceled(true);
        });

        NeoForge.EVENT_BUS.addListener((SelectMusicEvent e) -> {
            if (BossMusicClient.audible() || com.noctra.zuckerwars.client.airship.ZbGalleonMusicClient.audible() || com.noctra.zuckerwars.client.airship.AirshipJukeboxClient.suppressesVanillaMusic()) {
                e.setMusic(null);
            }
        });
        NeoForge.EVENT_BUS.addListener((LevelEvent.Unload e) -> { if (e.getLevel().isClientSide()) clearSession(); });
        com.noctra.zuckerwars.client.turret.HighVoltageVfxClient.register();
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { com.noctra.zuckerwars.client.airship.ZbGalleonMusicClient.stopAll(); clearSession(); com.noctra.zuckerwars.client.turret.HighVoltageVfxClient.clear(); VfxRenderTypes.reset(); });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.Clone e) -> { VfxManager.clear(); DistantClient.clear(); com.noctra.zuckerwars.client.scu.ScuBeamClient.clear(); com.noctra.zuckerwars.client.scu.ScuPortalClient.clear(); });
    }

    static String resolveAnim(String file, String shortName) {
        try {
            var cache = software.bernie.geckolib.cache.GeckoLibCache.getBakedAnimations();
            for (var e : cache.entrySet()) {
                if (!e.getKey().getPath().contains(file)) continue;
                var names = e.getValue().animations().keySet();
                for (String n : names) if (n.equals("animation." + file + "." + shortName)) return n;
                for (String n : names) if (n.endsWith("." + shortName)) return n;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static net.minecraft.client.CloudStatus savedCloudStatus;

    private static void syncSimulationClouds() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        boolean inSim = mc.level != null && com.noctra.zuckerwars.simulation.SimulationDimension.is(mc.level);
        if (inSim) {
            if (savedCloudStatus == null) {
                savedCloudStatus = mc.options.cloudStatus().get();
                if (savedCloudStatus != net.minecraft.client.CloudStatus.OFF) {
                    mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
                }
            }
        } else if (savedCloudStatus != null) {
            mc.options.cloudStatus().set(savedCloudStatus);
            savedCloudStatus = null;
        }
    }

    private static void clearSession() {
        BossMusicClient.stopAll();
        com.noctra.zuckerwars.client.airship.AirshipJukeboxClient.stopAll();
        VfxManager.clear();
        DistantClient.clear();
        LocatorCache.clear();
        com.noctra.zuckerwars.client.propulsion.PropulsionClient.clear();
        com.noctra.zuckerwars.client.scu.ScuBeamClient.clear();
        com.noctra.zuckerwars.client.scu.ScuPortalClient.clear();
        com.noctra.zuckerwars.client.scu.ScuGlitchOverlay.clear();
        com.noctra.zuckerwars.client.monster.MonsterClient.clear();
        com.noctra.zuckerwars.client.dish.DishClient.clear();
        com.noctra.zuckerwars.entity.boss.grandadmiral.AdmiralAnim.clearResolved();
    }

    static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.ZUCKERBORG_GRAND_ADMIRAL.get(), GrandAdmiralRenderer::new);
        e.registerEntityRenderer(ModEntities.ADMIRAL_BOLT.get(), AdmiralBoltRenderer::new);
        e.registerEntityRenderer(ModEntities.ZUCKERBORG_CUBE.get(), com.noctra.zuckerwars.client.admiral.ZuckerborgCubeRenderer::new);
        e.registerEntityRenderer(ModEntities.SATELLITE_CRASH.get(), com.noctra.zuckerwars.client.dish.SatelliteCrashRenderer::new);
        e.registerEntityRenderer(ModEntities.THROWN_M0N5T3R.get(), com.noctra.zuckerwars.client.monster.ThrownCanRenderer::new);
        e.registerEntityRenderer(ModEntities.SIMULATION_Z_CUBE.get(), com.noctra.zuckerwars.client.zborg.SimulationZCubeRenderer::new);
        e.registerEntityRenderer(ModEntities.ZUCKERBORG_TURRET.get(), ctx -> new com.noctra.zuckerwars.client.turret.TurretRenderer<>(ctx, false));
        e.registerEntityRenderer(ModEntities.PORTABLE_SENTRY_TURRET.get(), ctx -> new com.noctra.zuckerwars.client.turret.TurretRenderer<>(ctx, true));
        e.registerEntityRenderer(ModEntities.ZUCKERBORG_HIGH_VOLTAGE_TURRET.get(), com.noctra.zuckerwars.client.turret.HighVoltageTurretRenderer::new);
        e.registerEntityRenderer(ModEntities.HIGH_VOLTAGE_SENTRY_TURRET.get(), com.noctra.zuckerwars.client.turret.HighVoltageTurretRenderer::new);
        e.registerEntityRenderer(ModEntities.TURRET_ARROW.get(), com.noctra.zuckerwars.client.turret.TurretLightningArrowRenderer::new);
        e.registerEntityRenderer(ModEntities.AI_SENTRY_CANNON.get(), com.noctra.zuckerwars.client.turret.AiSentryCannonRenderer::new);
        e.registerEntityRenderer(ModEntities.PLASMA_CANNON_ORB.get(), com.noctra.zuckerwars.client.turret.PlasmaCannonOrbRenderer::new);
        e.registerEntityRenderer(ModEntities.KEVIN_DRAGONBORG.get(), com.noctra.zuckerwars.client.kevin.KevinDragonborgRenderer::new);
        e.registerEntityRenderer(ModEntities.KEVIN_LIGHTNING_CHARGE.get(), com.noctra.zuckerwars.client.kevin.KevinLightningChargeRenderer::new);
        e.registerEntityRenderer(ModEntities.SCU_AIRSHIP_GALLEON.get(), com.noctra.zuckerwars.client.airship.AirshipRenderer::new);
        e.registerEntityRenderer(ModEntities.ZUCKERBORG_AIRSHIP_GALLEON.get(), com.noctra.zuckerwars.client.airship.ZuckerborgAirshipRenderer::new);
        com.noctra.zuckerwars.client.zborg.ZborgClient.registerRenderers(e);
        e.registerBlockEntityRenderer(ModBlocks.BOSS_PORTAL_BE.get(), BossPortalRenderer::new);
        e.registerBlockEntityRenderer(ModBlocks.SATELLITE_DISH_BE.get(), com.noctra.zuckerwars.client.dish.SatelliteDishRenderer::new);
        e.registerBlockEntityRenderer(ModBlocks.SIMULATED_Z_CUBE_BE.get(), com.noctra.zuckerwars.client.zcube.SimulatedZCubeBlockRenderer::new);
    }

    static void dispatchClientPayload(CustomPacketPayload payload, IPayloadContext ctx) {
        if (payload instanceof BossMusicPayloads.Start p) BossMusicClient.onStart(p);
        else if (payload instanceof BossMusicPayloads.Pos p) BossMusicClient.onPos(p);
        else if (payload instanceof BossMusicPayloads.Stop p) BossMusicClient.onStop(p);
        else if (payload instanceof VfxPayload p) VfxManager.onPayload(p);
        else if (payload instanceof DistantPayloads.Update p) DistantClient.onUpdate(p);
        else if (payload instanceof DistantPayloads.Remove p) DistantClient.onRemove(p);
        else if (payload instanceof ScuBeaconPayloads.Sync p) com.noctra.zuckerwars.client.scu.ScuBeamClient.onSync(p);
        else if (payload instanceof ScuBeaconPayloads.Remove p) com.noctra.zuckerwars.client.scu.ScuBeamClient.onRemove(p);
        else if (payload instanceof ScuPortalPayloads.Sync p) com.noctra.zuckerwars.client.scu.ScuPortalClient.onSync(p);
        else if (payload instanceof ScuPortalPayloads.Remove p) com.noctra.zuckerwars.client.scu.ScuPortalClient.onRemove(p);
        else if (payload instanceof ScuPortalPayloads.Glitch p) com.noctra.zuckerwars.client.scu.ScuGlitchOverlay.onGlitch(p);
        else if (payload instanceof PropulsionPayloads.State p) com.noctra.zuckerwars.client.propulsion.PropulsionClient.onState(p);
        else if (payload instanceof AirshipPayloads.GridDelta p) com.noctra.zuckerwars.client.airship.AirshipInputClient.onGridDelta(p);
        else if (payload instanceof AirshipPayloads.NavMapData p) com.noctra.zuckerwars.client.airship.AirshipInputClient.onNavMapData(p);
        else if (payload instanceof ChromaticPayloads.State p) com.noctra.zuckerwars.client.chromatic.ChromaticClient.onState(p);
        else if (payload instanceof ChromaticPayloads.MinigunShot p) com.noctra.zuckerwars.client.chromatic.ChromaticClient.onShot(p);
        else if (payload instanceof ChromaticPayloads.MinigunStop p) com.noctra.zuckerwars.client.chromatic.MinigunSoundClient.onStop(p.entityId());
        else if (payload instanceof MonsterPayloads.State p) com.noctra.zuckerwars.client.monster.MonsterClient.onState(p);
        else if (payload instanceof MonsterPayloads.Stop p) com.noctra.zuckerwars.client.monster.MonsterClient.onStop(p);
        else if (payload instanceof DishPayloads.Flash p) com.noctra.zuckerwars.client.dish.DishClient.onFlash(p);
    }
}
