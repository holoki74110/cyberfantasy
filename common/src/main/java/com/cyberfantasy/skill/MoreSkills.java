package com.cyberfantasy.skill;

import com.cyberfantasy.classes.ClassData;
import com.cyberfantasy.classes.ClassSystem;
import com.cyberfantasy.upgrade.GearUpgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Skills for classes 3-9. */
public final class MoreSkills {
    public static void active(ServerPlayer p, int c) {
        Vec3 here = p.position();
        Vec3 aim = p.pick(24, 0, false).getLocation();
        if (c == ClassSystem.PICKAXE) {
            int found = 0;
            for (BlockPos pos : BlockPos.betweenClosed(p.blockPosition().offset(-8, -8, -8), p.blockPosition().offset(8, 8, 8))) {
                String id = p.level().getBlockState(pos).getBlock().getDescriptionId();
                if (found < 24 && (id.endsWith("_ore") || id.endsWith("ancient_debris"))) {
                    line(p, p.getEyePosition(), Vec3.atCenterOf(pos), ParticleTypes.END_ROD);
                    found++;
                }
            }
            sound(p, SoundEvents.AMETHYST_BLOCK_CHIME);
        } else if (c == ClassSystem.HOE) {
            for (ServerPlayer ally : allies(p, 8)) {
                ally.heal(8);
                burst(p, ally.position().add(0, 1, 0), ParticleTypes.HEART, 8);
            }
            ring(p, here, 8, ParticleTypes.HAPPY_VILLAGER);
            sound(p, SoundEvents.BEACON_ACTIVATE);
        } else if (c == ClassSystem.BOW) {
            for (int i = -1; i <= 1; i++) arrow(p, null, p.getYRot() + i * 8, p.getXRot());
            sound(p, SoundEvents.ARROW_SHOOT);
        } else if (c == ClassSystem.CROSSBOW) {
            line(p, p.getEyePosition(), aim, ParticleTypes.FLAME);
            burst(p, aim, ParticleTypes.EXPLOSION, 6);
            damage(p, aim, 4, 14);
            sound(p, SoundEvents.ANVIL_LAND);
        } else if (c == ClassSystem.TRIDENT) {
            for (LivingEntity e : enemies(p, here, 10)) {
                line(p, p.getEyePosition(), e.position().add(0, 1, 0), ParticleTypes.BUBBLE_POP);
                e.setDeltaMovement(here.subtract(e.position()).normalize().scale(1.2).add(0, 0.3, 0));
                e.hurtMarked = true;
            }
            ring(p, here, 3, ParticleTypes.SPLASH);
            sound(p, SoundEvents.AMETHYST_BLOCK_CHIME);
        } else if (c == ClassSystem.MACE) {
            p.setDeltaMovement(Vec3.directionFromRotation(0, p.getYRot()).scale(0.8).add(0, 1.0, 0));
            p.hurtMarked = true;
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false));
            ring(p, here, 5, ParticleTypes.CLOUD);
            damage(p, here, 5, 12);
            sound(p, SoundEvents.ANVIL_LAND);
        } else {
            Vec3 front = here.add(Vec3.directionFromRotation(0, p.getYRot()).scale(2.5));
            burst(p, front.add(0, 1, 0), ParticleTypes.SWEEP_ATTACK, 8);
            damage(p, front, 3, 10);
            sound(p, SoundEvents.ANVIL_LAND);
        }
    }

    public static void ultimate(ServerPlayer p, int c) {
        Vec3 here = p.position();
        Vec3 aim = p.pick(32, 0, false).getLocation();
        if (c == ClassSystem.HOE || c == ClassSystem.SHIELD) {
            for (ServerPlayer ally : allies(p, 10)) {
                ally.addEffect(new MobEffectInstance(c == ClassSystem.HOE ? MobEffects.REGENERATION : MobEffects.DAMAGE_RESISTANCE, 200, 2));
                ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 2));
            }
            for (LivingEntity e : enemies(p, here, 10)) {
                if (c == ClassSystem.HOE) e.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 2));
                e.knockback(2, p.getX() - e.getX(), p.getZ() - e.getZ());
            }
            for (int r = 2; r <= 10; r += 2) ring(p, here, r, c == ClassSystem.HOE ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.END_ROD);
            sound(p, SoundEvents.BEACON_ACTIVATE);
        } else if (c == ClassSystem.BOW) {
            for (int i = 0; i < 40; i++) {
                Arrow a = arrow(p, aim.add(p.getRandom().nextDouble() * 8 - 4, 12 + p.getRandom().nextDouble() * 4,
                        p.getRandom().nextDouble() * 8 - 4), 0, 90);
                a.setBaseDamage(4);
            }
            sound(p, SoundEvents.ARROW_SHOOT);
        } else if (c == ClassSystem.CROSSBOW) {
            Vec3 look = p.getLookAngle();
            for (int i = 2; i <= 24; i += 2) {
                Vec3 at = p.getEyePosition().add(look.scale(i));
                burst(p, at, ParticleTypes.SONIC_BOOM, 1);
                damage(p, at, 2, 8);
            }
            sound(p, SoundEvents.WARDEN_SONIC_BOOM);
        } else if (c == ClassSystem.TRIDENT) {
            for (LivingEntity e : enemies(p, here, 12)) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(p.serverLevel());
                if (bolt != null) {
                    bolt.moveTo(e.position());
                    bolt.setVisualOnly(true);
                    p.serverLevel().addFreshEntity(bolt);
                }
                e.hurt(p.damageSources().playerAttack(p), 24);
            }
        } else {
            ParticleOptions type = c == ClassSystem.MACE ? ParticleTypes.LAVA : ParticleTypes.END_ROD;
            for (int h = 0; h < 14; h++) burst(p, aim.add(0, h, 0), type, 8);
            burst(p, aim, ParticleTypes.EXPLOSION_EMITTER, 1);
            damage(p, aim, 6, c == ClassSystem.MACE ? 32 : 24);
            sound(p, SoundEvents.LIGHTNING_BOLT_THUNDER);
        }
    }

    /** On-hit passives and shield reflection. */
    public static void onHit(LivingEntity victim, DamageSource source, float amount) {
        if (victim instanceof ServerPlayer p && source.getEntity() instanceof Mob attacker
                && ClassData.get(p).chosen == ClassSystem.SHIELD && ClassSystem.power(p) >= 2) {
            attacker.hurt(p.damageSources().thorns(p), Math.min(6f, amount * 0.5f));
        }
        if (!(source.getEntity() instanceof ServerPlayer p) || victim == p) return;
        int c = ClassData.get(p).chosen;
        int power = ClassSystem.power(p);
        if (c == ClassSystem.HOE && power >= 4) victim.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
        if (c == ClassSystem.BOW && power >= 4) victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
        if (c == ClassSystem.CROSSBOW && power >= 4) victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        if (c == ClassSystem.TRIDENT && power >= 4) {
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3));
            burst(p, victim.position().add(0, 1, 0), ParticleTypes.ELECTRIC_SPARK, 20);
        }
        if (c == ClassSystem.MACE && power >= 4) victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 5));
        if (c == ClassSystem.SHIELD && power >= 4) {
            for (ServerPlayer ally : allies(p, 6)) ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0));
        }
    }

    /** Adds tier and class damage to arrows fired from upgraded bows and crossbows. */
    public static void boostArrow(Entity entity) {
        if (!(entity instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof ServerPlayer p)
                || entity.tickCount > 0 || entity.getTags().contains("cf_boosted")) return;
        ItemStack stack = p.getMainHandItem();
        if (!stack.is(Items.BOW) && !stack.is(Items.CROSSBOW)) return;
        double bonus = GearUpgrade.getTier(stack) * 0.4;
        int c = ClassData.get(p).chosen;
        if ((c == ClassSystem.BOW || c == ClassSystem.CROSSBOW) && ClassSystem.power(p) >= 2) bonus += 1;
        entity.addTag("cf_boosted");
        arrow.setBaseDamage(arrow.getBaseDamage() + bonus);
    }

    private static Arrow arrow(ServerPlayer p, Vec3 from, float yaw, float pitch) {
        Arrow a = new Arrow(p.serverLevel(), p, new ItemStack(Items.ARROW), null);
        if (from != null) a.setPos(from);
        a.shootFromRotation(p, pitch, yaw, 0, 2.8f, 1f);
        a.pickup = AbstractArrow.Pickup.DISALLOWED;
        p.serverLevel().addFreshEntity(a);
        return a;
    }

    private static List<LivingEntity> enemies(ServerPlayer p, Vec3 at, double radius) {
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius), e -> e != p && e instanceof Enemy);
    }

    private static List<ServerPlayer> allies(ServerPlayer p, double radius) {
        return p.serverLevel().getPlayers(a -> a.distanceTo(p) <= radius);
    }

    private static void damage(ServerPlayer p, Vec3 at, double radius, float amount) {
        for (LivingEntity e : enemies(p, at, radius)) e.hurt(p.damageSources().playerAttack(p), amount);
    }

    private static void burst(ServerPlayer p, Vec3 at, ParticleOptions type, int count) {
        p.serverLevel().sendParticles(type, at.x, at.y, at.z, count, 0.4, 0.4, 0.4, 0.02);
    }

    private static void ring(ServerPlayer p, Vec3 center, double radius, ParticleOptions type) {
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40;
            burst(p, center.add(Math.cos(a) * radius, 0.3, Math.sin(a) * radius), type, 1);
        }
    }

    private static void line(ServerPlayer p, Vec3 from, Vec3 to, ParticleOptions type) {
        ServerLevel level = p.serverLevel();
        for (int i = 2; i <= 20; i++) {
            Vec3 at = from.lerp(to, i / 20.0);
            level.sendParticles(p, type, true, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    private static void sound(ServerPlayer p, SoundEvent sound) {
        p.level().playSound(null, p.blockPosition(), sound, SoundSource.PLAYERS, 1f, 1f);
    }
}
