package com.sentinela.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Entidade de teste/visual do avatar Sentinela; o jogador continua recebendo os poderes pelo servidor. */
public class SentinelaEntity extends IncursionMobEntity {
	public SentinelaEntity(EntityType<? extends IncursionMobEntity> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.7));
		this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 20.0f));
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
