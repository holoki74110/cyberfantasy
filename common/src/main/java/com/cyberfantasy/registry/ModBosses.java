package com.cyberfantasy.registry;

import com.cyberfantasy.CyberFantasy;
import com.cyberfantasy.entity.*;
import dev.architectury.registry.level.entity.EntityAttributeRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.WitherSkeleton;

public final class ModBosses {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(CyberFantasy.MOD_ID, Registries.ENTITY_TYPE);

    public static final RegistrySupplier<EntityType<AetherGolem>> GOLEM = ENTITIES.register("aether_golem",
            () -> EntityType.Builder.of(AetherGolem::new, MobCategory.MONSTER).sized(1.4f, 2.7f).build("aether_golem"));
    public static final RegistrySupplier<EntityType<ChronosKnight>> KNIGHT = ENTITIES.register("chronos_knight",
            () -> EntityType.Builder.of(ChronosKnight::new, MobCategory.MONSTER).sized(0.7f, 2.4f).fireImmune().build("chronos_knight"));
    public static final RegistrySupplier<EntityType<VoidArchitect>> ARCHITECT = ENTITIES.register("void_architect",
            () -> EntityType.Builder.of(VoidArchitect::new, MobCategory.MONSTER).sized(0.6f, 1.95f).fireImmune().build("void_architect"));

    private static AttributeSupplier.Builder stats(AttributeSupplier.Builder b, double health, double damage, double scale) {
        return b.add(Attributes.MAX_HEALTH, health).add(Attributes.ATTACK_DAMAGE, damage).add(Attributes.SCALE, scale)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    public static void register() {
        ENTITIES.register();
        EntityAttributeRegistry.register(GOLEM, () -> stats(IronGolem.createAttributes(), 250, 10, 1.3));
        EntityAttributeRegistry.register(KNIGHT, () -> stats(WitherSkeleton.createAttributes(), 350, 9, 1.4));
        EntityAttributeRegistry.register(ARCHITECT, () -> stats(Evoker.createAttributes(), 500, 12, 1.8));
    }
}
