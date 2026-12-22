package com.sentinela.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Base para os inimigos animados da incursao. */
public abstract class IncursionMobEntity extends PathfinderMob implements GeoEntity {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	protected IncursionMobEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
	}

	protected abstract String animationName();

	protected String movingAnimationName() {
		return "animation." + animationName() + ".walk";
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", 3, state -> {
			String name = animationName();
			if (state.isMoving()) {
				return state.setAndContinue(RawAnimation.begin().thenLoop(movingAnimationName()));
			}
			return state.setAndContinue(RawAnimation.begin().thenLoop("animation." + name + ".idle"));
		}));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide && this.tickCount % 12 == 0) {
			this.level().addParticle(com.sentinela.registry.ModParticles.FX_SMOKE.get(),
					getX(), getY() + getBbHeight() * .7, getZ(), 0, .015, 0);
		}
	}
}
