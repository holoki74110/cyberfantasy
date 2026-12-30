package com.cyberfantasy.classes;

import com.cyberfantasy.network.Net;
import com.cyberfantasy.registry.ModContent;
import com.cyberfantasy.skill.Skills;
import com.cyberfantasy.upgrade.GearUpgrade;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.*;
import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

public final class ClassSystem {
    public static final int SWORD = 0, AXE = 1, SHOVEL = 2;
    private static final int[] UNLOCK = {1, 10, 20, 35, 50};
    private static final int SWITCH_COST = 16;

    public static int level(int xp) {
        return Math.min(50, 1 + xp / 20);
    }

    public static boolean holds(ItemStack stack, int chosen) {
        return chosen == SWORD && stack.is(ItemTags.SWORDS)
                || chosen == AXE && stack.is(ItemTags.AXES)
                || chosen == SHOVEL && stack.is(ItemTags.SHOVELS);
    }

    /** Skill tier usable now: limited by both mastery level and the held gear tier. */
    public static int power(ServerPlayer player) {
        ClassData.Profile p = ClassData.get(player);
        ItemStack stack = player.getMainHandItem();
        if (p.chosen < 0 || !holds(stack, p.chosen)) return 0;
        int byLevel = 0;
        for (int need : UNLOCK) if (level(p.xp[p.chosen]) >= need) byLevel++;
        return Math.min(byLevel, GearUpgrade.getTier(stack));
    }

    public static void sync(ServerPlayer player) {
        ClassData.Profile p = ClassData.get(player);
        long now = player.server.overworld().getGameTime();
        NetworkManager.sendToPlayer(player, new Net.Sync(p.chosen, p.xp[0], p.xp[1], p.xp[2],
                (int) Math.max(0, p.readyR - now), (int) Math.max(0, p.readyG - now)));
    }

    public static void action(ServerPlayer player, int id) {
        ClassData.Profile p = ClassData.get(player);
        if (id >= 0 && id <= 2) {
            if (p.chosen == id) return;
            if (p.chosen >= 0 && !player.isCreative()) {
                var crystal = ModContent.AETHER_CRYSTAL.get();
                if (player.getInventory().countItem(crystal) < SWITCH_COST) {
                    player.displayClientMessage(Component.translatable("message.cyberfantasy.switch", SWITCH_COST), true);
                    return;
                }
                player.getInventory().clearOrCountMatchingItems(s -> s.is(crystal), SWITCH_COST, player.inventoryMenu.getCraftSlots());
            }
            p.chosen = id;
            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 1f);
        } else if (id == 3 || id == 4) {
            int need = id == 3 ? 3 : 5;
            long now = player.server.overworld().getGameTime();
            long ready = id == 3 ? p.readyR : p.readyG;
            if (power(player) < need) {
                player.displayClientMessage(Component.translatable("message.cyberfantasy.locked", need).withStyle(ChatFormatting.RED), true);
                return;
            }
            if (now < ready) return;
            if (id == 3) {
                p.readyR = now + 200;
                Skills.active(player, p.chosen);
            } else {
                p.readyG = now + 1200;
                Skills.ultimate(player, p.chosen);
            }
        }
        sync(player);
    }

    private static void addXp(ServerPlayer player, int amount) {
        ClassData.Profile p = ClassData.get(player);
        if (!holds(player.getMainHandItem(), p.chosen)) return;
        int before = level(p.xp[p.chosen]);
        p.xp[p.chosen] = Math.min(980, p.xp[p.chosen] + amount);
        int after = level(p.xp[p.chosen]);
        if (after > before) {
            player.displayClientMessage(Component.literal("\u2726 LEVEL UP \u2726  Lv." + after).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7f, 1.4f);
        }
        sync(player);
    }

    public static void init() {
        PlayerEvent.PLAYER_JOIN.register(ClassSystem::sync);
        EntityEvent.LIVING_DEATH.register((entity, source) -> {
            if (source.getEntity() instanceof ServerPlayer player && entity != player) {
                addXp(player, Math.max(2, (int) (entity.getMaxHealth() / 4)));
            }
            return EventResult.pass();
        });
        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
            if (source.getEntity() instanceof ServerPlayer player && entity != player
                    && ClassData.get(player).chosen == SWORD && power(player) >= 4) {
                player.heal(Math.min(2f, amount * 0.1f));
            }
            return EventResult.pass();
        });
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (ClassData.get(player).chosen == SHOVEL && state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL)) {
                addXp(player, 1);
            }
            return EventResult.pass();
        });
        TickEvent.PLAYER_POST.register(player -> {
            if (player instanceof ServerPlayer sp) Skills.tick(sp);
        });
        TickEvent.SERVER_POST.register(Skills::tickWalls);
        LifecycleEvent.SERVER_STOPPING.register(server -> Skills.clearWalls());
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> dispatcher.register(
                Commands.literal("cflevel").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, 50)).executes(c -> {
                            ServerPlayer player = c.getSource().getPlayerOrException();
                            ClassData.Profile p = ClassData.get(player);
                            if (p.chosen >= 0) p.xp[p.chosen] = (IntegerArgumentType.getInteger(c, "level") - 1) * 20;
                            sync(player);
                            return 1;
                        }))));
    }
}
