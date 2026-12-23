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
import net.minecraft.nbt.NBTTagCompound;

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

   public void readEntityFromNBT(NBTTagCompound nbt) {
      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }

      if (nbt.func_150297_b("Burn", 10)) {
         NBTTagCompound tag = nbt.func_74775_l("Burn");
         this.burnFrequencyRule = PropertyGetter.CONST_1;
         this.burnFrequency = tag.func_74762_e("Frequency");
         if (tag.func_150297_b("DamageProfile", 10)) {
            this.burnProfile = DamageProfile.readFromNBT(tag.func_74775_l("DamageProfile"));
         }

         if (tag.func_150297_b("FrequencyRule", 8)) {
            Rule<Float> rule = Rule.getFromName(tag.func_74779_i("FrequencyRule"));
            if (rule != null) {
               this.burnFrequencyRule = rule;
            }
         }
      }
   }

   public NBTTagCompound writeEntityToNBT(NBTTagCompound nbt) {
      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }

      NBTTagCompound tag = new NBTTagCompound();
      if (this.burnProfile != null) {
         tag.func_74782_a("DamageProfile", this.burnProfile.writeToNBT(new NBTTagCompound()));
      }

      tag.func_74778_a("FrequencyRule", this.burnFrequencyRule.delegate.name());
      tag.func_74768_a("Frequency", this.burnFrequency);
      nbt.func_74782_a("Burn", tag);
      return nbt;
   }

   public void setBurnFrequency(int burnFrequency) {
      this.burnFrequency = burnFrequency;
   }

   public int getBurnFrequency() {
      return Math.round(this.burnFrequency * this.burnFrequencyRule.get());
   }
}
