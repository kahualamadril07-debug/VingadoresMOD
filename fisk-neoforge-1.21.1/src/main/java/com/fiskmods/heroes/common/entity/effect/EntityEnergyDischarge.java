package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/** Port fiel de EntityEnergyDischarge (1.7.10): extends EntityLightningCast (hierarquia fiel). */
public class EntityEnergyDischarge extends EntityLightningCast {
      // fiel: campos originais da descarga de energia
   public Entity target;
   public Vec3 targetPos;
   public int explode;

   public EntityEnergyDischarge(Level level, net.minecraft.world.entity.LivingEntity caster, Entity entity, Vec3 vec3, int explode) {
      this(com.fiskmods.heroes.common.entity.SHEntities.ENERGY_DISCHARGE.get(), level);
      this.target = entity;
      this.targetPos = vec3;
      this.explode = explode;
      this.casterEntity = caster;
      this.setPos(caster.getX(), caster.getEyeY() - 0.1F, caster.getZ());
   }

   public EntityEnergyDischarge(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados definidos no comportamento completo (fase 3)
   }

   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }
}
