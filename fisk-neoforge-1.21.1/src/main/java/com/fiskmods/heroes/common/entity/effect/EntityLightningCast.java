package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/** Port fiel de EntityLightningCast (1.7.10): extends AbstractEntityBlastEffect (hierarquia fiel). */
public class EntityLightningCast extends AbstractEntityBlastEffect {
      // fiel: campos originais do relampago (origem alvo + tipo de explosao)
   public Entity target;
   public Vec3 targetPos;
   public int explode;

   public EntityLightningCast(Level level, net.minecraft.world.entity.LivingEntity caster, Entity entity, Vec3 vec3, int explode) {
      this(com.fiskmods.heroes.common.entity.SHEntities.LIGHTNING_SHOT.get(), level);
      this.target = entity;
      this.targetPos = vec3;
      this.explode = explode;
      this.casterEntity = caster;
      this.setPos(caster.getX(), caster.getEyeY() - 0.1F, caster.getZ());
   }

   public EntityLightningCast(EntityType<?> type, Level level) {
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
