package com.cyberfantasy.skill;

import com.cyberfantasy.CyberFantasy;
import com.cyberfantasy.classes.ClassData;
import com.cyberfantasy.classes.ClassSystem;
import com.cyberfantasy.registry.ModContent;
import com.cyberfantasy.upgrade.GearUpgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class Skills {
    private record Wall(ServerLevel level, BlockPos pos, long expires) {}
    private static final List<Wall> WALLS = new ArrayList<>();

    public static void active(ServerPlayer p, int chosen) {
        if (chosen > ClassSystem.SHOVEL) { MoreSkills.active(p, chosen); return; }
        ServerLevel level = p.serverLevel();
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
        if (chosen == ClassSystem.SWORD) {
            for (int i = 1; i <= 6; i++) {
                Vec3 at = p.position().add(look.scale(i)).add(0, 1, 0);
                particles(level, ParticleTypes.SWEEP_ATTACK, at, 1, 0);
                particles(level, ParticleTypes.END_ROD, at, 8, 0.3);
                damage(p, at, 1.8, 8);
            }
            p.setDeltaMovement(look.scale(1.8).add(0, 0.2, 0));
            p.hurtMarked = true;
            sound(p, SoundEvents.PLAYER_ATTACK_SWEEP);
        } else if (chosen == ClassSystem.AXE) {
            ring(level, p.position(), 4, ParticleTypes.FLAME);
            particles(level, ParticleTypes.EXPLOSION, p.position().add(look.scale(2)), 4, 1);
            damage(p, p.position(), 4.5, 12);
            sound(p, SoundEvents.ANVIL_LAND);
        } else {
            Vec3 side = new Vec3(-look.z, 0, look.x);
            for (int s = -2; s <= 2; s++) {
                for (int h = 0; h < 3; h++) {
                    BlockPos pos = BlockPos.containing(p.position().add(look.scale(3)).add(side.scale(s)).add(0, h, 0));
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlockAndUpdate(pos, ModContent.EARTH_WALL.get().defaultBlockState());
                        WALLS.add(new Wall(level, pos, p.server.overworld().getGameTime() + 160));
                        particles(level, ParticleTypes.CLOUD, Vec3.atCenterOf(pos), 3, 0.4);
                    }
                }
            }
            sound(p, SoundEvents.ROOTED_DIRT_BREAK);
        }
    }

    public static void ultimate(ServerPlayer p, int chosen) {
        if (chosen > ClassSystem.SHOVEL) { MoreSkills.ultimate(p, chosen); return; }
        ServerLevel level = p.serverLevel();
        ParticleOptions effect = chosen == ClassSystem.SWORD ? ParticleTypes.END_ROD
                : chosen == ClassSystem.AXE ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.CLOUD;
        for (int r = 2; r <= 8; r += 2) ring(level, p.position(), r, effect);
        particles(level, ParticleTypes.EXPLOSION_EMITTER, p.position(), 1, 0);
        damage(p, p.position(), 8, chosen == ClassSystem.AXE ? 30 : 22);
        sound(p, SoundEvents.LIGHTNING_BOLT_THUNDER);
    }

    private static void damage(ServerPlayer p, Vec3 at, double radius, float amount) {
        for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(at, at).inflate(radius), e -> e != p && e instanceof Enemy)) {
            e.hurt(p.damageSources().playerAttack(p), amount);
            e.knockback(0.8, p.getX() - e.getX(), p.getZ() - e.getZ());
        }
    }

    private static void particles(ServerLevel level, ParticleOptions type, Vec3 at, int count, double spread) {
        level.sendParticles(type, at.x, at.y, at.z, count, spread, spread, spread, 0.02);
    }

    private static void ring(ServerLevel level, Vec3 center, double radius, ParticleOptions type) {
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40;
            particles(level, type, center.add(Math.cos(a) * radius, 0.3, Math.sin(a) * radius), 2, 0.05);
        }
    }

    private static void sound(ServerPlayer p, SoundEvent sound) {
        p.level().playSound(null, p.blockPosition(), sound, SoundSource.PLAYERS, 1f, 1f);
    }

    public static void tick(ServerPlayer p) {
        int tier = GearUpgrade.getTier(p.getMainHandItem());
        if (tier >= 3 && p.tickCount % 4 == 0) {
            double a = p.tickCount * 0.25;
            particles(p.serverLevel(), tier >= 5 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD,
                    p.position().add(Math.cos(a) * 0.7, 1.0, Math.sin(a) * 0.7), 1, 0);
        }
        if (p.tickCount % 10 != 0) return;
        int c = ClassData.get(p).chosen;
        int power = ClassSystem.power(p);
        passive(p, Attributes.ATTACK_SPEED, "speed", c == 0 && power >= 1 ? 0.4 : 0);
        passive(p, Attributes.ATTACK_DAMAGE, "damage", c == 0 && power >= 2 || c == 1 && power >= 1 ? 3 : 0);
        passive(p, Attributes.ARMOR_TOUGHNESS, "tough", c == 1 && power >= 2 ? 4 : 0);
        passive(p, Attributes.ATTACK_KNOCKBACK, "knock", c == 2 && power >= 2 ? 1 : 0);
        passive(p, Attributes.KNOCKBACK_RESISTANCE, "steady", c == 2 && power >= 4 ? 0.6 : 0);
        passive(p, Attributes.LUCK, "luck", c == 3 && power >= 2 || c == 4 && power >= 1 ? 2 : 0);
        passive(p, Attributes.MOVEMENT_SPEED, "move", (c == 5 || c == 6) && power >= 1 ? 0.02 : 0);
        passive(p, Attributes.SAFE_FALL_DISTANCE, "fall", c == 8 && power >= 2 ? 12 : 0);
        passive(p, Attributes.ARMOR, "guard", c == 9 && power >= 1 ? 4 : 0);
        passive(p, Attributes.ATTACK_DAMAGE, "extra", c == 3 && power >= 4 ? 3 : 0);
        if (c == 3 && power >= 1) p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 30, 1, true, false));
        if (c == 4 && power >= 2 && p.getHealth() < p.getMaxHealth() * 0.6f) p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, true));
        if (c == 7 && power >= 1) p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 30, 0, true, false));
        if (c == 7 && power >= 2) p.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 30, 0, true, false));
        if (c == 8 && power >= 1) p.addEffect(new MobEffectInstance(MobEffects.JUMP, 30, 1, true, false));
        if (c == 2 && power >= 1) p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 30, 1, true, false));
        if (c == 1 && power >= 4 && p.getHealth() < p.getMaxHealth() * 0.4f) {
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 1, true, true));
        }
    }

    private static void passive(ServerPlayer p, Holder<Attribute> attribute, String name, double value) {
        AttributeInstance instance = p.getAttribute(attribute);
        if (instance == null) return;
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CyberFantasy.MOD_ID, "passive_" + name);
        instance.removeModifier(id);
        if (value != 0) instance.addTransientModifier(new AttributeModifier(id, value, AttributeModifier.Operation.ADD_VALUE));
    }

    public static void tickWalls(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        WALLS.removeIf(w -> {
            if (now < w.expires) return false;
            remove(w);
            return true;
        });
    }

    public static void clearWalls() {
        WALLS.forEach(Skills::remove);
        WALLS.clear();
    }

    private static void remove(Wall w) {
        if (w.level.getBlockState(w.pos).is(ModContent.EARTH_WALL.get())) {
            w.level.setBlockAndUpdate(w.pos, Blocks.AIR.defaultBlockState());
        }
    }
}
