package com.byeblack;

import com.byeblack.entity.MazeBeastEntity;
import com.byeblack.entity.VoidStalkerEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public class ModEntities {
    public static EntityType<VoidStalkerEntity> VOID_STALKER;
    public static EntityType<MazeBeastEntity> PALE_WALKER;
    public static EntityType<MazeBeastEntity> CRAWLER;
    public static EntityType<MazeBeastEntity> HOLLOW_GIANT;

    private static <T extends HostileEntity> EntityType<T> reg(String name, EntityType.EntityFactory<T> factory, float w, float h) {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, ByeBlack.id(name));
        return Registry.register(Registries.ENTITY_TYPE, key,
                EntityType.Builder.create(factory, SpawnGroup.MONSTER)
                        .dimensions(w, h)
                        .maxTrackingRange(12)
                        .build(key));
    }

    public static void register() {
        VOID_STALKER = reg("void_stalker", VoidStalkerEntity::new, 0.6f, 3.0f);
        PALE_WALKER = reg("pale_walker", MazeBeastEntity::new, 0.6f, 1.9f);
        CRAWLER = reg("crawler", MazeBeastEntity::new, 0.9f, 1.4f);
        HOLLOW_GIANT = reg("hollow_giant", MazeBeastEntity::new, 0.8f, 3.6f);

        FabricDefaultAttributeRegistry.register(VOID_STALKER, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 80)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.30)
                .add(EntityAttributes.ATTACK_DAMAGE, 9)
                .add(EntityAttributes.FOLLOW_RANGE, 64)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.6));

        FabricDefaultAttributeRegistry.register(PALE_WALKER, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 40)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.ATTACK_DAMAGE, 6)
                .add(EntityAttributes.FOLLOW_RANGE, 48));

        FabricDefaultAttributeRegistry.register(CRAWLER, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 26)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.38)
                .add(EntityAttributes.ATTACK_DAMAGE, 4)
                .add(EntityAttributes.FOLLOW_RANGE, 48));

        FabricDefaultAttributeRegistry.register(HOLLOW_GIANT, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 120)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.21)
                .add(EntityAttributes.ATTACK_DAMAGE, 14)
                .add(EntityAttributes.FOLLOW_RANGE, 48)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.8));
    }
}
