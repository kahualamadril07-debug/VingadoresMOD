package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.DamageSourceProjectile;
import com.fiskmods.heroes.common.damage.DamageSourceSH;
import com.fiskmods.heroes.common.damage.CustomDamageSourceSH;
import com.fiskmods.heroes.common.damage.EntityDamageSourceIndirectSH;
import com.fiskmods.heroes.common.damage.EntityDamageSourceSH;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de ModDamageSources (1.7.10): enum de fontes de dano do mod — ESTRUTURA ORIGINAL INTEGRAL
 * (16 valores do enum + 7 fontes estáticas + 14 cause*). 1.21.1: DamageType via holder (fase 7 datapack);
 * os tipos estendidos do mod continuam registrados em ExtendedDamage exatamente como no original.
 */
public enum ModDamageSources implements Function<Entity, EntityDamageSourceSH> {
   BURN("burn", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.FIRE, 1.0F).setDamageIsAbsolute()),
   COLLISION("flyIntoPlayer", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect()),
   ENERGY("energy", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.ENERGY, 1.0F).setDamageIsAbsolute()),
   PLASMA("plasma", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.ENERGY, 1.0F).setDamageIsAbsolute()),
   FREEZE("freeze.player", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.COLD, 1.0F).setDamageBypassesInvulnerability().setDamageIsAbsolute()),
   LIGHTNING("lightning", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.ELECTRICITY, 1.0F).setDamageIsAbsolute()),
   REPULSOR("repulsor", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.ENERGY, 1.0F).setDamageIsAbsolute()),
   ENERGY_BLAST("energyBlast", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.ENERGY, 1.0F).setDamageIsAbsolute()),
   SOUND("sound", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.SOUND, 1.0F).setDamageIsAbsolute().setDamageBypassesInvulnerability()),
   SPIKE("spike", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).put(DamageType.CACTUS, 1.0F)),
   THORNS("thorns", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.CACTUS, 1.0F, DamageType.THORNS, 1.0F)),
   EARTH_CRACK("earthCrack", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.MAGIC, 1.0F)),
   ELDRITCH_WHIP("magic", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.MAGIC, 1.0F, DamageType.FIRE, 1.0F)),
   MAGIC("magic", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.MAGIC, 1.0F)),
   TREMOR("tremor", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.EXPLOSION, 1.0F)),
   EXPLOSION("explosion", t -> ((IExtendedDamage<EntityDamageSourceSH>)(Object)t).setIndirect().put(DamageType.EXPLOSION, 1.0F));

   public static final DamageSource SUFFOCATE = new DamageSourceSH("suffocate").setDamageBypassesArmor();
   public static final DamageSource FLY_INTO_WALL = new DamageSourceSH("flyInto");
   public static final DamageSource BLACK_HOLE = new DamageSourceSH("blackHole").setDamageBypassesArmor().setDamageAllowedInCreativeMode();
   public static final DamageSource SNAKE = new DamageSourceSH("snake").setDamageBypassesInvulnerability();
   public static final DamageSource DISINTEGRATE = new DamageSourceSH("disintegrate").setDamageBypassesArmor();
   public static final DamageSource HOT_OVEN = new DamageSourceSH("hotOven").setFireDamage();
   public static final DamageSource BULLET_PRESS = new DamageSourceSH("bulletPress").setDamageBypassesArmor().setDamageBypassesInvulnerability();
   private final Function<Entity, EntityDamageSourceSH> func;

   <T extends DamageSource & IExtendedDamage<T>> ModDamageSources(String s, Function<T, DamageSource> f) {
      this.func = entity -> (EntityDamageSourceSH)f.apply((T)(new EntityDamageSourceSH(s, entity)));
   }

   public EntityDamageSourceSH apply(Entity entity) {
      return this.func.apply(entity);
   }

   public static EntityDamageSourceIndirectSH causeBatarangDamage(EntityBatarang batarang, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("batarang", batarang, entity).put(DamageType.SHURIKEN, 1.0F).setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeThrowingStarDamage(EntityThrowingStar throwingStar, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("throwingStar", throwingStar, entity).put(DamageType.SHURIKEN, 1.0F).setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeFireballDamage(Entity fireball, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("fireball", fireball, entity).put(DamageType.FIRE, 1.0F).setDamageIsAbsolute();
   }

   public static DamageSource causeShieldDamage(EntityThrownShield shield, Entity entity) {
      return new EntityDamageSourceIndirectSH("thrownShield", shield, entity).setDamageIsAbsolute();
   }

   public static DamageSource causeCarrowDamage(EntityCarrotArrow arrow, Entity entity) {
      return new EntityDamageSourceIndirectSH("carrow", arrow, entity).setDamageIsAbsolute();
   }

   public static DamageSource causePufferfishDamage(EntityPufferfishArrow arrow, Entity entity) {
      return new EntityDamageSourceIndirectSH("pufferfish", arrow, entity).setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeLaserDamage(EntityEnergyBolt laser, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("laser", laser, entity).put(DamageType.ENERGY, 1.0F).setDamageIsAbsolute().setDamageBypassesInvulnerability();
   }

   public static EntityDamageSourceIndirectSH causeIcicleDamage(EntityIcicle icicle, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("icicle", icicle, entity).inherit(DamageProfiles.ICICLE).setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeSpikeDamage(EntityCactusSpike spike, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("spike", spike, entity).inherit(DamageProfiles.SPIKE).setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeBulletDamage(EntityIllusionDrone drone, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("bullet", drone, entity).put(DamageType.BULLET, 1.0F).setDamageIsAbsolute();
   }

   public static DamageSourceProjectile causeBulletDamage(SimulatedProjectile projectile, Entity entity) {
      return (DamageSourceProjectile)new DamageSourceProjectile("bullet", entity, projectile).put(DamageType.BULLET, 1.0F).setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeTentacleDamage(EntityTentacle tentacle, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("jab", tentacle, entity).inherit(DamageProfiles.TENTACLE_JAB).setDamageIsAbsolute();
   }

   public static EntityDamageSourceIndirectSH causeWebDamage(AbstractEntityWeb web, Entity entity) {
      return (EntityDamageSourceIndirectSH)new EntityDamageSourceIndirectSH("web", web, entity).inherit(DamageProfiles.IMPACT_WEB).setDamageIsAbsolute();
   }

   public static DamageSource causeFreezeExplosionDamage(FreezeExplosion explosion) {
      return explosion != null && explosion.getExplosivePlacedBy() != null
         ? new EntityDamageSourceSH("explosion.player", explosion.getExplosivePlacedBy()).inherit(DamageProfiles.COLD_BALL).setIndirect()
         : new DamageSourceSH("explosion").inherit(DamageProfiles.COLD_BALL).setIndirect();
   }

   public static DamageSource causeGrenadeExplosionDamage(EntityGrenade grenade) {
      return grenade != null && grenade.getOwner() != null
         ? new EntityDamageSourceIndirectSH("explosion.player", grenade, grenade.getOwner()).inherit(DamageProfiles.GRENADE).setIndirect()
         : new DamageSourceSH("explosion").inherit(DamageProfiles.GRENADE).setIndirect();
   }
}
