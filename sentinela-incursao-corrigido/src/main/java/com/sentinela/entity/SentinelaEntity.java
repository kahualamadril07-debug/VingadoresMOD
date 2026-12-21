package com.sentinela.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/** Entidade de teste/visual do avatar Sentinela; o jogador continua recebendo os poderes pelo servidor. */
public class SentinelaEntity extends IncursionMobEntity {
    public SentinelaEntity(EntityType<? extends IncursionMobEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new WanderAroundFarGoal(this, 0.7));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 20.0f));
    }

    @Override
    protected String animationName() {
        return "sentinela";
    }

    @Override
    protected String movingAnimationName() {
        return "animation.sentinela.fly";
    }
}
