package com.sentinela.entity;
import net.minecraft.entity.EntityType;
import net.minecraft.world.World;
public class VoidEntity extends IncursionMobEntity {
    public VoidEntity(EntityType<? extends IncursionMobEntity> type, World world) { super(type, world); }
    @Override protected void initGoals() {
        this.goalSelector.add(1, new net.minecraft.entity.ai.goal.MeleeAttackGoal(this, 0.9, false));
        this.goalSelector.add(2, new net.minecraft.entity.ai.goal.LookAtEntityGoal(this, net.minecraft.entity.player.PlayerEntity.class, 24.0f));
        this.targetSelector.add(1, new net.minecraft.entity.ai.goal.ActiveTargetGoal<>(this, net.minecraft.entity.player.PlayerEntity.class, true));
    }
    @Override protected String animationName() { return "o_vazio"; }
    @Override protected String movingAnimationName() { return "animation.o_vazio.levitate"; }
}
