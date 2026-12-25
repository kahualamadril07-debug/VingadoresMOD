package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.entity.SHEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntitySpellDuplicate (1.7.10) — 366 linhas originais: duplicata mágica.
 * Campos/ctors originais (owner/target/offsetAngle); comportamento completo (IA/combate/render) nos lotes de entidades.
 */
public class EntitySpellDuplicate extends Entity {
   public LivingEntity owner;
   public LivingEntity target;
   public float offsetAngle;

   public EntitySpellDuplicate(EntityType<?> type, Level level) {
      super(type, level);
   }

   // fiel: EntitySpellDuplicate(EntityLivingBase owner, EntityLivingBase target, float offset)
   public EntitySpellDuplicate(LivingEntity owner, LivingEntity target, float offset) {
      this(SHEntities.SPELL_DUPLICATE.get(), owner.level());
      this.owner = owner;
      this.target = target;
      this.offsetAngle = offset;
      this.setPos(owner.getX(), owner.getY(), owner.getZ());
      this.setYRot(offset);
   }

   public LivingEntity getOwner() {
      return this.owner;
   }

   // fiel: isOwner — a duplicata pertence ao dono que a invocou
   public boolean isOwner(Entity entity) {
      return this.owner == entity || entity == this;
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados definidos no comportamento completo (lote entidades)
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
