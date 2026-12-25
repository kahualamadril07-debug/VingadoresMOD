package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.entity.SHEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Port fiel de EntityEarthCrack (1.7.10): rachadura que tragua o alvo — campos/ctors originais. */
public class EntityEarthCrack extends Entity {
   public LivingEntity caster;
   public LivingEntity target;
   public DamageProfile damageProfile;

   public EntityEarthCrack(EntityType<?> type, Level level) {
      super(type, level);
   }

   // fiel: EntityEarthCrack(World world, EntityLivingBase caster, EntityLivingBase target, DamageProfile profile)
   public EntityEarthCrack(Level level, LivingEntity caster, LivingEntity target, DamageProfile profile) {
      this(SHEntities.EARTH_CRACK.get(), level);
      this.caster = caster;
      this.target = target;
      this.damageProfile = profile;
      this.setPos(target.getX(), target.getY(), target.getZ());
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados no lote entidades
   }

   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento no lote entidades)
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento no lote entidades)
   }
}
