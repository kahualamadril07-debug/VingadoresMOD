package com.sentinela.entity;
import net.minecraft.entity.EntityType;
import net.minecraft.world.World;
public class EarthSoldierEntity extends IncursionMobEntity {
    public EarthSoldierEntity(EntityType<? extends IncursionMobEntity> type, World world) { super(type, world); }
    @Override protected void initGoals() {
        this.goalSelector.add(1, new net.minecraft.entity.ai.goal.MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(2, new net.minecraft.entity.ai.goal.LookAtEntityGoal(this, net.minecraft.entity.player.PlayerEntity.class, 18.0f));
        this.goalSelector.add(3, new net.minecraft.entity.ai.goal.WanderAroundFarGoal(this, 0.8));
        this.targetSelector.add(1, new net.minecraft.entity.ai.goal.ActiveTargetGoal<>(this, net.minecraft.entity.player.PlayerEntity.class, true));
    }
    @Override protected String animationName() { return "soldado_da_terra_2"; }
}
