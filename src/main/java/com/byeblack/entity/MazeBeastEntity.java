package com.byeblack.entity;

import com.byeblack.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** Labirent yaratiklari: Pale Walker, Crawler, Hollow Giant (tur EntityType'a gore degisir). */
public class MazeBeastEntity extends HostileEntity {
    public MazeBeastEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.add(3, new HearVoiceGoal(this, 40, 1.1));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 24f));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        EntityType<?> t = getType();
        if (t == ModEntities.CRAWLER) return SoundEvents.ENTITY_SPIDER_AMBIENT;
        if (t == ModEntities.HOLLOW_GIANT) return SoundEvents.ENTITY_RAVAGER_AMBIENT;
        return SoundEvents.ENTITY_ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        EntityType<?> t = getType();
        if (t == ModEntities.CRAWLER) return SoundEvents.ENTITY_SPIDER_HURT;
        if (t == ModEntities.HOLLOW_GIANT) return SoundEvents.ENTITY_RAVAGER_HURT;
        return SoundEvents.ENTITY_ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        EntityType<?> t = getType();
        if (t == ModEntities.CRAWLER) return SoundEvents.ENTITY_SPIDER_DEATH;
        if (t == ModEntities.HOLLOW_GIANT) return SoundEvents.ENTITY_RAVAGER_DEATH;
        return SoundEvents.ENTITY_ZOMBIE_DEATH;
    }
}
