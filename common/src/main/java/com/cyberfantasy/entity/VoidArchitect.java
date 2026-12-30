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
import net.minecraft.world.entity.monster.Evoker;

public class VoidArchitect extends Evoker {
    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.cyberfantasy.void_architect"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private int timer;

    public VoidArchitect(EntityType<? extends Evoker> type, Level level) {
        super(type, level);
        xpReward = 100;
        setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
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
        if (roll == 0 || health < 0.66f) {
            BossKit.line(this, target.getEyePosition(), ParticleTypes.SOUL_FIRE_FLAME);
            if (hasLineOfSight(target)) target.hurt(damageSources().indirectMagic(this, this), 12);
            BossKit.sound(this, SoundEvents.WARDEN_SONIC_BOOM);
        }
        if (roll == 1) {
            BossKit.ring(this, ParticleTypes.REVERSE_PORTAL, 10);
            for (ServerPlayer p : BossKit.players(this, 10)) {
                p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 2));
            }
        } else if (roll == 2) {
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
        BossKit.reward(this, ModContent.VOID_CORE.get(), "story.cyberfantasy.void_architect.death");
    }
}
