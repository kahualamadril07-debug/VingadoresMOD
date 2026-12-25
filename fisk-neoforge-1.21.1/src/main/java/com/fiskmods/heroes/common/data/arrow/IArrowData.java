package com.fiskmods.heroes.common.data.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

/** Port fiel de IArrowData (1.7.10): dados de flecha cravada — interface original integral. */
public interface IArrowData {
   void fromBytes(ByteBuf var1);

   void toBytes(ByteBuf var1);

   void readFromNBT(CompoundTag var1);

   void writeToNBT(CompoundTag var1);

   EntityTrickArrow getEntity(Level var1);

   ArrowType getType();
}
