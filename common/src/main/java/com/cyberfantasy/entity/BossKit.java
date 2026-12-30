package com.cyberfantasy.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class BossKit {
    public static List<ServerPlayer> players(Mob boss, double radius) {
        return ((ServerLevel) boss.level()).getPlayers(p -> p.isAlive() && !p.isSpectator() && p.distanceTo(boss) <= radius);
    }

    public static void ring(Mob boss, ParticleOptions type, double radius) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            ((ServerLevel) boss.level()).sendParticles(type, boss.getX() + Math.cos(a) * radius, boss.getY() + 0.3,
                    boss.getZ() + Math.sin(a) * radius, 2, 0.05, 0.1, 0.05, 0.01);
        }
    }

    public static void line(Mob boss, Vec3 to, ParticleOptions type) {
        Vec3 from = boss.getEyePosition();
        for (int i = 0; i <= 30; i++) {
            Vec3 at = from.lerp(to, i / 30.0);
            ((ServerLevel) boss.level()).sendParticles(type, at.x, at.y, at.z, 3, 0.08, 0.08, 0.08, 0);
        }
    }

    public static void sound(Mob boss, SoundEvent sound) {
        boss.level().playSound(null, boss.blockPosition(), sound, SoundSource.HOSTILE, 2f, 0.8f);
    }

    public static void minions(Mob boss, int count) {
        ServerLevel level = (ServerLevel) boss.level();
        if (level.getEntitiesOfClass(Vex.class, boss.getBoundingBox().inflate(32)).size() >= 4) return;
        for (int i = 0; i < count; i++) {
            Vex vex = EntityType.VEX.create(level);
            if (vex == null) continue;
            vex.moveTo(boss.getX() + i - 1, boss.getY() + 3, boss.getZ(), 0, 0);
            vex.setLimitedLife(400);
            vex.setTarget(boss.getTarget());
            level.addFreshEntity(vex);
        }
    }

    /** Every player who took part gets their own core. */
    public static void reward(Mob boss, Item core, String story) {
        if (boss.level().isClientSide) return;
        for (Player player : players(boss, 48)) {
            ItemStack stack = new ItemStack(core);
            if (!player.getInventory().add(stack)) player.drop(stack, false);
            player.sendSystemMessage(Component.translatable(story));
        }
    }
}
