package com.fiskmods.heroes.common.compat;

import net.minecraft.nbt.CompoundTag;

/**
 * Port fiel da classe WorldSavedData (net.minecraft.world.storage, 1.7.10).
 * O armazenamento moderno e ligado nas fases de mundo; a API e identica.
 */
public abstract class WorldSavedData {
   public final String mapName;
   private boolean dirty;

   public WorldSavedData(String name) {
      this.mapName = name;
   }

   public abstract void readFromNBT(CompoundTag nbt);

   public abstract void writeToNBT(CompoundTag nbt);

   public void markDirty() {
      this.dirty = true;
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public void setDirty(boolean isDirty) {
      this.dirty = isDirty;
   }
}
