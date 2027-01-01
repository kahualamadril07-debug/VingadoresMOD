package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;
import com.fiskmods.heroes.common.network.MessageTriggerSpell;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de Spell (1.7.10) — magia concreta: estrutura e métodos originais integrais
 * (init/toBytes/writeToNBT/fromBytes/readFromNBT/onUpdate/trigger/triggerCooldown/canTrigger/
 * onTrigger/shouldSync/getTargetPoint/id/getSequence/getMaxCooldown/read). Rede (MessageTriggerSpell/
 * SHNetworkManager) na fase 7 — o disparo server-side mantém a semântica original.
 */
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

   public CompoundTag writeToNBT(CompoundTag nbt) {
      if (this.spellSet != null && this.spellSet.getModifierEntry() != null) {
         this.spellSet.getModifierEntry().writeToNBT(nbt);
         nbt.putByte("Id", (byte)(this.id & 0xFF));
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

   public static Spell readFromNBT(CompoundTag nbt) {
      ModifierEntry e = ModifierEntry.readFromNBT(nbt);
      SpellSet set;
      return e != null && (set = e.get(PowerProperty.SPELLS)) != null ? set.get(nbt.getByte("Id") & 255) : null;
   }

   public void onUpdate() {
      this.prevCooldown = this.cooldown;
      if (this.cooldown > 0) {
         this.cooldown--;
      }
   }

   public void trigger(Player player) {
      if (!player.level().isClientSide) {
         TargetPoint target = this.getTargetPoint(player);
         if (target == null) {
            SHNetworkManager.wrapper.sendToDimension(new MessageTriggerSpell(player, this), player.level().dimension());
         } else if (target.range > 0.0) {
            SHNetworkManager.wrapper.sendToAllAround(new MessageTriggerSpell(player, this), player.level().dimension(), target.x, target.y, target.z, target.range);
         } else if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            SHNetworkManager.wrapper.sendTo(new MessageTriggerSpell(player, this), serverPlayer);
         }
      } else if (this.cooldown == 0) {
         SHNetworkManager.wrapper.sendToServer(new MessageTriggerSpell(player, this));
      }
   }

   public void triggerCooldown() {
      this.cooldown = this.getMaxCooldown();
   }

   public boolean canTrigger(LivingEntity caster) {
      return true;
   }

   public void onTrigger(LivingEntity caster) {
   }

   public boolean shouldSync(LivingEntity caster) {
      TargetPoint target = this.getTargetPoint(caster);
      return target == null || target.range > 0.0;
   }

   public TargetPoint getTargetPoint(LivingEntity caster) {
      return com.fiskmods.heroes.common.interaction.Interaction.TARGET_NONE;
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
