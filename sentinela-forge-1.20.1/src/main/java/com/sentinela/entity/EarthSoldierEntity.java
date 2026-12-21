package com.sentinela.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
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
		this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 18.0f));
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.8));
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected String animationName() {
		return "soldado_da_terra_2";
	}
}
