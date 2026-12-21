package com.sentinela.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.NearestAttackTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class VoidEntity extends IncursionMobEntity {
	public VoidEntity(EntityType<? extends IncursionMobEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 0.9, false));
		this.goalSelector.addGoal(2, new LookAtTargetGoal(this, Player.class, 24.0f));
		this.targetSelector.addGoal(1, new NearestAttackTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected String animationName() {
		return "o_vazio";
	}

	@Override
	protected String movingAnimationName() {
		return "animation.o_vazio.levitate";
	}
}
