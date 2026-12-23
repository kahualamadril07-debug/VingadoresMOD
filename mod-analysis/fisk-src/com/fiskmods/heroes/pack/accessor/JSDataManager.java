package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.DataVarInterp;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.AccessorType;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.base.Preconditions;
import com.google.gson.Gson;
import java.util.Collection;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

@Accessor
public enum JSDataManager {
   INSTANCE;

   private final Gson gson = new Gson();

   JSDataManager() {
   }

   private int[] parseIntArray(Object value) {
      Collection c = ((Map)this.gson.fromJson(this.gson.toJson(value), Map.class)).values();
      return c.stream().filter(Number.class::isInstance).mapToInt(Number::intValue).toArray();
   }

   private DataVar.DataResult setDataInternal(Entity entity, String key, Object value, boolean interpolated) {
      DataVar data = (DataVar)Preconditions.checkNotNull(DataVar.getDataFromName(key), String.format("Unknown data entry: '%s'", key));
      if (value instanceof Number) {
         if (data.ofType(Float.class)) {
            value = ((Number)value).floatValue();
         } else if (data.ofType(Integer.class)) {
            value = ((Number)value).intValue();
         } else if (data.ofType(Byte.class)) {
            value = ((Number)value).byteValue();
         } else if (data.ofType(Short.class)) {
            value = ((Number)value).shortValue();
         } else if (data.ofType(Long.class)) {
            value = ((Number)value).longValue();
         } else if (data.ofType(Double.class)) {
            value = ((Number)value).doubleValue();
         }
      } else if (value instanceof JSCoords && data.ofType(DimensionalCoords.class)) {
         value = ((JSCoords)value).coords;
      } else if (value == null) {
         Preconditions.checkArgument(
            !data.ofType(Number.class) && !data.ofType(Boolean.class),
            String.format("Illegal null value for primitive data variable %s!", data.getTypeClass(), data.delegate.name())
         );
      } else if (!data.ofType(value.getClass())) {
         throw new IllegalArgumentException(
            String.format("Illegal data type for value of data variable %s %s: %s", data.getTypeClass(), data.delegate.name(), value.getClass())
         );
      }

      if (interpolated && data instanceof DataVarInterp) {
         ((DataVarInterp)data).getPrevData().set(entity, value);
      }

      return data.set(entity, value);
   }

   @Accessor.ParamNames({"entity", "key", "value"})
   public void setData(JSEntity entity, String key, Object value) {
      this.setDataInternal(AccessorType.getEntity(entity), key, value, false);
   }

   @Accessor.ParamNames({"entity", "key", "value"})
   public void setDataWithNotify(JSEntity entity, String key, Object value) {
      Entity e = AccessorType.getEntity(entity);
      DataVar.DataResult res = this.setDataInternal(e, key, value, false);
      if (!e.field_70170_p.field_72995_K) {
         res.sync();
      }
   }

   @Accessor.Desc("Same as setData, but sets the data value in an interpolation-safe way.")
   @Accessor.ParamNames({"entity", "key", "value"})
   public void setInterpolatedData(JSEntity entity, String key, Object value) {
      this.setDataInternal(AccessorType.getEntity(entity), key, value, true);
   }

   @Accessor.ParamNames({"entity", "key", "ticksIncr", "ticksDecr", "incr", "decr"})
   public void incrementData(JSEntity entity, String key, float ticksIncr, float ticksDecr, boolean incr, boolean decr) {
      DataVar data = (DataVar)Preconditions.checkNotNull(DataVar.getDataFromName(key), String.format("Unknown data entry: '%s'", key));
      if (!data.ofType(Float.class)) {
         throw new IllegalArgumentException(String.format("Cannot increment non-float data variable '%s'", key));
      }

      SHHelper.incr(data, AccessorType.getEntity(entity), ticksIncr, ticksDecr, incr, decr);
   }

   @Accessor.ParamNames({"entity", "key", "ticks", "incr", "decr"})
   public void incrementData(JSEntity entity, String key, float ticks, boolean incr, boolean decr) {
      this.incrementData(entity, key, ticks, ticks, incr, decr);
   }

   @Accessor.ParamNames({"entity", "key", "ticksIncr", "ticksDecr", "condition"})
   public void incrementData(JSEntity entity, String key, float ticksIncr, float ticksDecr, boolean condition) {
      this.incrementData(entity, key, ticksIncr, ticksDecr, condition, !condition);
   }

   @Accessor.ParamNames({"entity", "key", "ticks", "condition"})
   public void incrementData(JSEntity entity, String key, float ticks, boolean condition) {
      this.incrementData(entity, key, ticks, ticks, condition);
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setByte(JSNBT nbt, String key, Number value) {
      nbt.tag.func_74774_a(key, value.byteValue());
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setShort(JSNBT nbt, String key, Number value) {
      nbt.tag.func_74777_a(key, value.shortValue());
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setInteger(JSNBT nbt, String key, Number value) {
      nbt.tag.func_74768_a(key, value.intValue());
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setLong(JSNBT nbt, String key, Number value) {
      nbt.tag.func_74772_a(key, value.longValue());
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setFloat(JSNBT nbt, String key, Number value) {
      nbt.tag.func_74776_a(key, value.floatValue());
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setDouble(JSNBT nbt, String key, Number value) {
      nbt.tag.func_74780_a(key, value.doubleValue());
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setString(JSNBT nbt, String key, String value) {
      nbt.tag.func_74778_a(key, value);
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setBoolean(JSNBT nbt, String key, boolean value) {
      nbt.tag.func_74757_a(key, value);
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setByteArray(JSNBT nbt, String key, Object value) {
      Collection c = ((Map)this.gson.fromJson(this.gson.toJson(value), Map.class)).values();
      Number[] in = c.stream().filter(Number.class::isInstance).toArray(Number[]::new);
      byte[] array = new byte[in.length];

      for (int i = 0; i < array.length; i++) {
         array[i] = in[i].byteValue();
      }

      nbt.tag.func_74773_a(key, array);
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setIntArray(JSNBT nbt, String key, Object value) {
      nbt.tag.func_74783_a(key, this.parseIntArray(value));
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setTagList(JSNBT nbt, String key, JSNBTList value) {
      nbt.tag.func_74782_a(key, value.list);
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void setCompoundTag(JSNBT nbt, String key, JSNBT value) {
      nbt.tag.func_74782_a(key, value.tag);
      nbt.updateRoot();
   }

   @Accessor.ParamNames({"nbt", "key", "value"})
   public void removeTag(JSNBT nbt, String key) {
      nbt.tag.func_82580_o(key);
      nbt.updateRoot();
   }

   public JSNBT newCompoundTag() {
      return JSNBT.wrap(new NBTTagCompound());
   }

   @Accessor.ParamNames("json")
   public JSNBT newCompoundTag(String json) {
      return JSNBT.wrap(SaveHelper.fromJson(json));
   }

   @Accessor.ParamNames({"list", "value"})
   public void appendTag(JSNBTList list, JSNBT value) {
      list.list.func_74742_a(value.tag);
   }

   @Accessor.ParamNames({"list", "value"})
   public void appendString(JSNBTList list, String value) {
      list.list.func_74742_a(new NBTTagString(value));
   }

   @Accessor.ParamNames({"list", "value"})
   public void appendFloat(JSNBTList list, Number value) {
      list.list.func_74742_a(new NBTTagFloat(value.floatValue()));
   }

   @Accessor.ParamNames({"list", "value"})
   public void appendDouble(JSNBTList list, Number value) {
      list.list.func_74742_a(new NBTTagDouble(value.doubleValue()));
   }

   @Accessor.ParamNames({"list", "value"})
   public void appendIntArray(JSNBTList list, Object value) {
      list.list.func_74742_a(new NBTTagIntArray(this.parseIntArray(value)));
   }

   @Accessor.ParamNames({"list", "index"})
   public void removeTag(JSNBTList list, int index) {
      list.list.func_74744_a(index);
   }

   public JSNBTList newTagList() {
      return JSNBTList.wrap(new NBTTagList());
   }

   @Accessor.ParamNames("json")
   public JSNBTList newTagList(String json) {
      return JSNBTList.wrap(SaveHelper.listFromJson(json));
   }

   @Accessor.ParamNames({"x", "y", "z", "dimension"})
   public JSCoords newCoords(int x, int y, int z, int dimension) {
      return JSCoords.wrap(new DimensionalCoords(x, y, z, dimension));
   }
}
