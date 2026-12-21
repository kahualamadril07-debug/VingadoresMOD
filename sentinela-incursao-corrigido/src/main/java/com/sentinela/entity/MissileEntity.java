package com.sentinela.entity;

import com.sentinela.Config;
import com.sentinela.block.CorruptionHelper;
import com.sentinela.incursion.IncursionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.DataTrackerTypes;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Missil da Terra 2. Cai do ceu em direcao aos jogadores. O Sentinela pode pegar um missil
 * no ar e devolve-lo para a Terra 2 (veja PowerManager#returnMissile).
 */
public class MissileEntity extends ProjectileEntity implements GeoEntity {
	private static final RawAnimation BOOST = RawAnimation.begin().thenLoop("animation.missil.boost");

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	/** Sincronizado com o cliente: sem isso o rastro dourado do missil devolvido nunca aparece. */
	private static final TrackedData<Boolean> RETURNED = DataTracker.registerData(MissileEntity.class, DataTrackerTypes.BOOLEAN);

	private int life;
	private int returnedAge;

	public MissileEntity(EntityType<? extends MissileEntity> type, World world) {
		super(type, world);
		this.setNoGravity(true);
	}

	public boolean isReturned() {
		return this.dataTracker.get(RETURNED);
	}

	/** Aponta o missil para uma direcao e define a velocidade (blocos por tick). */
	public void aim(Vec3d direction, double speed) {
		Vec3d dir = direction.normalize();
		this.setVelocity(dir.multiply(speed));
		// Mesma conta que o jogo usa para orientar entidades (updateRotation):
		// yaw = atan2(-x, z) e pitch = -atan2(y, horizontal). Sem o sinal, o missil
		// nasce espelhado e so se corrige no tick seguinte.
		float yaw = (float) (MathHelper.atan2(-dir.x, dir.z) * (180.0 / Math.PI));
		float pitch = (float) (-MathHelper.atan2(dir.y, dir.horizontalLength()) * (180.0 / Math.PI));
		this.setYaw(yaw);
		this.setPitch(pitch);
		this.prevYaw = yaw;
		this.prevPitch = pitch;
		this.velocityModified = true;
	}

	/** O Sentinela devolve o missil: ele passa a ser do jogador e voa em direcao a Terra 2. */
	public void redirect(Entity newOwner, Vec3d direction) {
		this.setOwner(newOwner);
		this.dataTracker.set(RETURNED, true);
		this.returnedAge = 0;
		this.aim(direction, 2.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(RETURNED, false);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putBoolean("Returned", isReturned());
		nbt.putInt("Life", life);
		nbt.putInt("ReturnedAge", returnedAge);
	}

	@Override
	protected void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		this.dataTracker.set(RETURNED, nbt.getBoolean("Returned"));
		this.life = nbt.getInt("Life");
		this.returnedAge = nbt.getInt("ReturnedAge");
	}

	@Override
	public boolean shouldRender(double distance) {
		return distance < 400.0 * 400.0;
	}

	@Override
	public void tick() {
		super.tick();
		World world = this.getWorld();
		Vec3d vel = this.getVelocity();

		if (!world.isClient) {
			HitResult hit = ProjectileUtil.getCollision(this, this::canHit);
			if (hit.getType() != HitResult.Type.MISS && this.isAlive()) {
				this.hitOrDeflect(hit);
			}
		}

		if (this.isRemoved()) {
			return;
		}

		this.setPosition(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);
		this.updateRotation();

		if (world.isClient) {
			spawnTrail(world, vel);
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

	private void spawnTrail(World world, Vec3d vel) {
		Vec3d back = vel.lengthSquared() > 1.0E-4 ? vel.normalize().multiply(-0.9) : Vec3d.ZERO;
		double x = this.getX() + back.x;
		double y = this.getY() + this.getHeight() * 0.5 + back.y;
		double z = this.getZ() + back.z;
		world.addParticle(ParticleTypes.FLAME, x, y, z, -vel.x * 0.1, -vel.y * 0.1, -vel.z * 0.1);
		world.addParticle(ParticleTypes.LARGE_SMOKE, x, y, z, 0.0, 0.0, 0.0);
		if (isReturned()) {
			world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.0, 0.0);
		}
	}

	@Override
	protected void onEntityHit(EntityHitResult hit) {
		// Missil devolvido nao explode no caminho: ele conta como "chegou" e empurra a Terra 2.
		// Sem isso, devolver um missil embaixo de um teto desperdicava a energia sem empurrar nada.
		if (isReturned()) {
			arriveAtEarth2();
		} else {
			detonate();
		}
	}

	@Override
	protected void onBlockHit(BlockHitResult hit) {
		if (isReturned()) {
			arriveAtEarth2();
		} else {
			detonate();
		}
	}

	private void detonate() {
		if (!(this.getWorld() instanceof ServerWorld world)) {
			return;
		}
		world.createExplosion(this, this.getX(), this.getY(), this.getZ(), 3.0f, World.ExplosionSourceType.NONE);
		if (!isReturned()) {
			CorruptionHelper.seed(world, this.getBlockPos(), 3, 4);
		}
		this.discard();
	}

	/** Missil devolvido que chega la em cima: explode no ceu e empurra a Terra 2 para longe. */
	private void arriveAtEarth2() {
		if (this.getWorld() instanceof ServerWorld world) {
			world.spawnParticles(ParticleTypes.FLASH, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);
			world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(), 2, 2.0, 2.0, 2.0, 0);
			world.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE,
					SoundCategory.HOSTILE, 4.0f, 0.7f);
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
