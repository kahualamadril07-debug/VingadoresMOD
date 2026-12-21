package com.sentinela.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.NearestAttackTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EarthSoldierEntity extends IncursionMobEntity {
	public EarthSoldierEntity(EntityType<? extends IncursionMobEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, false));
		this.goalSelector.addGoal(2, new LookAtTargetGoal(this, Player.class, 18.0f));
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.8));
		this.targetSelector.addGoal(1, new NearestAttackTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected String animationName() {
		return "soldado_da_terra_2";
	}
}
