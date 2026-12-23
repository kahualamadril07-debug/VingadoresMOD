package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PropertyGetter;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;

public class WhipDamage implements IPowerProperty<WhipDamage> {
   public DamageProfile damageProfile = DamageProfiles.ELDRITCH_WHIP;
   public DamageProfile burnProfile = DamageProfiles.ELDRITCH_WHIP_BURN;
   private Rule<Float> burnFrequencyRule;
   private int burnFrequency = 20;

   public WhipDamage() {
   }

   public static void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
      DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
      DamageProfile.registerRules(modifier, key.add("whipBurn").add("damageProfile"), factory);
      factory.apply(key.add("whipBurn").add("frequency"), false);
   }

   public WhipDamage init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.damageProfile = this.damageProfile.init(entry, key.add("damageProfile"), getter);
      this.burnProfile = this.burnProfile.init(entry, key.add("whipBurn").add("damageProfile"), getter);
      this.burnFrequencyRule = getter.apply(key.add("whipBurn").add("frequency"));
      return this;
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }

      if (nbt.hasKey("Burn", 10)) {
         CompoundTag tag = nbt.getCompoundTag("Burn");
         this.burnFrequencyRule = PropertyGetter.CONST_1;
         this.burnFrequency = tag.getInteger("Frequency");
         if (tag.hasKey("DamageProfile", 10)) {
            this.burnProfile = DamageProfile.readFromNBT(tag.getCompoundTag("DamageProfile"));
         }

         if (tag.hasKey("FrequencyRule", 8)) {
            Rule<Float> rule = Rule.getFromName(tag.getString("FrequencyRule"));
            if (rule != null) {
               this.burnFrequencyRule = rule;
            }
         }
      }
   }

   public CompoundTag writeEntityToNBT(CompoundTag nbt) {
      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }

      CompoundTag tag = new CompoundTag();
      if (this.burnProfile != null) {
         tag.setTag("DamageProfile", this.burnProfile.writeToNBT(new CompoundTag()));
      }

      tag.setString("FrequencyRule", this.burnFrequencyRule.delegate.name());
      tag.setInteger("Frequency", this.burnFrequency);
      nbt.setTag("Burn", tag);
      return nbt;
   }

   public void setBurnFrequency(int burnFrequency) {
      this.burnFrequency = burnFrequency;
   }

   public int getBurnFrequency() {
      return Math.round(this.burnFrequency * this.burnFrequencyRule.get());
   }
}
