package com.fiskmods.heroes.client.pack.json;

import com.fiskmods.heroes.common.data.effect.EffectContainer;
import java.util.List;
import java.util.function.Function;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTBase.NBTPrimitive;

public enum NBTType {
   FLOAT(tag -> tag instanceof NBTPrimitive ? ((NBTPrimitive)tag).func_150288_h() : null, obj -> new NBTTagFloat((Float)obj)),
   INTEGER(tag -> tag instanceof NBTPrimitive ? ((NBTPrimitive)tag).func_150287_d() : null, obj -> new NBTTagInt((Integer)obj)),
   BOOLEAN(tag -> tag instanceof NBTPrimitive ? ((NBTPrimitive)tag).func_150290_f() != 0 : null, obj -> new NBTTagByte((byte)((Boolean)obj ? 1 : 0))),
   EFFECT_LIST(tag -> EffectContainer.readListFromNBT(tag), obj -> EffectContainer.writeListToNBT((List<EffectContainer>)obj));

   private final Function<NBTBase, Object> reader;
   private final Function<Object, NBTBase> writer;

   NBTType(Function<NBTBase, Object> reader, Function<Object, NBTBase> writer) {
      this.reader = reader;
      this.writer = writer;
   }

   public Object read(NBTBase tag) {
      return this.reader.apply(tag);
   }

   public NBTBase write(Object obj) {
      return this.writer.apply(obj);
   }
}
