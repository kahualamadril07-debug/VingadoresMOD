package com.fiskmods.heroes.common.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** Port fiel da interface IExtendedEntityProperties (Forge 1.7.10). */
public interface IExtendedEntityProperties {
   void saveNBTData(CompoundTag compound);

   void loadNBTData(CompoundTag compound);

   void init(Entity entity, Level world);
}
