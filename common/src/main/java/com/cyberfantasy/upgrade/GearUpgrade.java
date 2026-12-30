package com.cyberfantasy.upgrade;

import com.cyberfantasy.CyberFantasy;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class GearUpgrade {
    public static final int MAX_TIER = 5;
    private static final String KEY = "cyberfantasy_tier";
    private static final ResourceLocation BONUS_ID = ResourceLocation.fromNamespaceAndPath(CyberFantasy.MOD_ID, "tier_damage");

    public static boolean canUpgrade(ItemStack stack) {
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS)
                || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.HOES)
                || stack.is(Items.MACE) || stack.is(Items.TRIDENT)
                || stack.is(Items.BOW) || stack.is(Items.CROSSBOW) || stack.is(Items.SHIELD)
                || stack.getItem() instanceof net.minecraft.world.item.ArmorItem;
    }

    public static int getTier(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(KEY);
    }

    public static int crystalCost(int nextTier) {
        return nextTier * 4;
    }

    public static int coreCost(int nextTier) {
        return nextTier >= 3 ? 1 : 0;
    }

    public static void apply(ItemStack stack, int tier) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, (CompoundTag tag) -> tag.putInt(KEY, tier));

        if (stack.getItem() instanceof net.minecraft.world.item.ArmorItem armor) {
            EquipmentSlot slot = armor.getEquipmentSlot();
            addBonus(stack, ResourceLocation.fromNamespaceAndPath(CyberFantasy.MOD_ID, "tier_armor_" + slot.getName()),
                    Attributes.ARMOR_TOUGHNESS, tier * 0.75, EquipmentSlotGroup.bySlot(slot));
        } else if (!stack.is(Items.BOW) && !stack.is(Items.CROSSBOW) && !stack.is(Items.SHIELD)) {
            addBonus(stack, BONUS_ID, Attributes.ATTACK_DAMAGE, tier * 1.5, EquipmentSlotGroup.MAINHAND);
        }

        String bar = "\u25C6".repeat(tier) + "\u25C7".repeat(MAX_TIER - tier);
        stack.set(DataComponents.LORE, new ItemLore(List.of(
                gradient("\u2726 AETHER TIER " + tier + " \u2726"),
                Component.literal(bar).withStyle(ChatFormatting.AQUA),
                Component.literal("\u2694 Aether Power +" + tier).withStyle(ChatFormatting.GRAY))));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(tier >= 3 ? 7402 : 7401));
        if (tier >= 5) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
    }

    private static void addBonus(ItemStack stack, ResourceLocation id, Holder<Attribute> attribute, double amount, EquipmentSlotGroup group) {
        ItemAttributeModifiers current = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        if (current.modifiers().isEmpty()) current = stack.getItem().getDefaultAttributeModifiers();
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : current.modifiers()) {
            if (!entry.modifier().id().equals(id)) builder.add(entry.attribute(), entry.modifier(), entry.slot());
        }
        builder.add(attribute, new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE), group);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
    }

    private static Component gradient(String text) {
        net.minecraft.network.chat.MutableComponent out = Component.empty();
        for (int i = 0; i < text.length(); i++) {
            float f = (float) i / text.length();
            int rgb = ((int) (53 + 200 * f) << 16) | ((int) (224 - 130 * f) << 8) | 255;
            out.append(Component.literal(String.valueOf(text.charAt(i)))
                    .withStyle(style -> style.withColor(rgb).withBold(true).withItalic(false)));
        }
        return out;
    }
}
