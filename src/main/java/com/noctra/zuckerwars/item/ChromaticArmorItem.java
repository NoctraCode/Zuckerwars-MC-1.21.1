package com.noctra.zuckerwars.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.TooltipFlag;

import javax.annotation.Nullable;

/** update17: Chromatic Aberration armor piece. Netherite stats; transparent vanilla armor layer so ChromaticArmorLayer renders the 3D GeckoLib model. */
public class ChromaticArmorItem extends ArmorItem {
    private static final ResourceLocation TRANSPARENT_LAYER_1 = ResourceLocation.fromNamespaceAndPath("zuckerwars", "textures/entity/equipment/humanoid/chromatic_aberration.png");
    private static final ResourceLocation TRANSPARENT_LAYER_2 = ResourceLocation.fromNamespaceAndPath("zuckerwars", "textures/entity/equipment/humanoid_leggings/chromatic_aberration.png");

    public final ArmorItem.Type type;

    public ChromaticArmorItem(ArmorItem.Type type, Properties props) {
        super(ArmorMaterials.NETHERITE, type, props.durability(type.getDurability(37)));
        this.type = type;
    }

    public static Properties properties(Properties p, ArmorItem.Type type) {
        return p.fireResistant();
    }

    @Override
    public @Nullable ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return innerModel ? TRANSPARENT_LAYER_2 : TRANSPARENT_LAYER_1;
    }

    public String tooltipKey() {
        return switch (this.type) {
            case HELMET -> "tooltip.zuckerwars.chromatic_aberration_helmet.desc";
            case CHESTPLATE -> "tooltip.zuckerwars.chromatic_aberration_chestplate.desc";
            case LEGGINGS -> "tooltip.zuckerwars.chromatic_aberration_leggings.desc";
            case BOOTS -> "tooltip.zuckerwars.chromatic_aberration_rocket_boots.desc";
            default -> "tooltip.zuckerwars.chromatic_aberration_helmet.desc";
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> out, TooltipFlag flag) {
        out.add(Component.translatable(tooltipKey()).withStyle(ChatFormatting.AQUA));
    }

    /** Smithing template item with Chromatic Aberration tooltips. */
    public static SmithingTemplateItem template(Properties props) {
        return new SmithingTemplateItem(
            Component.translatable("item.zuckerwars.chromatic_upgrade_smithing_template.applies_to"),
            Component.translatable("item.zuckerwars.chromatic_upgrade_smithing_template.ingredients"),
            Component.translatable("item.zuckerwars.chromatic_upgrade_smithing_template.base_slot"),
            Component.translatable("item.zuckerwars.chromatic_upgrade_smithing_template.additions_slot"),
            Component.translatable("upgrade.zuckerwars.chromatic_upgrade"),
            List.of(ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet"), ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate"),
                ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings"), ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots")),
            List.of(ResourceLocation.withDefaultNamespace("item/empty_slot_ingot")));
    }
}
