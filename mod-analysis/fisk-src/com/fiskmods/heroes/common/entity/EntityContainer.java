package com.fiskmods.heroes.common.entity;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;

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

      Entity e = this.parent.field_70170_p.func_73045_a(this.entityId);
      return this.type.isInstance(e) ? (this.entity = this.type.cast(e)) : null;
   }

   public void set(T value) {
      this.entity = value;
      this.entityId = value != null ? value.func_145782_y() : -1;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      if (this.parent.func_145782_y() == nbt.func_74762_e("ParentId")) {
         this.entityId = nbt.func_74762_e("Id");
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74768_a("Id", this.entityId);
      nbt.func_74768_a("ParentId", this.parent.func_145782_y());
      return nbt;
   }

   public void readSpawnData(ByteBuf buf) {
      this.entityId = buf.readInt();
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.entityId);
   }
}
