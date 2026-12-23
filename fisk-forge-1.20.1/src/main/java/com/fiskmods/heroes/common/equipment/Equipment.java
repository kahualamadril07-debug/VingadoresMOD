package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;
import com.fiskmods.heroes.common.spell.Spell;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;

public class Equipment implements IPowerProperty<Equipment>, IDispatchTarget<Spell> {
   public final EquipmentType equipmentType;
   public final EquipmentSet equipmentSet;
   private SoundDispatcher soundDispatcher = SoundDispatcher.EMPTY;
   private int maxCooldown;
   private int maxUses;
   public int cooldown;
   public int prevCooldown;
   public int usesRemaining;
   private Rule<Float>[] rules = new Rule[2];
   int id;

   private Equipment(EquipmentType type, EquipmentSet set, int maxUses, int maxCooldown) {
      this.equipmentType = type;
      this.equipmentSet = set;
      this.maxCooldown = maxCooldown;
      this.maxUses = this.usesRemaining = maxUses;
   }

   public Equipment(EquipmentType type, EquipmentSet set) {
      this(type, set, type.maxUses, type.maxCooldown);
   }

   public Equipment init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.rules[0] = getter.apply(key.add("cooldown"));
      this.rules[1] = getter.apply(key.add("uses"));
      return this;
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return this.soundDispatcher;
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.EQUIPMENT;
   }

   @Override
   public void dispatchToBytes(ByteBuf buf) {
      this.toBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      if (this.equipmentSet != null && this.equipmentSet.getModifierEntry() != null) {
         buf.writeBoolean(true);
         this.equipmentSet.getModifierEntry().toBytes(buf);
         buf.writeByte(this.id & 0xFF);
      } else {
         buf.writeBoolean(false);
      }
   }

   public static Equipment fromBytes(ByteBuf buf) {
      if (buf.readBoolean()) {
         ModifierEntry e = ModifierEntry.fromBytes(buf);
         int id = buf.readByte() & 255;
         EquipmentSet set;
         if (e != null && (set = e.get(PowerProperty.EQUIPMENT)) != null) {
            return set.get(id);
         }
      }

      return null;
   }

   public void onUpdate() {
      this.prevCooldown = this.cooldown;
      if (this.cooldown > 0) {
         int uses = this.getMaxUses();
         if (this.usesRemaining < uses && --this.cooldown == 0 && ++this.usesRemaining < uses) {
            this.cooldown = this.getMaxCooldown();
         }
      }
   }

   public void triggerCooldown() {
      this.usesRemaining--;
      if (this.cooldown == 0) {
         this.cooldown = this.getMaxCooldown();
      }
   }

   public void doUseAnimation(Player player) {
      player.swingItem();
   }

   public void onUsed(LivingEntity entity) {
      if (!entity.worldObj.isRemote && this.projectileFactory() != null) {
         Entity e = this.projectileFactory().apply(entity);
         if (e != null) {
            entity.worldObj.spawnEntityInWorld(e);
         }
      }
   }

   public Function<LivingEntity, Entity> projectileFactory() {
      return null;
   }

   public int getMaxCooldown() {
      return this.maxCooldown > 0 ? Math.round(this.maxCooldown * this.rules[0].get()) : 0;
   }

   public int getMaxUses() {
      return Math.max(Math.round(this.maxUses * this.rules[1].get()), 1);
   }

   @SideOnly(Side.CLIENT)
   public float getRenderCooldown() {
      return SHRenderHelper.interpolate(this.cooldown, this.prevCooldown) / this.getMaxCooldown();
   }

   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("cooldown") && next == JsonToken.NUMBER) {
         this.maxCooldown = (int)in.nextDouble();
      } else if (name.equals("uses") && next == JsonToken.NUMBER) {
         this.maxUses = this.usesRemaining = (int)in.nextDouble();
      } else if (name.equals("soundEvents")) {
         this.soundDispatcher = SoundDispatcher.read(in);
      } else {
         in.skipValue();
      }
   }

   public static Equipment get(LivingEntity entity, Hero hero) {
      return EquipmentSet.get(entity, hero).getActive(entity);
   }
}
