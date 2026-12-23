package com.fiskmods.heroes.common.compat;

import net.minecraft.network.FriendlyByteBuf;

/** Fiel a net.minecraft.entity.IEntityAdditionalSpawnData (Forge 1.7.10). */
public interface IEntityAdditionalSpawnData {
   void writeSpawnData(FriendlyByteBuf buffer);
   void readSpawnData(FriendlyByteBuf additionalData);
}
