package com.fiskmods.heroes.common.predicate;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import com.fiskmods.heroes.util.SaveHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

/** Port fiel de HeroSelector (1.7.10): seletor de herois por NBT (tier/dominio/modificadores/poderes) — logica original integral. */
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
         for (Modifier t : iter) {
            if (hero.getModifiers().contains(t)) {
               return true;
            }
         }

         return false;
      }

      public boolean hasPower(Hero hero, Iterable<? extends Power> iter) {
         for (Power t : iter) {
            if (hero.getPowers().contains(t)) {
               return true;
            }
         }

         return false;
      }
   };

   public HeroSelector(CompoundTag compound) {
      this.minTier = Math.max(compound.getByte("MinTier"), 1);
      this.maxTier = compound.contains("MaxTier", 99) ? Math.min(compound.getByte("MaxTier"), 10) : 10;
      if (compound.contains("Domain", 10)) {
         CompoundTag tag = compound.getCompound("Domain");
         this.domainWlist = readNBTList(tag, "Whitelist");
         this.domainBlist = readNBTList(tag, "Blacklist");
      } else {
         this.domainWlist = this.domainBlist = null;
      }

      if (compound.contains("Modifiers", 10)) {
         CompoundTag tag = compound.getCompound("Modifiers");
         this.modifierWlist = SaveHelper.readNBTList(tag, "Whitelist", Modifier.REGISTRY::getObject);
         this.modifierBlist = SaveHelper.readNBTList(tag, "Blacklist", Modifier.REGISTRY::getObject);
      } else {
         this.modifierWlist = this.modifierBlist = null;
      }

      if (compound.contains("Powers", 10)) {
         CompoundTag tag = compound.getCompound("Powers");
         this.powerWlist = SaveHelper.readNBTList(tag, "Whitelist", PowerRegistry::get);
         this.powerBlist = SaveHelper.readNBTList(tag, "Blacklist", PowerRegistry::get);
      } else {
         this.powerWlist = this.powerBlist = null;
      }
   }

   public static List<String> readNBTList(CompoundTag compound, String name) {
      List<String> list = null;
      if (compound.contains(name, 9)) {
         ListTag tagList = compound.getList(name, 8);
         list = new ArrayList<>();

         for (int i = 0; i < tagList.size(); i++) {
            list.add(tagList.getString(i));
         }
      }

      return list;
   }

   public static Predicate<Hero> selector(CompoundTag compound) {
      return (new HeroSelector(compound)).predicate;
   }
}
