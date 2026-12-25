package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Port fiel de ModifierEntry (1.7.10) para NeoForge 1.21.1: entrada de modificador num poder (com propriedades).
 * Estrutura e metodos originais preservados (id/modifier/properties/get/toBytes/fromBytes);
 * despacho de som (getDispatcher) na fase 4 (cliente).
 */
public class ModifierEntry implements IDispatchTarget<ModifierEntry> {
   public final Modifier modifier;
   public final String id;
   private final Map<PowerProperty, PropertyGetter> properties = new HashMap<>();
   private Power power;
   private int index;

   public ModifierEntry(Modifier modifier, String id, Map<PowerProperty, Object> props) {
      this.modifier = modifier;
      this.id = id;
      Map<PowerProperty, Object> map = new HashMap<>(modifier.getProperties());
      map.putAll(props);

      for (Entry<PowerProperty, Object> e : map.entrySet()) {
         if (e.getValue() == null) {
            throw new IllegalStateException(String.format("Missing required field '%s' for Modifier '%s'", e.getKey().name, modifier.getName()));
         }

         PathJoiner key = new PathJoiner('.');
         this.properties.put(e.getKey(), e.getKey().createGetter(this, key.add(modifier.getName()).add(e.getKey().name), e.getValue()));
      }

      modifier.init(this);
   }

   void init(Power power, int index) {
      this.power = power;
      this.index = index;
   }

   public void toBytes(ByteBuf buf) {
      SaveHelper.writeUTF8String(buf, this.power.getName());
      buf.writeShort(this.getIndex());
   }

   public static ModifierEntry fromBytes(ByteBuf buf) {
      String powerName = SaveHelper.readUTF8String(buf);
      int index = buf.readShort() & 65535; // fiel: buf.readShort() & '\uffff'
      Power power = PowerRegistry.get(powerName);
      return power != null ? power.get(index) : null;
   }

   // fiel: serializacao NBT original
   public net.minecraft.nbt.CompoundTag writeToNBT(net.minecraft.nbt.CompoundTag nbt) {
      nbt.putString("Power", this.power.getName());
      nbt.putShort("Index", (short)this.index);
      return nbt;
   }

   public static ModifierEntry readFromNBT(net.minecraft.nbt.CompoundTag nbt) {
      Power power = PowerRegistry.get(nbt.getString("Power"));
      return power != null ? power.get(nbt.getShort("Index") & 65535) : null;
   }

   public <T> T get(PowerProperty<T> property) {
      return (T)this.properties.get(property).get(); // fiel: original sem null-check
   }

   public Power getPower() {
      return this.power;
   }

   public int getIndex() {
      return this.index;
   }

   public String getName() {
      return this.power.getName() + "/" + this.id;
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return this.get(PowerProperty.SOUND_EVENTS);
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.MODIFIER;
   }

   @Override
   public void dispatchToBytes(ByteBuf buf) {
      this.toBytes(buf);
   }

   @Override
   public String toString() {
      return this.getName();
   }
}
