package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.entity.SHEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityIllusionDrone (1.7.10): drone de ilusão — campos/ctors originais;
 * original extends EntityLiving → Mob no 1.21.1. Comportamento completo (movimento/ataque) nos lotes de entidades.
 */
public class EntityIllusionDrone extends Mob {
   public LivingEntity owner;
   public LivingEntity target;
   public DamageProfile damageProfile;

   public EntityIllusionDrone(EntityType<? extends Mob> type, Level level) {
      super(type, level);
   }

   // fiel: EntityIllusionDrone(EntityLivingBase owner, EntityLivingBase target, DamageProfile profile)
   public EntityIllusionDrone(LivingEntity owner, LivingEntity target, DamageProfile profile) {
      this(SHEntities.ILLUSION_DRONE.get(), owner.level());
      this.owner = owner;
      this.target = target;
      this.damageProfile = profile;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes();
   }

   @Override
   protected void registerGoals() {
      // fiel: objetivos do drone no lote entidades
   }
}
