package com.cyberfantasy.block;

import com.cyberfantasy.registry.ModContent;
import com.cyberfantasy.upgrade.GearUpgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class UpgradeForgeBlock extends Block {
    public UpgradeForgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        for (int i = 0; i < 2; i++) {
            double dx = random.nextDouble() * 3 - 1.5;
            double dz = random.nextDouble() * 3 - 1.5;
            level.addParticle(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 2, pos.getZ() + 0.5, dx, -1, dz);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !GearUpgrade.canUpgrade(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        int next = GearUpgrade.getTier(stack) + 1;
        if (next > GearUpgrade.MAX_TIER) {
            say(player, Component.translatable("message.cyberfantasy.max"));
            return ItemInteractionResult.CONSUME;
        }
        int crystals = GearUpgrade.crystalCost(next);
        int cores = GearUpgrade.coreCost(next);
        Inventory inv = player.getInventory();
        Item core = next >= 5 ? ModContent.VOID_CORE.get() : next == 4 ? ModContent.CHRONOS_CORE.get() : ModContent.BOSS_CORE.get();
        if (!player.isCreative()) {
            if (inv.countItem(ModContent.AETHER_CRYSTAL.get()) < crystals || inv.countItem(core) < cores) {
                say(player, Component.translatable("message.cyberfantasy.need", crystals, cores, core.getDescription()));
                return ItemInteractionResult.CONSUME;
            }
            take(inv, ModContent.AETHER_CRYSTAL.get(), crystals);
            take(inv, core, cores);
        }
        GearUpgrade.apply(stack, next);
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0f, 1.2f);
        ((ServerLevel) level).sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 30, 0.3, 0.3, 0.3, 0.05);
        ServerLevel server = (ServerLevel) level;
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI / 8;
            server.sendParticles(i % 2 == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD,
                    pos.getX() + 0.5 + Math.cos(a) * 0.9, pos.getY() + i * 0.05, pos.getZ() + 0.5 + Math.sin(a) * 0.9, 1, 0, 0, 0, 0);
        }
        level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.8f, 1.5f);
        say(player, Component.translatable("message.cyberfantasy.success", next));
        return ItemInteractionResult.CONSUME;
    }

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    private static void take(Inventory inv, Item item, int amount) {
        for (int i = 0; i < inv.getContainerSize() && amount > 0; i++) {
            ItemStack slot = inv.getItem(i);
            if (slot.is(item)) {
                int used = Math.min(amount, slot.getCount());
                slot.shrink(used);
                amount -= used;
            }
        }
    }
}
