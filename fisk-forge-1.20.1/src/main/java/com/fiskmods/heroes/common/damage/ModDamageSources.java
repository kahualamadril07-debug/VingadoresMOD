package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.entity.EntityIllusionDrone;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.entity.arrow.EntityCarrotArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityPufferfishArrow;
import com.fiskmods.heroes.common.entity.projectile.AbstractEntityWeb;
import com.fiskmods.heroes.common.entity.projectile.EntityBatarang;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import com.fiskmods.heroes.common.entity.projectile.EntityEnergyBolt;
import com.fiskmods.heroes.common.entity.projectile.EntityGrenade;
import com.fiskmods.heroes.common.entity.projectile.EntityIcicle;
import com.fiskmods.heroes.common.entity.projectile.EntityThrowingStar;
import com.fiskmods.heroes.common.entity.projectile.EntityThrownShield;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import java.util.function.Function;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;

public enum ModDamageSources implements Function<Entity, EntityDamageSourceSH> {
   BURN("burn", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.FIRE, 1.0F).setProjectile()),
   COLLISION("flyIntoPlayer", t -> ((IExtendedDamage)t).setIndirect()),
   ENERGY("energy", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.ENERGY, 1.0F).setProjectile()),
   PLASMA("plasma", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.ENERGY, 1.0F).setProjectile()),
   FREEZE("freeze.player", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.COLD, 1.0F).setDamageIsAbsolute().setProjectile()),
   LIGHTNING("lightning", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.ELECTRICITY, 1.0F).setProjectile()),
   REPULSOR("repulsor", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.ENERGY, 1.0F).setProjectile()),
   ENERGY_BLAST("energyBlast", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.ENERGY, 1.0F).setProjectile()),
   SOUND("sound", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.SOUND, 1.0F).setProjectile().setDamageIsAbsolute()),
   SPIKE("spike", t -> ((IExtendedDamage)t).put(DamageType.CACTUS, 1.0F)),
   THORNS("thorns", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.CACTUS, 1.0F, DamageType.THORNS, 1.0F)),
   EARTH_CRACK("earthCrack", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.MAGIC, 1.0F)),
   ELDRITCH_WHIP("magic", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.MAGIC, 1.0F, DamageType.FIRE, 1.0F)),
   MAGIC("magic", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.MAGIC, 1.0F)),
   TREMOR("tremor", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.EXPLOSION, 1.0F)),
   EXPLOSION("explosion", t -> ((IExtendedDamage)((IExtendedDamage)t).setIndirect()).put(DamageType.EXPLOSION, 1.0F));

   public static final DamageSource SUFFOCATE = new DamageSourceSH("suffocate").setDamageBypassesArmor();
   public static final DamageSource FLY_INTO_WALL = new DamageSourceSH("flyInto");
   public static final DamageSource BLACK_HOLE = new DamageSourceSH("blackHole").setDamageBypassesArmor().setDamageAllowedInCreativeMode();
   public static final DamageSource SNAKE = new DamageSourceSH("snake").setDamageIsAbsolute();
   public static final DamageSource DISINTEGRATE = new DamageSourceSH("disintegrate").setDamageBypassesArmor();
   public static final DamageSource HOT_OVEN = new DamageSourceSH("hotOven").setFireDamage();
   public static final DamageSource BULLET_PRESS = new DamageSourceSH("bulletPress").setDamageBypassesArmor().setDamageIsAbsolute();
   private final Function<Entity, EntityDamageSourceSH> func;

   <T extends DamageSource & IExtendedDamage<T>> ModDamageSources(String s, Function<T, DamageSource> f) {
      this.func = entity -> (EntityDamageSourceSH)f.apply((T)(new EntityDamageSourceSH(s, entity)));
   }

   public EntityDamageSourceSH apply(Entity entity) {
      return this.func.apply(entity);
   }

   public static EntityDamageSourceIndirectSH causeBatarangDamage(EntityBatarang batarang, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("batarang", batarang, entity).put(DamageType.SHURIKEN, 1.0F).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeThrowingStarDamage(EntityThrowingStar throwingStar, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("throwingStar", throwingStar, entity).put(DamageType.SHURIKEN, 1.0F).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeFireballDamage(Entity fireball, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("fireball", fireball, entity).put(DamageType.FIRE, 1.0F).setProjectile();
   }

   public static DamageSource causeShieldDamage(EntityThrownShield shield, Entity entity) {
      return new EntityDamageSourceIndirectSH("thrownShield", shield, entity).setProjectile();
   }

   public static DamageSource causeCarrowDamage(EntityCarrotArrow arrow, Entity entity) {
      return new EntityDamageSourceIndirectSH("carrow", arrow, entity).setProjectile();
   }

   public static DamageSource causePufferfishDamage(EntityPufferfishArrow arrow, Entity entity) {
      return new EntityDamageSourceIndirectSH("pufferfish", arrow, entity).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeLaserDamage(EntityEnergyBolt laser, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("laser", laser, entity).put(DamageType.ENERGY, 1.0F).setProjectile().setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeIcicleDamage(EntityIcicle icicle, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("icicle", icicle, entity).inherit(DamageProfiles.ICICLE).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeSpikeDamage(EntityCactusSpike spike, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("spike", spike, entity).inherit(DamageProfiles.SPIKE).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeBulletDamage(EntityIllusionDrone drone, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("bullet", drone, entity).put(DamageType.BULLET, 1.0F).setProjectile();
   }

   public static DamageSourceProjectile causeBulletDamage(SimulatedProjectile projectile, Entity entity) {
      return (DamageSourceProjectile)new DamageSourceProjectile("bullet", entity, projectile).put(DamageType.BULLET, 1.0F).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeTentacleDamage(EntityTentacle tentacle, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("jab", tentacle, entity).inherit(DamageProfiles.TENTACLE_JAB).setProjectile();
   }

   public static EntityDamageSourceIndirectSH causeWebDamage(AbstractEntityWeb web, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("web", web, entity).inherit(DamageProfiles.IMPACT_WEB).setProjectile();
   }

   public static DamageSource causeFreezeExplosionDamage(FreezeExplosion explosion) {
      return explosion != null && explosion.getExplosivePlacedBy() != null
         ? new EntityDamageSourceSH("explosion.player", explosion.getExplosivePlacedBy()).inherit(DamageProfiles.COLD_BALL).setIndirect()
         : new DamageSourceSH("explosion").inherit(DamageProfiles.COLD_BALL).setIndirect();
   }

   public static DamageSource causeGrenadeExplosionDamage(EntityGrenade grenade) {
      return grenade != null && grenade.getThrower() != null
         ? new EntityDamageSourceIndirectSH("explosion.player", grenade, grenade.getThrower()).inherit(DamageProfiles.GRENADE).setIndirect()
         : new DamageSourceSH("explosion").inherit(DamageProfiles.GRENADE).setIndirect();
   }
}
