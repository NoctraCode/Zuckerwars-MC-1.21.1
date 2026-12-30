package com.noctra.zuckerwars.client.zborg;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerHeadModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;

import com.mojang.blaze3d.vertex.PoseStack;

/** 1.21.1 Zuckerborg-retextured villager profession layer. */
public class ZborgVillagerProfessionLayer<T extends LivingEntity & VillagerDataHolder, M extends EntityModel<T> & VillagerHeadModel> extends RenderLayer<T, M> {
    private static final Int2ObjectMap<ResourceLocation> LEVEL_LOCATIONS = Util.make(new Int2ObjectOpenHashMap<>(), map -> {
        map.put(1, ResourceLocation.withDefaultNamespace("stone"));
        map.put(2, ResourceLocation.withDefaultNamespace("iron"));
        map.put(3, ResourceLocation.withDefaultNamespace("gold"));
        map.put(4, ResourceLocation.withDefaultNamespace("emerald"));
        map.put(5, ResourceLocation.withDefaultNamespace("diamond"));
    });

    private final String path;

    public ZborgVillagerProfessionLayer(RenderLayerParent<T, M> parent, ResourceManager resourceManager, String path) {
        super(parent);
        this.path = path;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        VillagerData data = entity.getVillagerData();
        VillagerType type = data.getType();
        VillagerProfession prof = data.getProfession();
        M model = getParentModel();
        ResourceLocation typeLoc = ZborgSkinLayer.remap(getVanillaLoc("type", BuiltInRegistries.VILLAGER_TYPE.getKey(type)));
        renderColoredCutoutModel(model, typeLoc, poseStack, buffer, packedLight, entity, -1);
        if (prof != VillagerProfession.NONE && !entity.isBaby()) {
            ResourceLocation profLoc = ZborgSkinLayer.remap(getVanillaLoc("profession", BuiltInRegistries.VILLAGER_PROFESSION.getKey(prof)));
            renderColoredCutoutModel(model, profLoc, poseStack, buffer, packedLight, entity, -1);
            if (prof != VillagerProfession.NITWIT) {
                ResourceLocation lvlKey = LEVEL_LOCATIONS.get(Mth.clamp(data.getLevel(), 1, LEVEL_LOCATIONS.size()));
                if (lvlKey != null) {
                    ResourceLocation lvlLoc = ZborgSkinLayer.remap(getVanillaLoc("profession_level", lvlKey));
                    renderColoredCutoutModel(model, lvlLoc, poseStack, buffer, packedLight, entity, -1);
                }
            }
        }
    }

    private ResourceLocation getVanillaLoc(String folder, ResourceLocation key) {
        return key.withPath(p -> "textures/entity/" + this.path + "/" + folder + "/" + p + ".png");
    }
}
