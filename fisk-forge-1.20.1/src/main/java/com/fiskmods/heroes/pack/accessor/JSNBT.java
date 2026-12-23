package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.SaveHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

@Accessor
public class JSNBT {
   public static final JSNBT EMPTY = new JSNBT(new CompoundTag(), null);
   protected final CompoundTag tag;
   private final ItemStack stack;

   private JSNBT(CompoundTag compound, ItemStack itemstack) {
      this.tag = compound;
      this.stack = itemstack;
   }

   protected void updateRoot() {
      if (this.stack != null && !this.stack.hasTagCompound()) {
         this.stack.setTagCompound(this.tag);
      }
   }

   public static JSNBT wrap(CompoundTag compound, ItemStack stack) {
      return compound != null ? new JSNBT(compound, stack) : new JSNBT(new CompoundTag(), stack);
   }

   public static JSNBT wrap(CompoundTag compound) {
      return compound != null ? new JSNBT(compound, null) : EMPTY;
   }

   @Accessor.Desc("Checks if this NBT tag contains no sub-tags.")
   public boolean isEmpty() {
      return this.tag.hasNoTags();
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Checks if this NBT tag contains a sub-tag with the specified key.")
   public boolean contains(String key) {
      return this.tag.contains(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Byte) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public byte getByte(String key) {
      return this.tag.getByte(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Short) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public short getShort(String key) {
      return this.tag.getShort(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Integer) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public int getInt(String key) {
      return this.tag.getInt(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Long) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public long getLong(String key) {
      return this.tag.getLong(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Float) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public float getFloat(String key) {
      return this.tag.getFloat(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Double) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public double getDouble(String key) {
      return this.tag.getDouble(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (String) value of the sub-tag with the specified key, or an empty String if no such key is stored.")
   public String getString(String key) {
      return this.tag.getString(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Byte Array) value of the sub-tag with the specified key, or an empty Array if no such key is stored.")
   public byte[] getByteArray(String key) {
      return this.tag.getByteArray(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Integer Array) value of the sub-tag with the specified key, or an empty Array if no such key is stored.")
   public int[] getIntArray(String key) {
      return this.tag.getIntArray(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Boolean) value of the sub-tag with the specified key, or false if no such key is stored.")
   public boolean getBoolean(String key) {
      return this.tag.getBoolean(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (JSNBT) value of the sub-tag with the specified key, or a new empty NBT tag if no such key is stored.")
   public JSNBT getCompound(String key) {
      return wrap(this.tag.getCompound(key));
   }

   private JSNBTList getList(String key, int type) {
      return JSNBTList.wrap(this.tag.getList(key, type));
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored.")
   public JSNBTList getList(String key) {
      return this.getList(key, 10);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc(
      "Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored. Validates that the tag type stored within is String."
   )
   public JSNBTList getStringList(String key) {
      return this.getList(key, 8);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc(
      "Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored. Validates that the tag type stored within is Array (Integer)."
   )
   public JSNBTList getIntArrayList(String key) {
      return this.getList(key, 11);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc(
      "Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored. Validates that the tag type stored within is Double."
   )
   public JSNBTList getDoubleList(String key) {
      return this.getList(key, 6);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc(
      "Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored. Validates that the tag type stored within is Float."
   )
   public JSNBTList getFloatList(String key) {
      return this.getList(key, 5);
   }

   @Override
   public String toString() {
      return this.tag.toString();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj instanceof String) {
         return this.tag.equals(SaveHelper.fromJson(String.valueOf(obj)));
      } else {
         return obj instanceof JSNBT ? this.tag.equals(((JSNBT)obj).tag) : this.toString().equals(String.valueOf(obj));
      }
   }
}
