package com.fiskmods.heroes.util;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.data.ClassType;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.nbt.NBTBase.NBTPrimitive;

public class SaveHelper {
   private static final Map<Class<? extends SaveHelper.ISerializableObject>, SaveHelper.ISaveAdapter> ADAPTERS = new HashMap<>();

   public SaveHelper() {
   }

   public static List<NBTBase> getTags(NBTTagList nbttaglist) {
      return SHReflection.tagListField.get(nbttaglist);
   }

   public static <T extends NBTBase> T merge(T source, T merging) {
      if (source != null && source != merging && (!(source instanceof NBTTagCompound) || !((NBTTagCompound)source).func_82582_d())) {
         if (source instanceof NBTTagCompound && merging instanceof NBTTagCompound) {
            NBTTagCompound compound = (NBTTagCompound)merging;
            NBTTagCompound merged = (NBTTagCompound)source.func_74737_b();

            for (String key : compound.func_150296_c()) {
               merged.func_74782_a(key, merge(((NBTTagCompound)source).func_74781_a(key), compound.func_74781_a(key)));
            }

            return (T)merged;
         } else {
            return (T)merging.func_74737_b();
         }
      } else {
         return merging;
      }
   }

   public static NBTBase writeToNBT(Object obj) {
      if (obj instanceof SaveHelper.ISerializableObject) {
         return ((SaveHelper.ISerializableObject)obj).writeToNBT();
      }

      if (obj instanceof Byte) {
         return new NBTTagByte((Byte)obj);
      }

      if (obj instanceof Short) {
         return new NBTTagShort((Short)obj);
      }

      if (obj instanceof Integer) {
         return new NBTTagInt((Integer)obj);
      }

      if (obj instanceof Long) {
         return new NBTTagLong((Long)obj);
      }

      if (obj instanceof Float) {
         return new NBTTagFloat((Float)obj);
      }

      if (obj instanceof Double) {
         return new NBTTagDouble((Double)obj);
      }

      if (obj instanceof Boolean) {
         return new NBTTagByte((byte)((Boolean)obj ? 1 : 0));
      }

      if (obj instanceof String) {
         String s = (String)obj;
         if (s != null) {
            return new NBTTagString(s);
         }
      } else {
         if (obj instanceof Enum) {
            return new NBTTagShort((short)((Enum)obj).ordinal());
         }

         if (obj instanceof List) {
            List list = (List)obj;
            NBTTagList nbttaglist = new NBTTagList();

            for (Object element : list) {
               NBTBase tag = writeToNBT(element);
               if (tag != null) {
                  nbttaglist.func_74742_a(tag);
               }
            }

            return nbttaglist;
         }

         if (obj instanceof ItemStack) {
            return ((ItemStack)obj).func_77955_b(new NBTTagCompound());
         }
      }

      return null;
   }

   public static <T> T readFromNBT(NBTBase tag, Class<T> type) {
      return readFromNBT(tag, new ClassType<>(type));
   }

   public static <T> T readFromNBT(NBTBase tag, ClassType<T> typeClass) {
      if (SaveHelper.ISerializableObject.class.isAssignableFrom(typeClass.getType())) {
         return (T)(ADAPTERS.containsKey(typeClass.getType()) ? ADAPTERS.get(typeClass.getType()).readFromNBT(tag) : null);
      }

      if (!(tag instanceof NBTPrimitive) && !(tag instanceof NBTTagString)) {
         if (typeClass.getType() == List.class && tag instanceof NBTTagList) {
            List<NBTBase> tags = getTags((NBTTagList)tag);
            List list = new ArrayList();

            for (NBTBase tag2 : tags) {
               Object entry = readFromNBT(tag2, typeClass.getParamSafe());
               if (entry != null) {
                  list.add(entry);
               }
            }

            return (T)list;
         } else {
            if (tag instanceof NBTTagCompound) {
               NBTTagCompound nbt = (NBTTagCompound)tag;
               if (typeClass.getType() == ItemStack.class) {
                  return (T)ItemStack.func_77949_a(nbt);
               }
            }

            return null;
         }
      } else {
         return tag instanceof NBTPrimitive && typeClass.getType().isEnum()
            ? FiskServerUtils.get(typeClass.getType().getEnumConstants(), ((NBTPrimitive)tag).func_150287_d())
            : getTagValue(tag, typeClass.getType());
      }
   }

   public static <T> T getTagValue(NBTBase tag) {
      if (tag instanceof NBTPrimitive) {
         NBTPrimitive nbt = (NBTPrimitive)tag;
         if (tag instanceof NBTTagByte) {
            return (T)nbt.func_150290_f();
         }

         if (tag instanceof NBTTagShort) {
            return (T)nbt.func_150289_e();
         }

         if (tag instanceof NBTTagInt) {
            return (T)nbt.func_150287_d();
         }

         if (tag instanceof NBTTagLong) {
            return (T)nbt.func_150291_c();
         }

         if (tag instanceof NBTTagFloat) {
            return (T)nbt.func_150288_h();
         }

         if (tag instanceof NBTTagDouble) {
            return (T)nbt.func_150286_g();
         }
      } else if (tag instanceof NBTTagString) {
         return (T)((NBTTagString)tag).func_150285_a_();
      }

      return null;
   }

   public static <T> T getTagValue(NBTBase tag, Class<T> c) {
      if (tag instanceof NBTPrimitive) {
         NBTPrimitive nbt = (NBTPrimitive)tag;
         if (c == Byte.class) {
            return (T)nbt.func_150290_f();
         }

         if (c == Short.class) {
            return (T)nbt.func_150289_e();
         }

         if (c == Integer.class) {
            return (T)nbt.func_150287_d();
         }

         if (c == Long.class) {
            return (T)nbt.func_150291_c();
         }

         if (c == Float.class) {
            return (T)nbt.func_150288_h();
         }

         if (c == Double.class) {
            return (T)nbt.func_150286_g();
         }

         if (c == Boolean.class) {
            return (T)nbt.func_150290_f() != 0;
         }
      } else if (c == String.class && tag instanceof NBTTagString) {
         return (T)((NBTTagString)tag).func_150285_a_();
      }

      return null;
   }

   public static void toBytes(ByteBuf buf, Object obj) {
      if (obj instanceof Byte) {
         buf.writeByte((Byte)obj);
      } else if (obj instanceof Short) {
         buf.writeShort((Short)obj);
      } else if (obj instanceof Integer) {
         buf.writeInt((Integer)obj);
      } else if (obj instanceof Long) {
         buf.writeLong((Long)obj);
      } else if (obj instanceof Float) {
         buf.writeFloat((Float)obj);
      } else if (obj instanceof Double) {
         buf.writeDouble((Double)obj);
      } else if (obj instanceof Boolean) {
         buf.writeBoolean((Boolean)obj);
      } else {
         buf.writeBoolean(obj != null);
         if (obj instanceof SaveHelper.ISerializableObject) {
            ((SaveHelper.ISerializableObject)obj).toBytes(buf);
         } else if (obj instanceof String) {
            ByteBufUtils.writeUTF8String(buf, (String)obj);
         } else if (obj instanceof Enum) {
            if (obj.getClass().getEnumConstants().length < 256) {
               buf.writeByte(((Enum)obj).ordinal());
            } else {
               buf.writeShort(((Enum)obj).ordinal());
            }
         } else if (obj instanceof List) {
            List list = (List)obj;
            buf.writeInt(list.size());

            for (Object element : list) {
               toBytes(buf, element);
            }
         } else if (obj instanceof ItemStack) {
            ByteBufUtils.writeItemStack(buf, (ItemStack)obj);
         }
      }
   }

   public static <T> T fromBytes(ByteBuf buf, Class<T> type) {
      return fromBytes(buf, new ClassType<>(type));
   }

   public static <T> T fromBytes(ByteBuf buf, ClassType<T> typeClass) {
      if (typeClass.getType() == Byte.class) {
         return (T)buf.readByte();
      }

      if (typeClass.getType() == Short.class) {
         return (T)buf.readShort();
      }

      if (typeClass.getType() == Integer.class) {
         return (T)buf.readInt();
      }

      if (typeClass.getType() == Long.class) {
         return (T)buf.readLong();
      }

      if (typeClass.getType() == Float.class) {
         return (T)buf.readFloat();
      }

      if (typeClass.getType() == Double.class) {
         return (T)buf.readDouble();
      }

      if (typeClass.getType() == Boolean.class) {
         return (T)buf.readBoolean();
      }

      if (buf.readBoolean()) {
         if (SaveHelper.ISerializableObject.class.isAssignableFrom(typeClass.getType())) {
            if (ADAPTERS.containsKey(typeClass.getType())) {
               return (T)ADAPTERS.get(typeClass.getType()).fromBytes(buf);
            }
         } else {
            if (typeClass.getType() == String.class) {
               return (T)ByteBufUtils.readUTF8String(buf);
            }

            if (typeClass.getType().isEnum()) {
               T[] enums = typeClass.getType().getEnumConstants();
               return FiskServerUtils.get(enums, enums.length < 256 ? buf.readByte() & 0xFF : buf.readShort());
            }

            if (typeClass.getType() == List.class) {
               List list = new ArrayList();
               int size = buf.readInt();

               for (int i = 0; i < size; i++) {
                  Object entry = fromBytes(buf, typeClass.getParamSafe());
                  if (entry != null) {
                     list.add(entry);
                  }
               }

               return (T)list;
            }

            if (typeClass.getType() == ItemStack.class) {
               return (T)ByteBufUtils.readItemStack(buf);
            }
         }
      }

      return null;
   }

   public static <T> List<T> readNBTList(NBTTagCompound compound, String name, Function<String, T> getter) {
      List<T> list = null;
      if (compound.func_150297_b(name, 9)) {
         NBTTagList tagList = compound.func_150295_c(name, 8);
         list = new ArrayList<>();

         for (int i = 0; i < tagList.func_74745_c(); i++) {
            T entry = getter.apply(tagList.func_150307_f(i));
            if (entry != null) {
               list.add(entry);
            }
         }
      }

      return list;
   }

   public static NBTTagCompound fromJson(String s) {
      try {
         NBTBase tag = JsonToNBT.func_150315_a(s);
         if (tag instanceof NBTTagCompound) {
            return (NBTTagCompound)tag;
         }
      } catch (NBTException e) {
         e.printStackTrace();
      }

      return new NBTTagCompound();
   }

   public static NBTTagList listFromJson(String s) {
      NBTTagCompound nbt = fromJson("{l:" + s + "}");
      NBTBase tag = nbt.func_74781_a("l");
      return tag instanceof NBTTagList ? (NBTTagList)tag : new NBTTagList();
   }

   public static <T extends SaveHelper.ISerializableObject<T>> void registerAdapter(Class<? extends T> c, SaveHelper.ISaveAdapter<T> adapter) {
      ADAPTERS.put(c, adapter);
   }

   public interface ISaveAdapter<T extends SaveHelper.ISerializableObject<T>> {
      T readFromNBT(NBTBase var1);

      T fromBytes(ByteBuf var1);

      static <T> Function<NBTBase, T> asCompound(Function<NBTTagCompound, T> func) {
         return t -> t instanceof NBTTagCompound ? func.apply((NBTTagCompound)t) : null;
      }

      static <T> Function<NBTBase, T> asString(Function<String, T> func) {
         return t -> t instanceof NBTTagString ? func.apply(((NBTTagString)t).func_150285_a_()) : null;
      }

      static <T> Function<NBTBase, T> asLong(Function<Long, T> func) {
         return t -> t instanceof NBTPrimitive ? func.apply(((NBTPrimitive)t).func_150291_c()) : null;
      }

      static <T> Function<ByteBuf, T> byteString(Function<String, T> func) {
         return t -> func.apply(ByteBufUtils.readUTF8String(t));
      }

      static <T extends SaveHelper.ISerializableObject<T>> SaveHelper.ISaveAdapter<T> create(
         final Function<NBTBase, T> nbtFunc, final Function<ByteBuf, T> byteFunc
      ) {
         return new SaveHelper.ISaveAdapter<T>() {
            @Override
            public T readFromNBT(NBTBase tag) {
               return nbtFunc.apply(tag);
            }

            @Override
            public T fromBytes(ByteBuf buf) {
               return byteFunc.apply(buf);
            }
         };
      }
   }

   public interface ISerializableObject<T extends SaveHelper.ISerializableObject<T>> {
      NBTBase writeToNBT();

      void toBytes(ByteBuf var1);
   }
}
