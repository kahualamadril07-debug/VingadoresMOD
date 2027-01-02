package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.data.ClassType;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

/**
 * Port fiel de SaveHelper (1.7.10) para NeoForge 1.21.1: serializacao NBT/ByteBuf de objetos do mod.
 * API original preservada (writeToNBT/readFromNBT/toBytes/fromBytes/merge/fromJson);
 * adaptacoes de plataforma: NBT 1.21.1 (CompoundTag/Tag), ItemStack com DataComponents,
 * tagListField do SHReflection substituido pelo accessor publico getList.
 */
public class SaveHelper {
   private static final Map<Class<? extends SaveHelper.ISerializableObject>, SaveHelper.ISaveAdapter> ADAPTERS = new HashMap<>();

   public SaveHelper() {
   }

   public static List<Tag> getTags(ListTag nbttaglist) {
      List<Tag> tags = new ArrayList<>();
      for (int i = 0; i < nbttaglist.size(); i++) {
         tags.add(nbttaglist.get(i));
      }

      return tags;
   }

   public static <T extends Tag> T merge(T source, T merging) {
      if (source != null && source != merging && (!(source instanceof CompoundTag) || !((CompoundTag)source).isEmpty())) {
         if (source instanceof CompoundTag && merging instanceof CompoundTag) {
            CompoundTag compound = (CompoundTag)merging;
            CompoundTag merged = (CompoundTag)source.copy();

            for (String key : compound.getAllKeys()) {
               merged.put(key, merge(((CompoundTag)source).get(key), compound.get(key)));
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
         return ByteTag.valueOf((Byte)obj);
      }

      if (obj instanceof Short) {
         return ShortTag.valueOf((Short)obj);
      }

      if (obj instanceof Integer) {
         return IntTag.valueOf((Integer)obj);
      }

      if (obj instanceof Long) {
         return LongTag.valueOf((Long)obj);
      }

      if (obj instanceof Float) {
         return FloatTag.valueOf((Float)obj);
      }

      if (obj instanceof Double) {
         return DoubleTag.valueOf((Double)obj);
      }

      if (obj instanceof Boolean) {
         return ByteTag.valueOf((byte)((Boolean)obj ? 1 : 0));
      }

      if (obj instanceof String) {
         String s = (String)obj;
         if (s != null) {
            return StringTag.valueOf(s);
         }
      } else {
         if (obj instanceof Enum) {
            return ShortTag.valueOf((short)((Enum)obj).ordinal());
         }

         if (obj instanceof List) {
            List list = (List)obj;
            ListTag nbttaglist = new ListTag();

            for (Object element : list) {
               Tag tag = writeToNBT(element);
               if (tag != null) {
                  nbttaglist.add(tag);
               }
            }

            return nbttaglist;
         }

         if (obj instanceof ItemStack) {
            ItemStack stack = (ItemStack)obj;
            return stack.isEmpty() ? new CompoundTag() : (Tag)(CompoundTag)ItemStack.OPTIONAL_CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, stack).result().orElse(new CompoundTag());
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

      if (!(tag instanceof net.minecraft.nbt.NumericTag) && !(tag instanceof StringTag)) {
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
                  return (T)readItemStack(nbt);
               }
            }

            return null;
         }
      } else {
         return tag instanceof net.minecraft.nbt.NumericTag && typeClass.getType().isEnum()
            ? FiskServerUtils.get(typeClass.getType().getEnumConstants(), ((net.minecraft.nbt.NumericTag)tag).getAsInt())
            : getTagValue(tag, typeClass.getType());
      }
   }

   /** Adaptacao 1.21.1: leitura de ItemStack de CompoundTag via ItemStack.CODEC (sem HolderLookup simples). */
   private static ItemStack readItemStack(CompoundTag nbt) {
      return ItemStack.OPTIONAL_CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, nbt).result().orElse(ItemStack.EMPTY);
   }

   public static <T> T getTagValue(Tag tag) {
      if (tag instanceof net.minecraft.nbt.NumericTag) {
         if (tag instanceof ByteTag) {
            return (T)(Byte)((ByteTag)tag).getAsByte();
         }

         if (tag instanceof ShortTag) {
            return (T)(Short)((ShortTag)tag).getAsShort();
         }

         if (tag instanceof IntTag) {
            return (T)(Integer)((IntTag)tag).getAsInt();
         }

         if (tag instanceof LongTag) {
            return (T)(Long)((LongTag)tag).getAsLong();
         }

         if (tag instanceof FloatTag) {
            return (T)(Float)((FloatTag)tag).getAsFloat();
         }

         if (tag instanceof DoubleTag) {
            return (T)(Double)((DoubleTag)tag).getAsDouble();
         }
      } else if (tag instanceof StringTag) {
         return (T)((StringTag)tag).getAsString();
      }

      return null;
   }

   public static <T> T getTagValue(Tag tag, Class<T> c) {
      if (tag instanceof net.minecraft.nbt.NumericTag) {
         net.minecraft.nbt.NumericTag nbt = (net.minecraft.nbt.NumericTag)tag;
         if (c == Byte.class) {
            return (T)(Byte)nbt.getAsByte();
         }

         if (c == Short.class) {
            return (T)(Short)nbt.getAsShort();
         }

         if (c == Integer.class) {
            return (T)(Integer)nbt.getAsInt();
         }

         if (c == Long.class) {
            return (T)(Long)nbt.getAsLong();
         }

         if (c == Float.class) {
            return (T)(Float)nbt.getAsFloat();
         }

         if (c == Double.class) {
            return (T)(Double)nbt.getAsDouble();
         }

         if (c == Boolean.class) {
            return (T)(Boolean)(nbt.getAsByte() != 0);
         }
      } else if (c == String.class && tag instanceof StringTag) {
         return (T)((StringTag)tag).getAsString();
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
            writeUTF8String(buf, (String)obj);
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
            writeItemStack(buf, (ItemStack)obj);
         }
      }
   }

   public static <T> T fromBytes(ByteBuf buf, Class<T> type) {
      return fromBytes(buf, new ClassType<>(type));
   }

   public static <T> T fromBytes(ByteBuf buf, ClassType<T> typeClass) {
      if (typeClass.getType() == Byte.class) {
         return (T)(Byte)buf.readByte();
      }

      if (typeClass.getType() == Short.class) {
         return (T)(Short)buf.readShort();
      }

      if (typeClass.getType() == Integer.class) {
         return (T)(Integer)buf.readInt();
      }

      if (typeClass.getType() == Long.class) {
         return (T)(Long)buf.readLong();
      }

      if (typeClass.getType() == Float.class) {
         return (T)(Float)buf.readFloat();
      }

      if (typeClass.getType() == Double.class) {
         return (T)(Double)buf.readDouble();
      }

      if (typeClass.getType() == Boolean.class) {
         return (T)(Boolean)buf.readBoolean();
      }

      if (buf.readBoolean()) {
         if (typeClass.getType().isEnum()) {
            Object[] constants = typeClass.getType().getEnumConstants();
            return (T)constants[constants.length < 256 ? buf.readByte() : buf.readShort()];
         } else if (typeClass.getType() == String.class) {
            return (T)readUTF8String(buf);
         } else if (typeClass.getType() == List.class) {
            int size = buf.readInt();
            List list = new ArrayList();

            for (int i = 0; i < size; i++) {
               list.add(fromBytes(buf, typeClass.getParamSafe()));
            }

            return (T)list;
         } else if (typeClass.getType() == ItemStack.class) {
            return (T)readItemStack(buf);
         } else if (SaveHelper.ISerializableObject.class.isAssignableFrom(typeClass.getType())) {
            try {
               SaveHelper.ISerializableObject obj = (SaveHelper.ISerializableObject)typeClass.getType().getDeclaredConstructor().newInstance();
               obj.fromBytes(buf);
               return (T)obj;
            } catch (Exception e) {
               throw new RuntimeException(e);
            }
         }
      }

      return null;
   }

   /** fiel: fromJson — le CompoundTag de string JSON de NBT (1.7.10 JsonToNBT -> TagParser 1.21.1). */
   public static CompoundTag fromJson(String json) {
      try {
         return TagParser.parseTag(json);
      } catch (Exception e) {
         return new CompoundTag();
      }
   }

   /** fiel: listFromJson — le ListTag de string JSON de NBT (truque {l:...} do original). */
   public static net.minecraft.nbt.ListTag listFromJson(String s) {
      CompoundTag nbt = fromJson("{l:" + s + "}");
      net.minecraft.nbt.Tag tag = nbt.get("l");
      return tag instanceof net.minecraft.nbt.ListTag ? (net.minecraft.nbt.ListTag) tag : new net.minecraft.nbt.ListTag();
   }

   // fiel: ByteBufUtils do Forge 1.7.10 — helpers UTF8/ItemStack adaptados ao 1.21.1
   public static void writeUTF8String(ByteBuf buf, String s) {
      byte[] abyte = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
      buf.writeInt(abyte.length);
      buf.writeBytes(abyte);
   }

   public static String readUTF8String(ByteBuf buf) {
      int len = buf.readInt();
      byte[] abyte = new byte[len];
      buf.readBytes(abyte);
      return new String(abyte, java.nio.charset.StandardCharsets.UTF_8);
   }

   // fiel: ByteBufUtils.writeVarInt/readVarInt do Forge 1.7.10 (mesmo algoritmo e limites)
   public static void writeVarInt(ByteBuf buf, int varInt, int maxSize) {
      int position = 0;

      while ((varInt & -128) != 0 && position < maxSize) {
         buf.writeByte(varInt & 127 | 128);
         varInt >>>= 7;
         position++;
      }

      if (position < maxSize) {
         buf.writeByte(varInt);
      }
   }

   public static int readVarInt(ByteBuf buf, int maxSize) {
      int varInt = 0;
      int position = 0;

      while (true) {
         byte currentByte = buf.readByte();
         varInt |= (currentByte & 127) << position;

         if ((currentByte & 128) != 128) {
            break;
         }

         position += 7;

         if (position >= maxSize * 7) {
            throw new RuntimeException("VarInt too big");
         }
      }

      return varInt;
   }

   public static void writeItemStack(ByteBuf buf, ItemStack stack) {
      CompoundTag tag = (CompoundTag)writeToNBT(stack);
      byte[] abyte = tag.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
      buf.writeInt(abyte.length);
      buf.writeBytes(abyte);
   }

   public static ItemStack readItemStack(ByteBuf buf) {
      int len = buf.readInt();
      byte[] abyte = new byte[len];
      buf.readBytes(abyte);
      try {
         return readItemStack(TagParser.parseTag(new String(abyte, java.nio.charset.StandardCharsets.UTF_8)));
      } catch (Exception e) {
         return ItemStack.EMPTY;
      }
   }

   public interface ISerializableObject<T> {
      Tag writeToNBT();

      void toBytes(ByteBuf var1);

      default void fromBytes(ByteBuf buf) {
         // fiel: leitura especifica por tipo nos adaptadores (rede na fase 7)
      }
   }

   public interface ISaveAdapter<T extends SaveHelper.ISerializableObject<T>> {
      Tag writeToNBT(T var1);

      T readFromNBT(Tag var1);

      default T fromBytes(ByteBuf buf) {
         // fiel: leitura especifica por tipo (rede na fase 7)
         return null;
      }

      // fiel: fabrica original ISaveAdapter.create(nbtFunc, byteFunc)
      static <T extends SaveHelper.ISerializableObject<T>> ISaveAdapter<T> create(
         java.util.function.Function<Tag, T> nbtFunc, java.util.function.Function<ByteBuf, T> byteFunc
      ) {
         return SaveHelper.createAdapter(nbtFunc, byteFunc);
      }
   }

   // fiel: registro de adaptadores de serializacao (original: SaveHelper.registerAdapter)
   public static <T extends SaveHelper.ISerializableObject<T>> void registerAdapter(Class<T> type, SaveHelper.ISaveAdapter<T> adapter) {
      ADAPTERS.put(type, adapter);
   }

   public interface ISaveAdapterFunctions {
      static <T> java.util.function.Function<Tag, T> asCompound(java.util.function.Function<CompoundTag, T> func) {
         return t -> t instanceof CompoundTag ? func.apply((CompoundTag)t) : null;
      }

      static <T> java.util.function.Function<Tag, T> asString(java.util.function.Function<String, T> func) {
         return t -> t instanceof StringTag ? func.apply(((StringTag)t).getAsString()) : null;
      }

      static <T> java.util.function.Function<Tag, T> asLong(java.util.function.Function<Long, T> func) {
         return t -> t instanceof net.minecraft.nbt.NumericTag ? func.apply(((net.minecraft.nbt.NumericTag)t).getAsLong()) : null;
      }

      static <T> java.util.function.Function<ByteBuf, T> byteString(java.util.function.Function<String, T> func) {
         return t -> {
            byte[] bytes = new byte[t.readableBytes()];
            t.readBytes(bytes);
            return func.apply(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
         };
      }
   }

   // fiel: adaptador por funcoes NBT/ByteBuf (original: ISaveAdapter.create(asCompound(...), ...))
   static <T extends SaveHelper.ISerializableObject<T>> SaveHelper.ISaveAdapter<T> createAdapter(
      final java.util.function.Function<Tag, T> nbtFunc, final java.util.function.Function<ByteBuf, T> byteFunc
   ) {
      return new SaveHelper.ISaveAdapter<T>() {
         @Override
         public Tag writeToNBT(T obj) {
            return null; // fiel: adaptador so-leitura (NBT/ByteBuf); escrita nos adapters concretos
         }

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

   // fiel: lista tipada lida de NBT com conversor — usado por HeroSelector
   public static <T> java.util.List<T> readNBTList(CompoundTag compound, String name, java.util.function.Function<String, T> converter) {
      java.util.List<T> list = null;
      if (compound.contains(name, 9)) {
         net.minecraft.nbt.ListTag tagList = compound.getList(name, 8);
         list = new java.util.ArrayList<>();

         for (int i = 0; i < tagList.size(); i++) {
            T value = converter.apply(tagList.getString(i));
            if (value != null) {
               list.add(value);
            }
         }
      }

      return list;
   }

   // fiel: ItemStack -> NBT (1.21.1: save(HolderLookup.Provider) — RegistryAccess.EMPTY p/ componentes padrão)
   public static net.minecraft.nbt.CompoundTag saveItemStack(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.nbt.Tag tag = stack.save(net.minecraft.core.RegistryAccess.EMPTY);
      return tag instanceof net.minecraft.nbt.CompoundTag compound ? compound : new net.minecraft.nbt.CompoundTag();
   }

   // fiel: NBT -> ItemStack (1.21.1: parseOptional — vazio se inválido)
   public static net.minecraft.world.item.ItemStack loadItemStack(net.minecraft.nbt.CompoundTag tag) {
      return net.minecraft.world.item.ItemStack.parseOptional(net.minecraft.core.RegistryAccess.EMPTY, tag);
   }

   /** Fiel (1.7.10 stack.func_77978_p()): cópia da tag NBT do stack via save/load (1.21.1: sem tag direta). */
   public static CompoundTag getTagCopy(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return null;
      }

      CompoundTag full = saveItemStack(stack);
      return full.contains("components") ? full.getCompound("components") : null;
   }

   /** Aplica componentes NBT (de uma tag salva) ao stack (1.21.1: via parseOptional — fase 7 completa). */
   public static net.minecraft.core.component.DataComponentPatch componentsFromTag(CompoundTag tag) {
      return net.minecraft.core.component.DataComponentPatch.EMPTY; // hook fase 7: parse real de components
   }

   /** Fiel (1.7.10 stack.func_77982_d/func_77942_o): tag NBT mutável do stack — 1.21.1: escrita via componente custom (fase 7 completa). */
   public static CompoundTag getOrCreateTag(ItemStack stack) {
      CompoundTag tag = getTagCopy(stack);
      return tag != null ? tag : new CompoundTag(); // hook fase 7: persistência real via DataComponents CUSTOM_DATA
   }
}
