package com.fiskmods.heroes.common.predicate;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.collect.Iterables;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class HeroSelector {
   private final int minTier;
   private final int maxTier;
   private final List<String> domainWlist;
   private final List<String> domainBlist;
   private final List<Modifier> modifierWlist;
   private final List<Modifier> modifierBlist;
   private final List<Power> powerWlist;
   private final List<Power> powerBlist;
   public final Predicate<Hero> predicate = new Predicate<Hero>() {
      public boolean test(Hero input) {
         if (input.getTier().tier < HeroSelector.this.minTier || input.getTier().tier > HeroSelector.this.maxTier) {
            return false;
         } else if (HeroSelector.this.domainWlist != null && !HeroSelector.this.domainWlist.contains(input.getDomain())) {
            return false;
         } else if (HeroSelector.this.domainBlist != null && HeroSelector.this.domainBlist.contains(input.getDomain())) {
            return false;
         } else if (HeroSelector.this.modifierWlist != null && !this.hasModifier(input, HeroSelector.this.modifierWlist)) {
            return false;
         } else if (HeroSelector.this.modifierBlist != null && this.hasModifier(input, HeroSelector.this.modifierBlist)) {
            return false;
         } else {
            return HeroSelector.this.powerWlist != null && !this.hasPower(input, HeroSelector.this.powerWlist)
               ? false
               : HeroSelector.this.powerBlist == null || !this.hasPower(input, HeroSelector.this.powerBlist);
         }
      }

      public boolean hasModifier(Hero hero, Iterable<? extends Modifier> iter) {
         return Iterables.any(iter, t -> hero.getModifiers().contains(t));
      }

      public boolean hasPower(Hero hero, Iterable<? extends Power> iter) {
         return Iterables.any(iter, t -> hero.getPowers().contains(t));
      }
   };

   public HeroSelector(NBTTagCompound compound) {
      this.minTier = Math.max(compound.func_74771_c("MinTier"), 1);
      this.maxTier = compound.func_150297_b("MaxTier", 99) ? Math.min(compound.func_74771_c("MaxTier"), 10) : 10;
      if (compound.func_150297_b("Domain", 10)) {
         NBTTagCompound tag = compound.func_74775_l("Domain");
         this.domainWlist = readNBTList(tag, "Whitelist");
         this.domainBlist = readNBTList(tag, "Blacklist");
      } else {
         this.domainWlist = this.domainBlist = null;
      }

      if (compound.func_150297_b("Modifiers", 10)) {
         NBTTagCompound tag = compound.func_74775_l("Modifiers");
         this.modifierWlist = SaveHelper.readNBTList(tag, "Whitelist", Modifier.REGISTRY::getObject);
         this.modifierBlist = SaveHelper.readNBTList(tag, "Blacklist", Modifier.REGISTRY::getObject);
      } else {
         this.modifierWlist = this.modifierBlist = null;
      }

      if (compound.func_150297_b("Powers", 10)) {
         NBTTagCompound tag = compound.func_74775_l("Powers");
         this.powerWlist = SaveHelper.readNBTList(tag, "Whitelist", PowerRegistry::get);
         this.powerBlist = SaveHelper.readNBTList(tag, "Blacklist", PowerRegistry::get);
      } else {
         this.powerWlist = this.powerBlist = null;
      }
   }

   public static List<String> readNBTList(NBTTagCompound compound, String name) {
      List<String> list = null;
      if (compound.func_150297_b(name, 9)) {
         NBTTagList tagList = compound.func_150295_c(name, 8);
         list = new ArrayList<>();

         for (int i = 0; i < tagList.func_74745_c(); i++) {
            list.add(tagList.func_150307_f(i));
         }
      }

      return list;
   }

   public static Predicate<Hero> selector(NBTTagCompound compound) {
      return (new HeroSelector(compound)).predicate;
   }
}
