package com.fiskmods.heroes.util;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.data.ClassType;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.TagParser;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.NumericTag;

public class SaveHelper {
   private static final Map<Class<? extends SaveHelper.ISerializableObject>, SaveHelper.ISaveAdapter> ADAPTERS = new HashMap<>();

   public SaveHelper() {
   }

   public static List<Tag> getTags(ListTag nbttaglist) {
      return SHReflection.tagListField.get(nbttaglist);
   }

   public static <T extends Tag> T merge(T source, T merging) {
      if (source != null && source != merging && (!(source instanceof CompoundTag) || !((CompoundTag)source).hasNoTags())) {
         if (source instanceof CompoundTag && merging instanceof CompoundTag) {
            CompoundTag compound = (CompoundTag)merging;
            CompoundTag merged = (CompoundTag)source.copy();

            for (String key : compound.getKeySet()) {
               merged.setTag(key, merge(((CompoundTag)source).getTag(key), compound.getTag(key)));
            }

            return (T)merged;
         } else {
            return (T)merging.copy();
         }
      } else {
         return merging;
      }
   }

   public static Tag writeToNBT(Object obj) {
      if (obj instanceof SaveHelper.ISerializableObject) {
         return ((SaveHelper.ISerializableObject)obj).writeToNBT();
      }

      if (obj instanceof Byte) {
         return new ByteTag((Byte)obj);
      }

      if (obj instanceof Short) {
         return new ShortTag((Short)obj);
      }

      if (obj instanceof Integer) {
         return new IntTag((Integer)obj);
      }

      if (obj instanceof Long) {
         return new LongTag((Long)obj);
      }

      if (obj instanceof Float) {
         return new FloatTag((Float)obj);
      }

      if (obj instanceof Double) {
         return new DoubleTag((Double)obj);
      }

      if (obj instanceof Boolean) {
         return new ByteTag((byte)((Boolean)obj ? 1 : 0));
      }

      if (obj instanceof String) {
         String s = (String)obj;
         if (s != null) {
            return new StringTag(s);
         }
      } else {
         if (obj instanceof Enum) {
            return new ShortTag((short)((Enum)obj).ordinal());
         }

         if (obj instanceof List) {
            List list = (List)obj;
            ListTag nbttaglist = new ListTag();

            for (Object element : list) {
               Tag tag = writeToNBT(element);
               if (tag != null) {
                  nbttaglist.appendTag(tag);
               }
            }

            return nbttaglist;
         }

         if (obj instanceof ItemStack) {
            return ((ItemStack)obj).writeToNBT(new CompoundTag());
         }
      }

      return null;
   }

   public static <T> T readFromNBT(Tag tag, Class<T> type) {
      return readFromNBT(tag, new ClassType<>(type));
   }

   public static <T> T readFromNBT(Tag tag, ClassType<T> typeClass) {
      if (SaveHelper.ISerializableObject.class.isAssignableFrom(typeClass.getType())) {
         return (T)(ADAPTERS.containsKey(typeClass.getType()) ? ADAPTERS.get(typeClass.getType()).readFromNBT(tag) : null);
      }

      if (!(tag instanceof NumericTag) && !(tag instanceof StringTag)) {
         if (typeClass.getType() == List.class && tag instanceof ListTag) {
            List<Tag> tags = getTags((ListTag)tag);
            List list = new ArrayList();

            for (Tag tag2 : tags) {
               Object entry = readFromNBT(tag2, typeClass.getParamSafe());
               if (entry != null) {
                  list.add(entry);
               }
            }

            return (T)list;
         } else {
            if (tag instanceof CompoundTag) {
               CompoundTag nbt = (CompoundTag)tag;
               if (typeClass.getType() == ItemStack.class) {
                  return (T)ItemStack.loadItemStackFromNBT(nbt);
               }
            }

            return null;
         }
      } else {
         return tag instanceof NumericTag && typeClass.getType().isEnum()
            ? FiskServerUtils.get(typeClass.getType().getEnumConstants(), ((NumericTag)tag).getInt())
            : getTagValue(tag, typeClass.getType());
      }
   }

   public static <T> T getTagValue(Tag tag) {
      if (tag instanceof NumericTag) {
         NumericTag nbt = (NumericTag)tag;
         if (tag instanceof ByteTag) {
            return (T)nbt.getByte();
         }

         if (tag instanceof ShortTag) {
            return (T)nbt.getShort();
         }

         if (tag instanceof IntTag) {
            return (T)nbt.getInt();
         }

         if (tag instanceof LongTag) {
            return (T)nbt.getLong();
         }

         if (tag instanceof FloatTag) {
            return (T)nbt.getFloat();
         }

         if (tag instanceof DoubleTag) {
            return (T)nbt.getDouble();
         }
      } else if (tag instanceof StringTag) {
         return (T)((StringTag)tag).getString();
      }

      return null;
   }

   public static <T> T getTagValue(Tag tag, Class<T> c) {
      if (tag instanceof NumericTag) {
         NumericTag nbt = (NumericTag)tag;
         if (c == Byte.class) {
            return (T)nbt.getByte();
         }

         if (c == Short.class) {
            return (T)nbt.getShort();
         }

         if (c == Integer.class) {
            return (T)nbt.getInt();
         }

         if (c == Long.class) {
            return (T)nbt.getLong();
         }

         if (c == Float.class) {
            return (T)nbt.getFloat();
         }

         if (c == Double.class) {
            return (T)nbt.getDouble();
         }

         if (c == Boolean.class) {
            return (T)nbt.getByte() != 0;
         }
      } else if (c == String.class && tag instanceof StringTag) {
         return (T)((StringTag)tag).getString();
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

   public static <T> List<T> readNBTList(CompoundTag compound, String name, Function<String, T> getter) {
      List<T> list = null;
      if (compound.hasKey(name, 9)) {
         ListTag tagList = compound.getTagList(name, 8);
         list = new ArrayList<>();

         for (int i = 0; i < tagList.tagCount(); i++) {
            T entry = getter.apply(tagList.getStringTagAt(i));
            if (entry != null) {
               list.add(entry);
            }
         }
      }

      return list;
   }

   public static CompoundTag fromJson(String s) {
      try {
         Tag tag = JsonToNBT.func_150315_a(s);
         if (tag instanceof CompoundTag) {
            return (CompoundTag)tag;
         }
      } catch (NBTException e) {
         e.printStackTrace();
      }

      return new CompoundTag();
   }

   public static ListTag listFromJson(String s) {
      CompoundTag nbt = fromJson("{l:" + s + "}");
      Tag tag = nbt.getTag("l");
      return tag instanceof ListTag ? (ListTag)tag : new ListTag();
   }

   public static <T extends SaveHelper.ISerializableObject<T>> void registerAdapter(Class<? extends T> c, SaveHelper.ISaveAdapter<T> adapter) {
      ADAPTERS.put(c, adapter);
   }

   public interface ISaveAdapter<T extends SaveHelper.ISerializableObject<T>> {
      T readFromNBT(Tag var1);

      T fromBytes(ByteBuf var1);

      static <T> Function<Tag, T> asCompound(Function<CompoundTag, T> func) {
         return t -> t instanceof CompoundTag ? func.apply((CompoundTag)t) : null;
      }

      static <T> Function<Tag, T> asString(Function<String, T> func) {
         return t -> t instanceof StringTag ? func.apply(((StringTag)t).getString()) : null;
      }

      static <T> Function<Tag, T> asLong(Function<Long, T> func) {
         return t -> t instanceof NumericTag ? func.apply(((NumericTag)t).getLong()) : null;
      }

      static <T> Function<ByteBuf, T> byteString(Function<String, T> func) {
         return t -> func.apply(ByteBufUtils.readUTF8String(t));
      }

      static <T extends SaveHelper.ISerializableObject<T>> SaveHelper.ISaveAdapter<T> create(
         final Function<Tag, T> nbtFunc, final Function<ByteBuf, T> byteFunc
      ) {
         return new SaveHelper.ISaveAdapter<T>() {
            @Override
            public T readFromNBT(Tag tag) {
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
      Tag writeToNBT();

      void toBytes(ByteBuf var1);
   }
}
