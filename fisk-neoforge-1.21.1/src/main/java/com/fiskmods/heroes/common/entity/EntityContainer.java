// Port fiel de EntityContainer (1.7.10): referência a outra entidade por id (+NBT).
// NOTA (1.21.1): spawn data via ByteBuf omitido (sincronização por SynchedEntityData na entidade dona).
package com.fiskmods.heroes.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public class EntityContainer<T extends Entity> {
   private final Entity parent;
   private final Class<T> type;
   private T entity;
   private int entityId = -1;

   public EntityContainer(Class<T> type, Entity parent) {
      this.parent = parent;
      this.type = type;
   }

   public T get() {
      if (this.entity != null) {
         return this.entity;
      }

      Entity e = this.parent.level().getEntity(this.entityId);
      return this.type.isInstance(e) ? (this.entity = this.type.cast(e)) : null;
   }

   public void set(T value) {
      this.entity = value;
      this.entityId = value != null ? value.getId() : -1;
   }

   // fiel: sincronização preguiçosa por id (equivalente moderno ao spawn data)
   public void setEntityId(int id) {
      this.entityId = id;
      this.entity = null;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public void readFromNBT(CompoundTag nbt) {
      if (this.parent.getId() == nbt.getInt("ParentId")) {
         this.entityId = nbt.getInt("Id");
      }
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.putInt("Id", this.entityId);
      nbt.putInt("ParentId", this.parent.getId());
      return nbt;
   }
}
