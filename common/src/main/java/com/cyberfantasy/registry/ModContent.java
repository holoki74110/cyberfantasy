package com.cyberfantasy.registry;

import com.cyberfantasy.CyberFantasy;
import com.cyberfantasy.block.UpgradeForgeBlock;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModContent {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(CyberFantasy.MOD_ID, Registries.BLOCK);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(CyberFantasy.MOD_ID, Registries.ITEM);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(CyberFantasy.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<Block> AETHER_ORE = BLOCKS.register("aether_ore",
            () -> new com.cyberfantasy.block.GlowBlock(BlockBehaviour.Properties.of().strength(3.0f, 3.0f).requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST).lightLevel(state -> 6).noOcclusion()));
    public static final RegistrySupplier<Block> UPGRADE_FORGE = BLOCKS.register("upgrade_forge",
            () -> new UpgradeForgeBlock(BlockBehaviour.Properties.of().strength(4.0f, 6.0f).requiresCorrectToolForDrops()
                    .sound(SoundType.METAL).lightLevel(state -> 10).noOcclusion()));

    public static final RegistrySupplier<Block> EARTH_WALL = BLOCKS.register("earth_wall",
            () -> new Block(BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.GRAVEL).noLootTable()));

    public static final RegistrySupplier<Block> BOSS_ALTAR = BLOCKS.register("boss_altar",
            () -> new com.cyberfantasy.block.BossAltarBlock(BlockBehaviour.Properties.of().strength(5.0f, 1200f)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 10).noOcclusion()));

    public static final RegistrySupplier<Item> AETHER_CRYSTAL = ITEMS.register("aether_crystal", () -> new Item(new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistrySupplier<Item> BOSS_CORE = ITEMS.register("boss_core", () -> new Item(new Item.Properties().fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final RegistrySupplier<Item> AETHER_ORE_ITEM = ITEMS.register("aether_ore",
            () -> new BlockItem(AETHER_ORE.get(), new Item.Properties()));
    public static final RegistrySupplier<Item> UPGRADE_FORGE_ITEM = ITEMS.register("upgrade_forge",
            () -> new BlockItem(UPGRADE_FORGE.get(), new Item.Properties()));

    public static final RegistrySupplier<Item> CHRONOS_CORE = ITEMS.register("chronos_core",
            () -> new Item(new Item.Properties().fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final RegistrySupplier<Item> VOID_CORE = ITEMS.register("void_core",
            () -> new Item(new Item.Properties().fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final RegistrySupplier<Item> BOSS_ALTAR_ITEM = ITEMS.register("boss_altar",
            () -> new BlockItem(BOSS_ALTAR.get(), new Item.Properties()));

    public static final RegistrySupplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeTabRegistry.create(builder -> builder
            .title(Component.translatable("itemGroup.cyberfantasy.main"))
            .icon(() -> new ItemStack(AETHER_CRYSTAL.get()))
            .displayItems((params, out) -> {
                out.accept(AETHER_ORE_ITEM.get());
                out.accept(AETHER_CRYSTAL.get());
                out.accept(BOSS_CORE.get());
                out.accept(UPGRADE_FORGE_ITEM.get());
                out.accept(BOSS_ALTAR_ITEM.get());
                out.accept(CHRONOS_CORE.get());
                out.accept(VOID_CORE.get());
            })));

    public static void register() {
        BLOCKS.register();
        ITEMS.register();
        TABS.register();
    }
}
