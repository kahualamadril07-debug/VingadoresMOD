package com.fiskmods.heroes.client.pack.json;

import com.fiskmods.heroes.common.data.effect.EffectContainer;
import java.util.List;
import java.util.function.Function;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.NumericTag;

public enum NBTType {
   FLOAT(tag -> tag instanceof NumericTag ? ((NumericTag)tag).getFloat() : null, obj -> new FloatTag((Float)obj)),
   INTEGER(tag -> tag instanceof NumericTag ? ((NumericTag)tag).getInt() : null, obj -> new IntTag((Integer)obj)),
   BOOLEAN(tag -> tag instanceof NumericTag ? ((NumericTag)tag).getByte() != 0 : null, obj -> new ByteTag((byte)((Boolean)obj ? 1 : 0))),
   EFFECT_LIST(tag -> EffectContainer.readListFromNBT(tag), obj -> EffectContainer.writeListToNBT((List<EffectContainer>)obj));

   private final Function<Tag, Object> reader;
   private final Function<Object, Tag> writer;

   NBTType(Function<Tag, Object> reader, Function<Object, Tag> writer) {
      this.reader = reader;
      this.writer = writer;
   }

   public Object read(Tag tag) {
      return this.reader.apply(tag);
   }

   public Tag write(Object obj) {
      return this.writer.apply(obj);
   }
}
