package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;
import com.fiskmods.heroes.common.interaction.Interaction;
import com.fiskmods.heroes.common.network.MessageTriggerSpell;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

public class Spell implements IPowerProperty<Spell>, IDispatchTarget<Spell> {
   public final SpellType spellType;
   public final SpellSet spellSet;
   private KeySequence sequence;
   private SoundDispatcher soundDispatcher = SoundDispatcher.EMPTY;
   private int maxCooldown;
   public int cooldown;
   public int prevCooldown;
   private Rule<Float> cooldownRule;
   int id;

   private Spell(SpellType type, SpellSet set, KeySequence sequence, int maxCooldown) {
      this.spellType = type;
      this.spellSet = set;
      this.sequence = sequence;
      this.maxCooldown = maxCooldown;
   }

   public Spell(SpellType type, SpellSet set) {
      this(type, set, type.keySequence, type.maxCooldown);
   }

   public Spell init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.cooldownRule = getter.apply(key.add("cooldown"));
      return this;
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return this.soundDispatcher;
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.SPELL;
   }

   @Override
   public void dispatchToBytes(ByteBuf buf) {
      this.toBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      if (this.spellSet != null && this.spellSet.getModifierEntry() != null) {
         buf.writeBoolean(true);
         this.spellSet.getModifierEntry().toBytes(buf);
         buf.writeByte(this.id & 0xFF);
      } else {
         buf.writeBoolean(false);
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      if (this.spellSet != null && this.spellSet.getModifierEntry() != null) {
         this.spellSet.getModifierEntry().writeToNBT(nbt);
         nbt.func_74774_a("Id", (byte)(this.id & 0xFF));
      }

      return nbt;
   }

   public static Spell fromBytes(ByteBuf buf) {
      if (buf.readBoolean()) {
         ModifierEntry e = ModifierEntry.fromBytes(buf);
         int id = buf.readByte() & 255;
         SpellSet set;
         if (e != null && (set = e.get(PowerProperty.SPELLS)) != null) {
            return set.get(id);
         }
      }

      return null;
   }

   public static Spell readFromNBT(NBTTagCompound nbt) {
      ModifierEntry e = ModifierEntry.readFromNBT(nbt);
      SpellSet set;
      return e != null && (set = e.get(PowerProperty.SPELLS)) != null ? set.get(nbt.func_74771_c("Id") & 255) : null;
   }

   public void onUpdate() {
      this.prevCooldown = this.cooldown;
      if (this.cooldown > 0) {
         this.cooldown--;
      }
   }

   public void trigger(EntityPlayer player) {
      if (!player.field_70170_p.field_72995_K) {
         TargetPoint target = this.getTargetPoint(player);
         if (target == null) {
            SHNetworkManager.wrapper.sendToDimension(new MessageTriggerSpell(player, this), player.field_71093_bK);
         } else if (target.range > 0.0) {
            SHNetworkManager.wrapper.sendToAllAround(new MessageTriggerSpell(player, this), target);
         } else if (player instanceof EntityPlayerMP) {
            SHNetworkManager.wrapper.sendTo(new MessageTriggerSpell(player, this), (EntityPlayerMP)player);
         }
      } else if (this.cooldown == 0) {
         SHNetworkManager.wrapper.sendToServer(new MessageTriggerSpell(player, this));
      }
   }

   public void triggerCooldown() {
      this.cooldown = this.getMaxCooldown();
   }

   public boolean canTrigger(EntityLivingBase caster) {
      return true;
   }

   public void onTrigger(EntityLivingBase caster) {
   }

   public boolean shouldSync(EntityLivingBase caster) {
      TargetPoint target = this.getTargetPoint(caster);
      return target == null || target.range > 0.0;
   }

   public TargetPoint getTargetPoint(EntityLivingBase caster) {
      return Interaction.TARGET_NONE;
   }

   public int id() {
      return this.id;
   }

   public KeySequence getSequence() {
      return this.sequence;
   }

   public int getMaxCooldown() {
      return Math.round(this.maxCooldown * this.cooldownRule.get());
   }

   @SideOnly(Side.CLIENT)
   public float getRenderCooldown() {
      return SHRenderHelper.interpolate(this.cooldown, this.prevCooldown) / this.getMaxCooldown();
   }

   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (!name.equals("sequence") || next != JsonToken.STRING && next != JsonToken.NULL) {
         if (name.equals("cooldown") && next == JsonToken.NUMBER) {
            this.maxCooldown = (int)in.nextDouble();
         } else if (name.equals("soundEvents")) {
            this.soundDispatcher = SoundDispatcher.read(in);
         } else {
            in.skipValue();
         }
      } else {
         String s = null;
         if (next == JsonToken.STRING) {
            s = in.nextString();
         } else {
            in.skipValue();
         }

         this.sequence = new KeySequence(s);
      }
   }
}
