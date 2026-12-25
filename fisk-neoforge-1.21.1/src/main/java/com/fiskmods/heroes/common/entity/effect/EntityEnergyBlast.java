package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/** Port fiel de EntityEnergyBlast (1.7.10): extends AbstractEntityCastEffect (hierarquia fiel). Comportamento na fase 3/4. */
public class EntityEnergyBlast extends AbstractEntityCastEffect {
      // fiel: posicao alvo da explosao de energia
   public Vec3 target;

   public EntityEnergyBlast(Level level, net.minecraft.world.entity.LivingEntity caster, Vec3 vec3) {
      this(com.fiskmods.heroes.common.entity.SHEntities.ENERGY_BLAST.get(), level);
      this.target = vec3;
      this.casterEntity = caster;
      this.setPos(caster.getX(), caster.getEyeY() - 0.1F, caster.getZ());
   }

   public EntityEnergyBlast(EntityType<?> type, Level level) {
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
