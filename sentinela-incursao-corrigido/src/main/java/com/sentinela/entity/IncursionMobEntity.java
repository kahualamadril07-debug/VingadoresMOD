package com.sentinela.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Base para os inimigos animados da incursao. */
public abstract class IncursionMobEntity extends PathAwareEntity implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected IncursionMobEntity(EntityType<? extends PathAwareEntity> type, World world) { super(type, world); }
    protected abstract String animationName();
    protected String movingAnimationName() { return "animation." + animationName() + ".walk"; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 3, state -> {
            String name = animationName();
            if (state.isMoving()) return state.setAndContinue(RawAnimation.begin().thenLoop(movingAnimationName()));
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation." + name + ".idle"));
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void tick() {
        super.tick();
        if (getWorld().isClient && age % 8 == 0) {
            getWorld().addParticle(net.minecraft.particle.ParticleTypes.SMOKE,
                getX(), getY() + getHeight() * .7, getZ(), 0, .015, 0);
        }
    }
}
