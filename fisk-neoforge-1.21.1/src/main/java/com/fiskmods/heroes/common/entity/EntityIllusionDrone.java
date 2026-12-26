package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.entity.SHEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityIllusionDrone (1.7.10): drone de ilusão — campos/ctors originais;
 * original extends EntityLiving → Mob no 1.21.1. Comportamento completo (movimento/ataque) nos lotes de entidades.
 */
public class EntityIllusionDrone extends Mob {
   // fiel: flags do DW 17 (bit 0 = targetless, bit 1 = shooting)
   private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(EntityIllusionDrone.class, EntityDataSerializers.BYTE);

   public int cloakTimer;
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

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FLAGS, (byte) 0);
   }

   // fiel: isTargetless/setTargetless (DW 17, bit 0)
   public boolean isTargetless() {
      return (this.entityData.get(FLAGS) & 1) == 1;
   }

   public void setTargetless(boolean flag) {
      this.entityData.set(FLAGS, (byte) (this.entityData.get(FLAGS) & -2 | (flag ? 1 : 0)));
   }

   // fiel: isShooting/setShooting (DW 17, bit 1)
   public boolean isShooting() {
      return (this.entityData.get(FLAGS) & 2) == 2;
   }

   public void setShooting(boolean flag) {
      this.entityData.set(FLAGS, (byte) (this.entityData.get(FLAGS) & -3 | (flag ? 2 : 0)));
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes();
   }

   @Override
   protected void registerGoals() {
      // fiel: objetivos do drone no lote entidades
   }
}
