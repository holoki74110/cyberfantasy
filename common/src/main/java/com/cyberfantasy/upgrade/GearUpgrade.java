package com.cyberfantasy.upgrade;

import com.cyberfantasy.CyberFantasy;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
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
                || stack.is(Items.MACE) || stack.is(Items.TRIDENT);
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

        ItemAttributeModifiers current = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : current.modifiers()) {
            if (!entry.modifier().id().equals(BONUS_ID)) {
                builder.add(entry.attribute(), entry.modifier(), entry.slot());
            }
        }
        builder.add(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BONUS_ID, tier * 1.5, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());

        stack.set(DataComponents.LORE, new ItemLore(List.of(
                Component.translatable("tooltip.cyberfantasy.tier", tier, MAX_TIER).withStyle(ChatFormatting.AQUA))));
        if (tier >= 3) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
    }
}
