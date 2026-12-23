package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.SaveHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

@Accessor
public class JSNBT {
   public static final JSNBT EMPTY = new JSNBT(new NBTTagCompound(), null);
   protected final NBTTagCompound tag;
   private final ItemStack stack;

   private JSNBT(NBTTagCompound compound, ItemStack itemstack) {
      this.tag = compound;
      this.stack = itemstack;
   }

   protected void updateRoot() {
      if (this.stack != null && !this.stack.func_77942_o()) {
         this.stack.func_77982_d(this.tag);
      }
   }

   public static JSNBT wrap(NBTTagCompound compound, ItemStack stack) {
      return compound != null ? new JSNBT(compound, stack) : new JSNBT(new NBTTagCompound(), stack);
   }

   public static JSNBT wrap(NBTTagCompound compound) {
      return compound != null ? new JSNBT(compound, null) : EMPTY;
   }

   @Accessor.Desc("Checks if this NBT tag contains no sub-tags.")
   public boolean isEmpty() {
      return this.tag.func_82582_d();
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Checks if this NBT tag contains a sub-tag with the specified key.")
   public boolean hasKey(String key) {
      return this.tag.func_74764_b(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Byte) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public byte getByte(String key) {
      return this.tag.func_74771_c(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Short) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public short getShort(String key) {
      return this.tag.func_74765_d(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Integer) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public int getInteger(String key) {
      return this.tag.func_74762_e(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Long) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public long getLong(String key) {
      return this.tag.func_74763_f(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Float) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public float getFloat(String key) {
      return this.tag.func_74760_g(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Double) value of the sub-tag with the specified key, or 0 if no such key is stored.")
   public double getDouble(String key) {
      return this.tag.func_74769_h(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (String) value of the sub-tag with the specified key, or an empty String if no such key is stored.")
   public String getString(String key) {
      return this.tag.func_74779_i(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Byte Array) value of the sub-tag with the specified key, or an empty Array if no such key is stored.")
   public byte[] getByteArray(String key) {
      return this.tag.func_74770_j(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Integer Array) value of the sub-tag with the specified key, or an empty Array if no such key is stored.")
   public int[] getIntArray(String key) {
      return this.tag.func_74759_k(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (Boolean) value of the sub-tag with the specified key, or false if no such key is stored.")
   public boolean getBoolean(String key) {
      return this.tag.func_74767_n(key);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (JSNBT) value of the sub-tag with the specified key, or a new empty NBT tag if no such key is stored.")
   public JSNBT getCompoundTag(String key) {
      return wrap(this.tag.func_74775_l(key));
   }

   private JSNBTList getTagList(String key, int type) {
      return JSNBTList.wrap(this.tag.func_150295_c(key, type));
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc("Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored.")
   public JSNBTList getTagList(String key) {
      return this.getTagList(key, 10);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc(
      "Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored. Validates that the tag type stored within is String."
   )
   public JSNBTList getStringList(String key) {
      return this.getTagList(key, 8);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc(
      "Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored. Validates that the tag type stored within is Array (Integer)."
   )
   public JSNBTList getIntArrayList(String key) {
      return this.getTagList(key, 11);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc(
      "Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored. Validates that the tag type stored within is Double."
   )
   public JSNBTList getDoubleList(String key) {
      return this.getTagList(key, 6);
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The key of the sub-tag")
   @Accessor.Desc(
      "Gets the (JSNBTList) value of the sub-tag with the specified key, or a new empty NBT list if no such key is stored. Validates that the tag type stored within is Float."
   )
   public JSNBTList getFloatList(String key) {
      return this.getTagList(key, 5);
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
