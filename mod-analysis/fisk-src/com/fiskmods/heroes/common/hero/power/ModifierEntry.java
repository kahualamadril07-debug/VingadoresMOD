package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;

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
      ByteBufUtils.writeUTF8String(buf, this.power.getName());
      buf.writeShort(this.getIndex());
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74778_a("Power", this.power.getName());
      nbt.func_74777_a("Index", (short)this.index);
      return nbt;
   }

   public static ModifierEntry fromBytes(ByteBuf buf) {
      Power power = PowerRegistry.get(ByteBufUtils.readUTF8String(buf));
      int i = buf.readShort() & '\uffff';
      return power != null ? power.get(i) : null;
   }

   public static ModifierEntry readFromNBT(NBTTagCompound nbt) {
      Power power = PowerRegistry.get(nbt.func_74779_i("Power"));
      return power != null ? power.get(nbt.func_74765_d("Index") & 65535) : null;
   }

   public <T> T get(PowerProperty<T> property) {
      return (T)this.properties.get(property).get();
   }

   public Power getPower() {
      return this.power;
   }

   public int getIndex() {
      return this.index;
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
      return "ModifierEntry [modifier=" + this.modifier + ", id=" + this.id + ", properties=" + this.properties + ", power=" + this.power + "]";
   }
}
