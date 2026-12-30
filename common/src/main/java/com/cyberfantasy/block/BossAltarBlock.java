package com.cyberfantasy.block;

import com.cyberfantasy.registry.ModBosses;
import com.cyberfantasy.registry.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class BossAltarBlock extends Block {
    private static final int CRYSTALS = 8;

    public BossAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        EntityType<? extends Mob> boss = null;
        int cost = 1;
        String key = "";
        if (stack.is(ModContent.AETHER_CRYSTAL.get())) {
            boss = ModBosses.GOLEM.get(); cost = CRYSTALS; key = "aether_golem";
        } else if (stack.is(ModContent.BOSS_CORE.get())) {
            boss = ModBosses.KNIGHT.get(); key = "chronos_knight";
        } else if (stack.is(ModContent.CHRONOS_CORE.get())) {
            boss = ModBosses.ARCHITECT.get(); key = "void_architect";
        }
        if (boss == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level instanceof ServerLevel server)) return ItemInteractionResult.SUCCESS;
        if (level.getDifficulty() == Difficulty.PEACEFUL || stack.getCount() < cost
                || !server.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(32), m -> m.getType().builtInRegistryHolder().key().location().getNamespace().equals("cyberfantasy")).isEmpty()) {
            player.displayClientMessage(Component.translatable("message.cyberfantasy.altar", CRYSTALS), true);
            return ItemInteractionResult.CONSUME;
        }
        Mob mob = boss.spawn(server, pos.above(), MobSpawnType.TRIGGERED);
        if (mob == null) return ItemInteractionResult.CONSUME;
        if (!player.isCreative()) stack.shrink(cost);
        int players = server.getPlayers(p -> p.distanceToSqr(mob) < 48 * 48).size();
        var health = mob.getAttribute(Attributes.MAX_HEALTH);
        health.setBaseValue(health.getBaseValue() * (1 + 0.5 * Math.max(0, players - 1)));
        mob.setHealth(mob.getMaxHealth());
        if (key.equals("chronos_knight")) {
            mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD));
        }
        server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.getX() + 0.5, pos.getY() + 2, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
        level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2f, 0.7f);
        player.sendSystemMessage(Component.translatable("story.cyberfantasy." + key + ".spawn"));
        return ItemInteractionResult.CONSUME;
    }
}
