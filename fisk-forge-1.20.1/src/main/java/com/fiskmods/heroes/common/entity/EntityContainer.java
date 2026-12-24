package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;

public class EntityContainer<T extends Entity> implements IEntityAdditionalSpawnData {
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

      Entity e = this.parent.level.getEntityByID(this.entityId);
      return this.type.isInstance(e) ? (this.entity = this.type.cast(e)) : null;
   }

   public void set(T value) {
      this.entity = value;
      this.entityId = value != null ? value.getId() : -1;
   }

   public void readFromNBT(CompoundTag nbt) {
      if (this.parent.getId() == nbt.getInt("ParentId")) {
         this.entityId = nbt.getInt("Id");
      }
   }

   public CompoundTag save(CompoundTag nbt) {
      nbt.putInt("Id", this.entityId);
      nbt.putInt("ParentId", this.parent.getId());
      return nbt;
   }

   public void readSpawnData(ByteBuf buf) {
      this.entityId = buf.readInt();
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.entityId);
   }
}
