package com.noctra.zuckerwars.entity.zborg;

import java.util.HashMap;

import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityAttachment;
import java.util.Map;

import com.noctra.zuckerwars.Zuckerwars;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** update7: entity types of the Zuckerborg versions of the vanilla mobs (generated list). */
public final class ZborgEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, Zuckerwars.MODID);
    private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> registerEntityType(String name, EntityType.EntityFactory<T> factory, MobCategory cat, java.util.function.Consumer<EntityType.Builder<T>> cfg) {
        return ENTITIES.register(name, () -> { var b = EntityType.Builder.of(factory, cat); cfg.accept(b); return b.build(Zuckerwars.MODID + ":" + name); });
    }
    /** vanilla entity type -> Zuckerborg entity type, and reverse. */
    public static final Map<EntityType<?>, EntityType<?>> ZBORG_OF = new HashMap<>();
    public static final Map<EntityType<?>, EntityType<?>> VANILLA_OF = new HashMap<>();
    static final Map<EntityType<?>, String> VANILLA_NAMES = new HashMap<>();
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgAllay>> ALLAY = registerEntityType("zuckerborg_allay", ZborgAllay::new, MobCategory.CREATURE, b -> b.sized(0.35F, 0.6F) .eyeHeight(0.36F) .ridingOffset(0.04F) .clientTrackingRange(8) .updateInterval(2));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgArmadillo>> ARMADILLO = registerEntityType("zuckerborg_armadillo", ZborgArmadillo::new, MobCategory.CREATURE, b -> b.sized(0.7F, 0.65F).eyeHeight(0.26F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgAxolotl>> AXOLOTL = registerEntityType("zuckerborg_axolotl", ZborgAxolotl::new, MobCategory.AXOLOTLS, b -> b.sized(0.75F, 0.42F).eyeHeight(0.2751F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgBat>> BAT = registerEntityType("zuckerborg_bat", ZborgBat::new, MobCategory.AMBIENT, b -> b.sized(0.5F, 0.9F).eyeHeight(0.45F).clientTrackingRange(5));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgBee>> BEE = registerEntityType("zuckerborg_bee", ZborgBee::new, MobCategory.CREATURE, b -> b.sized(0.55F, 0.5F).eyeHeight(0.3F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgBlaze>> BLAZE = registerEntityType("zuckerborg_blaze", ZborgBlaze::new, MobCategory.MONSTER, b -> b.fireImmune().sized(0.6F, 1.8F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgBogged>> BOGGED = registerEntityType("zuckerborg_bogged", ZborgBogged::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.99F).eyeHeight(1.74F).ridingOffset(-0.7F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgBreeze>> BREEZE = registerEntityType("zuckerborg_breeze", ZborgBreeze::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.77F).eyeHeight(1.3452F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgCamel>> CAMEL = registerEntityType("zuckerborg_camel", ZborgCamel::new, MobCategory.CREATURE, b -> b.sized(1.7F, 2.375F).eyeHeight(2.275F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgCat>> CAT = registerEntityType("zuckerborg_cat", ZborgCat::new, MobCategory.CREATURE, b -> b.sized(0.6F, 0.7F).eyeHeight(0.35F).passengerAttachments(0.5125F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgCaveSpider>> CAVE_SPIDER = registerEntityType("zuckerborg_cave_spider", ZborgCaveSpider::new, MobCategory.MONSTER, b -> b.sized(0.7F, 0.5F).eyeHeight(0.45F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgChicken>> CHICKEN = registerEntityType("zuckerborg_chicken", ZborgChicken::new, MobCategory.CREATURE, b -> b.sized(0.4F, 0.7F) .eyeHeight(0.644F) .passengerAttachments(new Vec3(0.0, 0.7, -0.1)) .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgCod>> COD = registerEntityType("zuckerborg_cod", ZborgCod::new, MobCategory.WATER_AMBIENT, b -> b.sized(0.5F, 0.3F).eyeHeight(0.195F).clientTrackingRange(4));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgCow>> COW = registerEntityType("zuckerborg_cow", ZborgCow::new, MobCategory.CREATURE, b -> b.sized(0.9F, 1.4F).eyeHeight(1.3F).passengerAttachments(1.36875F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgCreeper>> CREEPER = registerEntityType("zuckerborg_creeper", ZborgCreeper::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.7F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgDolphin>> DOLPHIN = registerEntityType("zuckerborg_dolphin", ZborgDolphin::new, MobCategory.WATER_CREATURE, b -> b.sized(0.9F, 0.6F).eyeHeight(0.3F));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgDonkey>> DONKEY = registerEntityType("zuckerborg_donkey", ZborgDonkey::new, MobCategory.CREATURE, b -> b.sized(1.3964844F, 1.5F) .eyeHeight(1.425F) .passengerAttachments(1.1125F) .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgDrowned>> DROWNED = registerEntityType("zuckerborg_drowned", ZborgDrowned::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .eyeHeight(1.74F) .passengerAttachments(2.0125F) .ridingOffset(-0.7F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgElderGuardian>> ELDER_GUARDIAN = registerEntityType("zuckerborg_elder_guardian", ZborgElderGuardian::new, MobCategory.MONSTER, b -> b.sized(1.9975F, 1.9975F) .eyeHeight(0.99875F) .passengerAttachments(2.350625F) .clientTrackingRange(10) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgEnderMan>> ENDERMAN = registerEntityType("zuckerborg_enderman", ZborgEnderMan::new, MobCategory.MONSTER, b -> b.sized(0.6F, 2.9F) .eyeHeight(2.55F) .passengerAttachments(2.80625F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgEndermite>> ENDERMITE = registerEntityType("zuckerborg_endermite", ZborgEndermite::new, MobCategory.MONSTER, b -> b.sized(0.4F, 0.3F) .eyeHeight(0.13F) .passengerAttachments(0.2375F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgEnderDragon>> ENDER_DRAGON = registerEntityType("zuckerborg_ender_dragon", ZborgEnderDragon::new, MobCategory.MONSTER, b -> b.fireImmune().sized(16.0F, 8.0F).passengerAttachments(3.0F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgEvoker>> EVOKER = registerEntityType("zuckerborg_evoker", ZborgEvoker::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .passengerAttachments(2.0F) .ridingOffset(-0.6F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgFox>> FOX = registerEntityType("zuckerborg_fox", ZborgFox::new, MobCategory.CREATURE, b -> b.sized(0.6F, 0.7F) .eyeHeight(0.4F) .passengerAttachments(new Vec3(0.0, 0.6375, -0.25)) .clientTrackingRange(8) .immuneTo(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgFrog>> FROG = registerEntityType("zuckerborg_frog", ZborgFrog::new, MobCategory.CREATURE, b -> b.sized(0.5F, 0.5F).passengerAttachments(new Vec3(0.0, 0.375, -0.25)).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgGhast>> GHAST = registerEntityType("zuckerborg_ghast", ZborgGhast::new, MobCategory.MONSTER, b -> b.fireImmune() .sized(4.0F, 4.0F) .eyeHeight(2.6F) .passengerAttachments(4.0625F) .ridingOffset(0.5F) .clientTrackingRange(10) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgGiant>> GIANT = registerEntityType("zuckerborg_giant", ZborgGiant::new, MobCategory.MONSTER, b -> b.sized(3.6F, 12.0F) .eyeHeight(10.44F) .ridingOffset(-3.75F) .clientTrackingRange(10) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgGlowSquid>> GLOW_SQUID = registerEntityType("zuckerborg_glow_squid", ZborgGlowSquid::new, MobCategory.UNDERGROUND_WATER_CREATURE, b -> b.sized(0.8F, 0.8F).eyeHeight(0.4F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgGoat>> GOAT = registerEntityType("zuckerborg_goat", ZborgGoat::new, MobCategory.CREATURE, b -> b.sized(0.9F, 1.3F).passengerAttachments(1.1125F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgGuardian>> GUARDIAN = registerEntityType("zuckerborg_guardian", ZborgGuardian::new, MobCategory.MONSTER, b -> b.sized(0.85F, 0.85F) .eyeHeight(0.425F) .passengerAttachments(0.975F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgHoglin>> HOGLIN = registerEntityType("zuckerborg_hoglin", ZborgHoglin::new, MobCategory.MONSTER, b -> b.sized(1.3964844F, 1.4F).passengerAttachments(1.49375F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgHorse>> HORSE = registerEntityType("zuckerborg_horse", ZborgHorse::new, MobCategory.CREATURE, b -> b.sized(1.3964844F, 1.6F).eyeHeight(1.52F).passengerAttachments(1.44375F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgHusk>> HUSK = registerEntityType("zuckerborg_husk", ZborgHusk::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .eyeHeight(1.74F) .passengerAttachments(2.075F) .ridingOffset(-0.7F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgIllusioner>> ILLUSIONER = registerEntityType("zuckerborg_illusioner", ZborgIllusioner::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .passengerAttachments(2.0F) .ridingOffset(-0.6F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgIronGolem>> IRON_GOLEM = registerEntityType("zuckerborg_iron_golem", ZborgIronGolem::new, MobCategory.MISC, b -> b.sized(1.4F, 2.7F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgLlama>> LLAMA = registerEntityType("zuckerborg_llama", ZborgLlama::new, MobCategory.CREATURE, b -> b.sized(0.9F, 1.87F) .eyeHeight(1.7765F) .passengerAttachments(new Vec3(0.0, 1.37, -0.3)) .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgMagmaCube>> MAGMA_CUBE = registerEntityType("zuckerborg_magma_cube", ZborgMagmaCube::new, MobCategory.MONSTER, b -> b.fireImmune() .sized(0.52F, 0.52F) .eyeHeight(0.325F) .spawnDimensionsScale(4.0F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgMushroomCow>> MOOSHROOM = registerEntityType("zuckerborg_mooshroom", ZborgMushroomCow::new, MobCategory.CREATURE, b -> b.sized(0.9F, 1.4F).eyeHeight(1.3F).passengerAttachments(1.36875F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgMule>> MULE = registerEntityType("zuckerborg_mule", ZborgMule::new, MobCategory.CREATURE, b -> b.sized(1.3964844F, 1.6F).eyeHeight(1.52F).passengerAttachments(1.2125F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgOcelot>> OCELOT = registerEntityType("zuckerborg_ocelot", ZborgOcelot::new, MobCategory.CREATURE, b -> b.sized(0.6F, 0.7F).passengerAttachments(0.6375F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgPanda>> PANDA = registerEntityType("zuckerborg_panda", ZborgPanda::new, MobCategory.CREATURE, b -> b.sized(1.3F, 1.25F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgParrot>> PARROT = registerEntityType("zuckerborg_parrot", ZborgParrot::new, MobCategory.CREATURE, b -> b.sized(0.5F, 0.9F).eyeHeight(0.54F).passengerAttachments(0.4625F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgPhantom>> PHANTOM = registerEntityType("zuckerborg_phantom", ZborgPhantom::new, MobCategory.MONSTER, b -> b.sized(0.9F, 0.5F) .eyeHeight(0.175F) .passengerAttachments(0.3375F) .ridingOffset(-0.125F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgPig>> PIG = registerEntityType("zuckerborg_pig", ZborgPig::new, MobCategory.CREATURE, b -> b.sized(0.9F, 0.9F).passengerAttachments(0.86875F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgPiglin>> PIGLIN = registerEntityType("zuckerborg_piglin", ZborgPiglin::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .eyeHeight(1.79F) .passengerAttachments(2.0125F) .ridingOffset(-0.7F) .clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgPiglinBrute>> PIGLIN_BRUTE = registerEntityType("zuckerborg_piglin_brute", ZborgPiglinBrute::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .eyeHeight(1.79F) .passengerAttachments(2.0125F) .ridingOffset(-0.7F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgPillager>> PILLAGER = registerEntityType("zuckerborg_pillager", ZborgPillager::new, MobCategory.MONSTER, b -> b.canSpawnFarFromPlayer() .sized(0.6F, 1.95F) .passengerAttachments(2.0F) .ridingOffset(-0.6F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgPolarBear>> POLAR_BEAR = registerEntityType("zuckerborg_polar_bear", ZborgPolarBear::new, MobCategory.CREATURE, b -> b.immuneTo(net.minecraft.world.level.block.Blocks.POWDER_SNOW).sized(1.4F, 1.4F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgPufferfish>> PUFFERFISH = registerEntityType("zuckerborg_pufferfish", ZborgPufferfish::new, MobCategory.WATER_AMBIENT, b -> b.sized(0.7F, 0.7F).eyeHeight(0.455F).clientTrackingRange(4));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgRabbit>> RABBIT = registerEntityType("zuckerborg_rabbit", ZborgRabbit::new, MobCategory.CREATURE, b -> b.sized(0.49F, 0.6F).eyeHeight(0.59F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgRavager>> RAVAGER = registerEntityType("zuckerborg_ravager", ZborgRavager::new, MobCategory.MONSTER, b -> b.sized(1.95F, 2.2F) .passengerAttachments(new Vec3(0.0, 2.2625, -0.0625)) .clientTrackingRange(10) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSalmon>> SALMON = registerEntityType("zuckerborg_salmon", ZborgSalmon::new, MobCategory.WATER_AMBIENT, b -> b.sized(0.7F, 0.4F).eyeHeight(0.26F).clientTrackingRange(4));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSheep>> SHEEP = registerEntityType("zuckerborg_sheep", ZborgSheep::new, MobCategory.CREATURE, b -> b.sized(0.9F, 1.3F).eyeHeight(1.235F).passengerAttachments(1.2375F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgShulker>> SHULKER = registerEntityType("zuckerborg_shulker", ZborgShulker::new, MobCategory.MONSTER, b -> b.fireImmune().canSpawnFarFromPlayer().sized(1.0F, 1.0F).eyeHeight(0.5F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSilverfish>> SILVERFISH = registerEntityType("zuckerborg_silverfish", ZborgSilverfish::new, MobCategory.MONSTER, b -> b.sized(0.4F, 0.3F) .eyeHeight(0.13F) .passengerAttachments(0.2375F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSkeleton>> SKELETON = registerEntityType("zuckerborg_skeleton", ZborgSkeleton::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.99F) .eyeHeight(1.74F) .ridingOffset(-0.7F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSkeletonHorse>> SKELETON_HORSE = registerEntityType("zuckerborg_skeleton_horse", ZborgSkeletonHorse::new, MobCategory.CREATURE, b -> b.sized(1.3964844F, 1.6F) .eyeHeight(1.52F) .passengerAttachments(1.31875F) .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSlime>> SLIME = registerEntityType("zuckerborg_slime", ZborgSlime::new, MobCategory.MONSTER, b -> b.sized(0.52F, 0.52F) .eyeHeight(0.325F) .spawnDimensionsScale(4.0F) .clientTrackingRange(10) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSniffer>> SNIFFER = registerEntityType("zuckerborg_sniffer", ZborgSniffer::new, MobCategory.CREATURE, b -> b.sized(1.9F, 1.75F) .eyeHeight(1.05F) .passengerAttachments(2.09375F) .nameTagOffset(2.05F) .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSnowGolem>> SNOW_GOLEM = registerEntityType("zuckerborg_snow_golem", ZborgSnowGolem::new, MobCategory.MISC, b -> b.immuneTo(net.minecraft.world.level.block.Blocks.POWDER_SNOW) .sized(0.7F, 1.9F) .eyeHeight(1.7F) .clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSpider>> SPIDER = registerEntityType("zuckerborg_spider", ZborgSpider::new, MobCategory.MONSTER, b -> b.sized(1.4F, 0.9F) .eyeHeight(0.65F) .passengerAttachments(0.765F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgSquid>> SQUID = registerEntityType("zuckerborg_squid", ZborgSquid::new, MobCategory.WATER_CREATURE, b -> b.sized(0.8F, 0.8F).eyeHeight(0.4F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgStray>> STRAY = registerEntityType("zuckerborg_stray", ZborgStray::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.99F) .eyeHeight(1.74F) .ridingOffset(-0.7F) .immuneTo(net.minecraft.world.level.block.Blocks.POWDER_SNOW) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgStrider>> STRIDER = registerEntityType("zuckerborg_strider", ZborgStrider::new, MobCategory.CREATURE, b -> b.fireImmune().sized(0.9F, 1.7F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgTadpole>> TADPOLE = registerEntityType("zuckerborg_tadpole", ZborgTadpole::new, MobCategory.CREATURE, b -> b.sized(0.4F, 0.3F).eyeHeight(0.19500001F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgTraderLlama>> TRADER_LLAMA = registerEntityType("zuckerborg_trader_llama", ZborgTraderLlama::new, MobCategory.CREATURE, b -> b.sized(0.9F, 1.87F) .eyeHeight(1.7765F) .passengerAttachments(new Vec3(0.0, 1.37, -0.3)) .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgTropicalFish>> TROPICAL_FISH = registerEntityType("zuckerborg_tropical_fish", ZborgTropicalFish::new, MobCategory.WATER_AMBIENT, b -> b.sized(0.5F, 0.4F).eyeHeight(0.26F).clientTrackingRange(4));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgTurtle>> TURTLE = registerEntityType("zuckerborg_turtle", ZborgTurtle::new, MobCategory.CREATURE, b -> b.sized(1.2F, 0.4F).passengerAttachments(new Vec3(0.0, 0.55625, -0.25)).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgVex>> VEX = registerEntityType("zuckerborg_vex", ZborgVex::new, MobCategory.MONSTER, b -> b.fireImmune() .sized(0.4F, 0.8F) .eyeHeight(0.51875F) .passengerAttachments(0.7375F) .ridingOffset(0.04F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgVillager>> VILLAGER = registerEntityType("zuckerborg_villager", ZborgVillager::new, MobCategory.MISC, b -> b.sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgVindicator>> VINDICATOR = registerEntityType("zuckerborg_vindicator", ZborgVindicator::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .passengerAttachments(2.0F) .ridingOffset(-0.6F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgWanderingTrader>> WANDERING_TRADER = registerEntityType("zuckerborg_wandering_trader", ZborgWanderingTrader::new, MobCategory.CREATURE, b -> b.sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgWarden>> WARDEN = registerEntityType("zuckerborg_warden", ZborgWarden::new, MobCategory.MONSTER, b -> b.sized(0.9F, 2.9F) .passengerAttachments(3.15F) .attach(EntityAttachment.WARDEN_CHEST, 0.0F, 1.6F, 0.0F) .clientTrackingRange(16) .fireImmune() );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgWitch>> WITCH = registerEntityType("zuckerborg_witch", ZborgWitch::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .eyeHeight(1.62F) .passengerAttachments(2.2625F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgWitherBoss>> WITHER = registerEntityType("zuckerborg_wither", ZborgWitherBoss::new, MobCategory.MONSTER, b -> b.fireImmune() .immuneTo(net.minecraft.world.level.block.Blocks.WITHER_ROSE) .sized(0.9F, 3.5F) .clientTrackingRange(10) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgWitherSkeleton>> WITHER_SKELETON = registerEntityType("zuckerborg_wither_skeleton", ZborgWitherSkeleton::new, MobCategory.MONSTER, b -> b.fireImmune() .immuneTo(net.minecraft.world.level.block.Blocks.WITHER_ROSE) .sized(0.7F, 2.4F) .eyeHeight(2.1F) .ridingOffset(-0.875F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgWolf>> WOLF = registerEntityType("zuckerborg_wolf", ZborgWolf::new, MobCategory.CREATURE, b -> b.sized(0.6F, 0.85F) .eyeHeight(0.68F) .passengerAttachments(new Vec3(0.0, 0.81875, -0.0625)) .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgZoglin>> ZOGLIN = registerEntityType("zuckerborg_zoglin", ZborgZoglin::new, MobCategory.MONSTER, b -> b.fireImmune() .sized(1.3964844F, 1.4F) .passengerAttachments(1.49375F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgZombie>> ZOMBIE = registerEntityType("zuckerborg_zombie", ZborgZombie::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .eyeHeight(1.74F) .passengerAttachments(2.0125F) .ridingOffset(-0.7F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgZombieHorse>> ZOMBIE_HORSE = registerEntityType("zuckerborg_zombie_horse", ZborgZombieHorse::new, MobCategory.MONSTER, b -> b.sized(1.3964844F, 1.6F) .eyeHeight(1.52F) .passengerAttachments(1.31875F) .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgZombieVillager>> ZOMBIE_VILLAGER = registerEntityType("zuckerborg_zombie_villager", ZborgZombieVillager::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.95F) .passengerAttachments(2.125F) .ridingOffset(-0.7F) .eyeHeight(1.74F) .clientTrackingRange(8) );
    public static final DeferredHolder<EntityType<?>, EntityType<ZborgZombifiedPiglin>> ZOMBIFIED_PIGLIN = registerEntityType("zuckerborg_zombified_piglin", ZborgZombifiedPiglin::new, MobCategory.MONSTER, b -> b.fireImmune() .sized(0.6F, 1.95F) .eyeHeight(1.79F) .passengerAttachments(2.0F) .ridingOffset(-0.7F) .clientTrackingRange(8) );

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener(ZborgEntities::onAttributes);
        bus.addListener(ZborgEntities::onSpawnPlacements);
        bus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork((Runnable) ZborgEntities::link));
    }

    public static void ensureLinked() { if (VANILLA_OF.isEmpty()) link(); }
    static void link() {
        link("allay", ALLAY.get());
        link("armadillo", ARMADILLO.get());
        link("axolotl", AXOLOTL.get());
        link("bat", BAT.get());
        link("bee", BEE.get());
        link("blaze", BLAZE.get());
        link("bogged", BOGGED.get());
        link("breeze", BREEZE.get());
        link("camel", CAMEL.get());
        link("cat", CAT.get());
        link("cave_spider", CAVE_SPIDER.get());
        link("chicken", CHICKEN.get());
        link("cod", COD.get());
        link("cow", COW.get());
        link("creeper", CREEPER.get());
        link("dolphin", DOLPHIN.get());
        link("donkey", DONKEY.get());
        link("drowned", DROWNED.get());
        link("elder_guardian", ELDER_GUARDIAN.get());
        link("enderman", ENDERMAN.get());
        link("endermite", ENDERMITE.get());
        link("ender_dragon", ENDER_DRAGON.get());
        link("evoker", EVOKER.get());
        link("fox", FOX.get());
        link("frog", FROG.get());
        link("ghast", GHAST.get());
        link("giant", GIANT.get());
        link("glow_squid", GLOW_SQUID.get());
        link("goat", GOAT.get());
        link("guardian", GUARDIAN.get());
        link("hoglin", HOGLIN.get());
        link("horse", HORSE.get());
        link("husk", HUSK.get());
        link("illusioner", ILLUSIONER.get());
        link("iron_golem", IRON_GOLEM.get());
        link("llama", LLAMA.get());
        link("magma_cube", MAGMA_CUBE.get());
        link("mooshroom", MOOSHROOM.get());
        link("mule", MULE.get());
        link("ocelot", OCELOT.get());
        link("panda", PANDA.get());
        link("parrot", PARROT.get());
        link("phantom", PHANTOM.get());
        link("pig", PIG.get());
        link("piglin", PIGLIN.get());
        link("piglin_brute", PIGLIN_BRUTE.get());
        link("pillager", PILLAGER.get());
        link("polar_bear", POLAR_BEAR.get());
        link("pufferfish", PUFFERFISH.get());
        link("rabbit", RABBIT.get());
        link("ravager", RAVAGER.get());
        link("salmon", SALMON.get());
        link("sheep", SHEEP.get());
        link("shulker", SHULKER.get());
        link("silverfish", SILVERFISH.get());
        link("skeleton", SKELETON.get());
        link("skeleton_horse", SKELETON_HORSE.get());
        link("slime", SLIME.get());
        link("sniffer", SNIFFER.get());
        link("snow_golem", SNOW_GOLEM.get());
        link("spider", SPIDER.get());
        link("squid", SQUID.get());
        link("stray", STRAY.get());
        link("strider", STRIDER.get());
        link("tadpole", TADPOLE.get());
        link("trader_llama", TRADER_LLAMA.get());
        link("tropical_fish", TROPICAL_FISH.get());
        link("turtle", TURTLE.get());
        link("vex", VEX.get());
        link("villager", VILLAGER.get());
        link("vindicator", VINDICATOR.get());
        link("wandering_trader", WANDERING_TRADER.get());
        link("warden", WARDEN.get());
        link("witch", WITCH.get());
        link("wither", WITHER.get());
        link("wither_skeleton", WITHER_SKELETON.get());
        link("wolf", WOLF.get());
        link("zoglin", ZOGLIN.get());
        link("zombie", ZOMBIE.get());
        link("zombie_horse", ZOMBIE_HORSE.get());
        link("zombie_villager", ZOMBIE_VILLAGER.get());
        link("zombified_piglin", ZOMBIFIED_PIGLIN.get());
    }

    static void link(String vanilla, EntityType<?> z) {
        EntityType<?> v = BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(vanilla));
        if (v == null) return;
        ZBORG_OF.put(v, z);
        VANILLA_OF.put(z, v);
        VANILLA_NAMES.put(z, vanilla);
    }

    public static String vanillaName(EntityType<?> z) { return VANILLA_NAMES.get(z); }

    static void onAttributes(EntityAttributeCreationEvent e) {
        ensureLinked();
        e.put(ALLAY.get(), attributesFor(ALLAY.get(), net.minecraft.world.entity.animal.allay.Allay.class));
        e.put(ARMADILLO.get(), attributesFor(ARMADILLO.get(), net.minecraft.world.entity.animal.armadillo.Armadillo.class));
        e.put(AXOLOTL.get(), attributesFor(AXOLOTL.get(), net.minecraft.world.entity.animal.axolotl.Axolotl.class));
        e.put(BAT.get(), attributesFor(BAT.get(), net.minecraft.world.entity.ambient.Bat.class));
        e.put(BEE.get(), attributesFor(BEE.get(), net.minecraft.world.entity.animal.Bee.class));
        e.put(BLAZE.get(), attributesFor(BLAZE.get(), net.minecraft.world.entity.monster.Blaze.class));
        e.put(BOGGED.get(), attributesFor(BOGGED.get(), net.minecraft.world.entity.monster.Bogged.class));
        e.put(BREEZE.get(), attributesFor(BREEZE.get(), net.minecraft.world.entity.monster.breeze.Breeze.class));
        e.put(CAMEL.get(), attributesFor(CAMEL.get(), net.minecraft.world.entity.animal.camel.Camel.class));
        e.put(CAT.get(), attributesFor(CAT.get(), net.minecraft.world.entity.animal.Cat.class));
        e.put(CAVE_SPIDER.get(), attributesFor(CAVE_SPIDER.get(), net.minecraft.world.entity.monster.CaveSpider.class));
        e.put(CHICKEN.get(), attributesFor(CHICKEN.get(), net.minecraft.world.entity.animal.Chicken.class));
        e.put(COD.get(), attributesFor(COD.get(), net.minecraft.world.entity.animal.Cod.class));
        e.put(COW.get(), attributesFor(COW.get(), net.minecraft.world.entity.animal.Cow.class));
        e.put(CREEPER.get(), attributesFor(CREEPER.get(), net.minecraft.world.entity.monster.Creeper.class));
        e.put(DOLPHIN.get(), attributesFor(DOLPHIN.get(), net.minecraft.world.entity.animal.Dolphin.class));
        e.put(DONKEY.get(), attributesFor(DONKEY.get(), net.minecraft.world.entity.animal.horse.Donkey.class));
        e.put(DROWNED.get(), attributesFor(DROWNED.get(), net.minecraft.world.entity.monster.Drowned.class));
        e.put(ELDER_GUARDIAN.get(), attributesFor(ELDER_GUARDIAN.get(), net.minecraft.world.entity.monster.ElderGuardian.class));
        e.put(ENDERMAN.get(), attributesFor(ENDERMAN.get(), net.minecraft.world.entity.monster.EnderMan.class));
        e.put(ENDERMITE.get(), attributesFor(ENDERMITE.get(), net.minecraft.world.entity.monster.Endermite.class));
        e.put(ENDER_DRAGON.get(), attributesFor(ENDER_DRAGON.get(), net.minecraft.world.entity.boss.enderdragon.EnderDragon.class));
        e.put(EVOKER.get(), attributesFor(EVOKER.get(), net.minecraft.world.entity.monster.Evoker.class));
        e.put(FOX.get(), attributesFor(FOX.get(), net.minecraft.world.entity.animal.Fox.class));
        e.put(FROG.get(), attributesFor(FROG.get(), net.minecraft.world.entity.animal.frog.Frog.class));
        e.put(GHAST.get(), attributesFor(GHAST.get(), net.minecraft.world.entity.monster.Ghast.class));
        e.put(GIANT.get(), attributesFor(GIANT.get(), net.minecraft.world.entity.monster.Giant.class));
        e.put(GLOW_SQUID.get(), attributesFor(GLOW_SQUID.get(), net.minecraft.world.entity.GlowSquid.class));
        e.put(GOAT.get(), attributesFor(GOAT.get(), net.minecraft.world.entity.animal.goat.Goat.class));
        e.put(GUARDIAN.get(), attributesFor(GUARDIAN.get(), net.minecraft.world.entity.monster.Guardian.class));
        e.put(HOGLIN.get(), attributesFor(HOGLIN.get(), net.minecraft.world.entity.monster.hoglin.Hoglin.class));
        e.put(HORSE.get(), attributesFor(HORSE.get(), net.minecraft.world.entity.animal.horse.Horse.class));
        e.put(HUSK.get(), attributesFor(HUSK.get(), net.minecraft.world.entity.monster.Husk.class));
        e.put(ILLUSIONER.get(), attributesFor(ILLUSIONER.get(), net.minecraft.world.entity.monster.Illusioner.class));
        e.put(IRON_GOLEM.get(), attributesFor(IRON_GOLEM.get(), net.minecraft.world.entity.animal.IronGolem.class));
        e.put(LLAMA.get(), attributesFor(LLAMA.get(), net.minecraft.world.entity.animal.horse.Llama.class));
        e.put(MAGMA_CUBE.get(), attributesFor(MAGMA_CUBE.get(), net.minecraft.world.entity.monster.MagmaCube.class));
        e.put(MOOSHROOM.get(), attributesFor(MOOSHROOM.get(), net.minecraft.world.entity.animal.MushroomCow.class));
        e.put(MULE.get(), attributesFor(MULE.get(), net.minecraft.world.entity.animal.horse.Mule.class));
        e.put(OCELOT.get(), attributesFor(OCELOT.get(), net.minecraft.world.entity.animal.Ocelot.class));
        e.put(PANDA.get(), attributesFor(PANDA.get(), net.minecraft.world.entity.animal.Panda.class));
        e.put(PARROT.get(), attributesFor(PARROT.get(), net.minecraft.world.entity.animal.Parrot.class));
        e.put(PHANTOM.get(), attributesFor(PHANTOM.get(), net.minecraft.world.entity.monster.Phantom.class));
        e.put(PIG.get(), attributesFor(PIG.get(), net.minecraft.world.entity.animal.Pig.class));
        e.put(PIGLIN.get(), attributesFor(PIGLIN.get(), net.minecraft.world.entity.monster.piglin.Piglin.class));
        e.put(PIGLIN_BRUTE.get(), attributesFor(PIGLIN_BRUTE.get(), net.minecraft.world.entity.monster.piglin.PiglinBrute.class));
        e.put(PILLAGER.get(), attributesFor(PILLAGER.get(), net.minecraft.world.entity.monster.Pillager.class));
        e.put(POLAR_BEAR.get(), attributesFor(POLAR_BEAR.get(), net.minecraft.world.entity.animal.PolarBear.class));
        e.put(PUFFERFISH.get(), attributesFor(PUFFERFISH.get(), net.minecraft.world.entity.animal.Pufferfish.class));
        e.put(RABBIT.get(), attributesFor(RABBIT.get(), net.minecraft.world.entity.animal.Rabbit.class));
        e.put(RAVAGER.get(), attributesFor(RAVAGER.get(), net.minecraft.world.entity.monster.Ravager.class));
        e.put(SALMON.get(), attributesFor(SALMON.get(), net.minecraft.world.entity.animal.Salmon.class));
        e.put(SHEEP.get(), attributesFor(SHEEP.get(), net.minecraft.world.entity.animal.Sheep.class));
        e.put(SHULKER.get(), attributesFor(SHULKER.get(), net.minecraft.world.entity.monster.Shulker.class));
        e.put(SILVERFISH.get(), attributesFor(SILVERFISH.get(), net.minecraft.world.entity.monster.Silverfish.class));
        e.put(SKELETON.get(), attributesFor(SKELETON.get(), net.minecraft.world.entity.monster.Skeleton.class));
        e.put(SKELETON_HORSE.get(), attributesFor(SKELETON_HORSE.get(), net.minecraft.world.entity.animal.horse.SkeletonHorse.class));
        e.put(SLIME.get(), attributesFor(SLIME.get(), net.minecraft.world.entity.monster.Slime.class));
        e.put(SNIFFER.get(), attributesFor(SNIFFER.get(), net.minecraft.world.entity.animal.sniffer.Sniffer.class));
        e.put(SNOW_GOLEM.get(), attributesFor(SNOW_GOLEM.get(), net.minecraft.world.entity.animal.SnowGolem.class));
        e.put(SPIDER.get(), attributesFor(SPIDER.get(), net.minecraft.world.entity.monster.Spider.class));
        e.put(SQUID.get(), attributesFor(SQUID.get(), net.minecraft.world.entity.animal.Squid.class));
        e.put(STRAY.get(), attributesFor(STRAY.get(), net.minecraft.world.entity.monster.Stray.class));
        e.put(STRIDER.get(), attributesFor(STRIDER.get(), net.minecraft.world.entity.monster.Strider.class));
        e.put(TADPOLE.get(), attributesFor(TADPOLE.get(), net.minecraft.world.entity.animal.frog.Tadpole.class));
        e.put(TRADER_LLAMA.get(), attributesFor(TRADER_LLAMA.get(), net.minecraft.world.entity.animal.horse.TraderLlama.class));
        e.put(TROPICAL_FISH.get(), attributesFor(TROPICAL_FISH.get(), net.minecraft.world.entity.animal.TropicalFish.class));
        e.put(TURTLE.get(), attributesFor(TURTLE.get(), net.minecraft.world.entity.animal.Turtle.class));
        e.put(VEX.get(), attributesFor(VEX.get(), net.minecraft.world.entity.monster.Vex.class));
        e.put(VILLAGER.get(), attributesFor(VILLAGER.get(), net.minecraft.world.entity.npc.Villager.class));
        e.put(VINDICATOR.get(), attributesFor(VINDICATOR.get(), net.minecraft.world.entity.monster.Vindicator.class));
        e.put(WANDERING_TRADER.get(), attributesFor(WANDERING_TRADER.get(), net.minecraft.world.entity.npc.WanderingTrader.class));
        e.put(WARDEN.get(), attributesFor(WARDEN.get(), net.minecraft.world.entity.monster.warden.Warden.class));
        e.put(WITCH.get(), attributesFor(WITCH.get(), net.minecraft.world.entity.monster.Witch.class));
        e.put(WITHER.get(), attributesFor(WITHER.get(), net.minecraft.world.entity.boss.wither.WitherBoss.class));
        e.put(WITHER_SKELETON.get(), attributesFor(WITHER_SKELETON.get(), net.minecraft.world.entity.monster.WitherSkeleton.class));
        e.put(WOLF.get(), attributesFor(WOLF.get(), net.minecraft.world.entity.animal.Wolf.class));
        e.put(ZOGLIN.get(), attributesFor(ZOGLIN.get(), net.minecraft.world.entity.monster.Zoglin.class));
        e.put(ZOMBIE.get(), attributesFor(ZOMBIE.get(), net.minecraft.world.entity.monster.Zombie.class));
        e.put(ZOMBIE_HORSE.get(), attributesFor(ZOMBIE_HORSE.get(), net.minecraft.world.entity.animal.horse.ZombieHorse.class));
        e.put(ZOMBIE_VILLAGER.get(), attributesFor(ZOMBIE_VILLAGER.get(), net.minecraft.world.entity.monster.ZombieVillager.class));
        e.put(ZOMBIFIED_PIGLIN.get(), attributesFor(ZOMBIFIED_PIGLIN.get(), net.minecraft.world.entity.monster.ZombifiedPiglin.class));
    }

    /** Uses Minecraft's authoritative DefaultAttributes for the matching vanilla EntityType (e.g. Slime/Phantom use Monster attributes with ATTACK_DAMAGE), falling back to reflection. */
    @SuppressWarnings("unchecked")
    static AttributeSupplier attributesFor(EntityType<? extends LivingEntity> zborgType, Class<?> fallbackCls) {
        EntityType<?> vanilla = VANILLA_OF.get(zborgType);
        if (vanilla != null && DefaultAttributes.hasSupplier(vanilla)) {
            return DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) vanilla);
        }
        return attributes(fallbackCls);
    }

    /** Copies the vanilla class's attribute builder (createAttributes or similar static no-arg builder), else mob defaults. */
    static AttributeSupplier attributes(Class<?> cls) {
        for (Class<?> k = cls; k != null && k != Object.class; k = k.getSuperclass()) {
            for (java.lang.reflect.Method m : k.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(m.getModifiers()) || m.getParameterCount() != 0) continue;
                if (m.getReturnType() != AttributeSupplier.Builder.class) continue;
                try {
                    m.setAccessible(true);
                    return ((AttributeSupplier.Builder) m.invoke(null)).build();
                } catch (Throwable ignored) {}
            }
        }
        return net.minecraft.world.entity.Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 3.0).build();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void onSpawnPlacements(net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) {
        for (var holder : ENTITIES.getEntries()) {
            EntityType<?> t = holder.get();
            event.register((EntityType) t, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, rand) -> {
                    if (level instanceof net.minecraft.world.level.ServerLevelAccessor sla
                            && com.noctra.zuckerwars.simulation.SimulationDimension.is(sla.getLevel())
                            && (reason == net.minecraft.world.entity.MobSpawnType.NATURAL
                                || reason == net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION)) {
                        return com.noctra.zuckerwars.simulation.SimulationIslandSpawner.canSpawnZborgAt(sla.getLevel(), pos, type);
                    }
                    return true;
                },
                net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    private ZborgEntities() {}
}
