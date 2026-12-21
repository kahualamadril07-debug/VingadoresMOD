package com.sentinela.entity;

import com.sentinela.Config;
import com.sentinela.block.CorruptionHelper;
import com.sentinela.incursion.IncursionManager;
import com.sentinela.registry.ModParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Missil da Terra 2. Cai do ceu em direcao aos jogadores. O Sentinela pode pegar um missil
 * no ar e devolve-lo para a Terra 2 (veja PowerManager#returnMissile).
 */
public class MissileEntity extends Projectile implements GeoEntity {
	private static final RawAnimation BOOST = RawAnimation.begin().thenLoop("animation.missil.boost");

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	/** Sincronizado com o cliente: sem isso o rastro dourado do missil devolvido nunca aparece. */
	private static final EntityDataAccessor<Boolean> RETURNED =
			SynchedEntityData.defineId(MissileEntity.class, EntityDataSerializers.BOOLEAN);

	private int life;
	private int returnedAge;

	public MissileEntity(EntityType<? extends MissileEntity> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public boolean isReturned() {
		return this.entityData.get(RETURNED);
	}

	/** Aponta o missil para uma direcao e define a velocidade (blocos por tick). */
	public void aim(Vec3 direction, double speed) {
		Vec3 dir = direction.normalize();
		this.setDeltaMovement(dir.scale(speed));
		// Mesma conta que o jogo usa para orientar entidades:
		// yaw = atan2(-x, z) e pitch = -atan2(y, horizontal). Sem o sinal, o missil
		// nasce espelhado e so se corrige no tick seguinte.
		float yaw = (float) (Mth.atan2(-dir.x, dir.z) * (180.0 / Math.PI));
		float pitch = (float) (-Mth.atan2(dir.y, dir.horizontalDistance()) * (180.0 / Math.PI));
		this.setYRot(yaw);
		this.setXRot(pitch);
		this.yRotO = yaw;
		this.xRotO = pitch;
		this.hasImpulse = true;
	}

	/** O Sentinela devolve o missil: ele passa a ser do jogador e voa em direcao a Terra 2. */
	public void redirect(Entity newOwner, Vec3 direction) {
		this.setOwner(newOwner);
		this.entityData.set(RETURNED, true);
		this.returnedAge = 0;
		this.aim(direction, 2.0);
	}

	@Override
	protected void defineSynchedData() {
		this.entityData.define(RETURNED, false);
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean("Returned", isReturned());
		nbt.putInt("Life", life);
		nbt.putInt("ReturnedAge", returnedAge);
		// Velocidade explicita: sem restaurar o movimento o missil fica CONGELADO
		// no ar apos reiniciar o servidor (ele nao tem gravidade para cair sozinho).
		nbt.putDouble("VX", this.getDeltaMovement().x);
		nbt.putDouble("VY", this.getDeltaMovement().y);
		nbt.putDouble("VZ", this.getDeltaMovement().z);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		this.entityData.set(RETURNED, nbt.getBoolean("Returned"));
		this.life = nbt.getInt("Life");
		this.returnedAge = nbt.getInt("ReturnedAge");
		if (nbt.contains("VX", 99)) {
			this.setDeltaMovement(new Vec3(nbt.getDouble("VX"), nbt.getDouble("VY"), nbt.getDouble("VZ")));
			this.hasImpulse = true;
		}
	}

	@Override
	public void tick() {
		super.tick();
		Level level = this.level();
		Vec3 vel = this.getDeltaMovement();

		if (!level.isClientSide) {
			Vec3 start = this.position();
			Vec3 end = start.add(vel);
			HitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
			EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, this, start, end,
					this.getBoundingBox().expandTowards(vel).inflate(1.0), this::canHitEntity);
			if (entityHit != null) {
				hit = entityHit;
			}
			if (hit.getType() != HitResult.Type.MISS && this.isAlive()) {
				this.onHit(hit);
			}
		}

		if (this.isRemoved()) {
			return;
		}

		this.setPos(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);
		faceMotion();

		if (level.isClientSide) {
			spawnTrail(level, vel);
		} else {
			life++;
			if (isReturned()) {
				returnedAge++;
				if (returnedAge > 45) {
					arriveAtEarth2();
					return;
				}
			}
			if (life > 600) {
				this.discard();
			}
		}
	}

	/** Rotaciona o missil para a direcao do voo (mesma formula do aim). */
	private void faceMotion() {
		Vec3 vel = this.getDeltaMovement();
		if (vel.lengthSqr() < 1.0E-7) {
			return;
		}
		float yaw = (float) (Mth.atan2(-vel.x, vel.z) * (180.0 / Math.PI));
		float pitch = (float) (-Mth.atan2(vel.y, vel.horizontalDistance()) * (180.0 / Math.PI));
		this.setYRot(yaw);
		this.setXRot(pitch);
	}

	private void spawnTrail(Level level, Vec3 vel) {
		Vec3 back = vel.lengthSqr() > 1.0E-4 ? vel.normalize().scale(-0.9) : Vec3.ZERO;
		double x = this.getX() + back.x;
		double y = this.getY() + this.getBbHeight() * 0.5 + back.y;
		double z = this.getZ() + back.z;
		level.addParticle(ModParticles.FX_GLOW.get(), x, y, z, -vel.x * 0.1, -vel.y * 0.1, -vel.z * 0.1);
		level.addParticle(ModParticles.FX_SMOKE.get(), x, y, z, 0.0, 0.0, 0.0);
		if (isReturned()) {
			level.addParticle(ModParticles.FX_STREAK.get(), x, y, z, 0.0, 0.0, 0.0);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		// Missil devolvido nao explode no caminho: ele conta como "chegou" e empurra a Terra 2.
		// Sem isso, devolver um missil embaixo de um teto desperdicava a energia sem empurrar nada.
		if (isReturned()) {
			arriveAtEarth2();
		} else {
			detonate();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hit) {
		if (isReturned()) {
			arriveAtEarth2();
		} else {
			detonate();
		}
	}

	private void detonate() {
		if (!(this.level() instanceof ServerLevel level)) {
			return;
		}
		level.explode(this, this.getX(), this.getY(), this.getZ(), 3.0f, Level.ExplosionInteraction.NONE);
		if (!isReturned()) {
			CorruptionHelper.seed(level, this.blockPosition(), 3, 4);
		}
		this.discard();
	}

	/** Missil devolvido que chega la em cima: explode no ceu e empurra a Terra 2 para longe. */
	private void arriveAtEarth2() {
		if (this.level() instanceof ServerLevel level) {
			// Impacto com efeitos proprios (sem flash/explosao padrao do Minecraft).
			level.sendParticles(ModParticles.FX_RING.get(), this.getX(), this.getY() + 0.8, this.getZ(), 2, 0.25, 0.15, 0.25, 0);
			level.sendParticles(ModParticles.FX_SMOKE.get(), this.getX(), this.getY() + 0.6, this.getZ(), 10, 1.2, 0.8, 1.2, 0.05);
			level.sendParticles(ModParticles.FX_SPARK.get(), this.getX(), this.getY() + 0.8, this.getZ(), 16, 1.5, 1.0, 1.5, 0.3);
			level.sendParticles(ModParticles.FX_GLOW.get(), this.getX(), this.getY() + 0.8, this.getZ(), 6, 0.6, 0.5, 0.6, 0.1);
			level.playSound(null, this.blockPosition(), SoundEvents.DRAGON_FIREBALL_EXPLODE,
					SoundSource.HOSTILE, 4.0f, 0.7f);
			IncursionManager.push(Config.MISSILE_PUSH);
		}
		this.discard();
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "main", 0, state -> state.setAndContinue(BOOST)));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}
}
