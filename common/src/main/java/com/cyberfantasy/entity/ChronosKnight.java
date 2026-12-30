package com.cyberfantasy.entity;

import com.cyberfantasy.registry.ModContent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.monster.WitherSkeleton;

public class ChronosKnight extends WitherSkeleton {
    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.cyberfantasy.chronos_knight"),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
    private int timer;

    public ChronosKnight(EntityType<? extends WitherSkeleton> type, Level level) {
        super(type, level);
        xpReward = 100;
        setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        float health = getHealth() / getMaxHealth();
        bar.setProgress(health);
        if (tickCount % 5 == 0) BossKit.ring(this, ParticleTypes.END_ROD, 1.2);
        LivingEntity target = getTarget();
        if (target == null || ++timer < (health < 0.33f ? 60 : 100)) return;
        timer = 0;
        int roll = random.nextInt(3);
        if (roll == 0) {
            Vec3 behind = target.position().subtract(target.getLookAngle().multiply(2, 0, 2));
            BossKit.line(this, behind, ParticleTypes.PORTAL);
            teleportTo(behind.x, target.getY(), behind.z);
            BossKit.sound(this, SoundEvents.ENDERMAN_TELEPORT);
        } else if (roll == 1) {
            BossKit.ring(this, ParticleTypes.ENCHANT, 8);
            for (ServerPlayer p : BossKit.players(this, 8)) {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 1));
            }
            BossKit.sound(this, SoundEvents.BEACON_DEACTIVATE);
        } else {
            BossKit.minions(this, 3);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        BossKit.reward(this, ModContent.CHRONOS_CORE.get(), "story.cyberfantasy.chronos_knight.death");
    }
}
