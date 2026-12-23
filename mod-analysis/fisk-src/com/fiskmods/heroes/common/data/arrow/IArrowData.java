package com.fiskmods.heroes.common.data.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public interface IArrowData {
   void fromBytes(ByteBuf var1);

   void toBytes(ByteBuf var1);

   void readFromNBT(NBTTagCompound var1);

   void writeToNBT(NBTTagCompound var1);

   EntityTrickArrow getEntity(World var1);

   ArrowType getType();
}
