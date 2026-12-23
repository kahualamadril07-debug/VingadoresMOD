package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.util.FiskServerUtils;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public class HeroTracker {
   public HeroTracker() {
   }

   public static boolean isTracking(Entity entity) {
      return entity instanceof EntityPlayer || entity instanceof IHeroTrackedEntity;
   }

   public static byte getHeroSignature(ItemStack[] stacks) {
      HeroIteration prev = null;
      byte b = 0;

      for (int i = 0; i < stacks.length; i++) {
         HeroIteration iter = getHeroIterFromArmor(stacks[i]);
         if (iter != null) {
            if (prev != null && prev != iter) {
               return 0;
            }

            if (ItemHeroArmor.isSurvival(stacks[i])) {
               b = (byte)(b | 16);
            }

            b = (byte)(b | 1 << i);
            prev = iter;
         } else if (stacks[i] != null) {
            return 0;
         }
      }

      return prev != null ? b : 0;
   }

   public static Hero getPartialHero(IInventory inventory) {
      Hero hero = null;

      for (int i = 0; i < 4; i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            Hero hero1 = getHeroFromArmor(stack);
            if (hero1 == null || hero != hero1 && hero != null) {
               return null;
            }

            hero = hero1;
         }
      }

      return hero;
   }

   public static Hero getHeroFromArmor(EntityLivingBase entity, int slot) {
      return getHeroFromArmor(entity.func_71124_b(slot + 1));
   }

   public static HeroIteration getHeroIterFromArmor(EntityLivingBase entity, int slot) {
      return getHeroIterFromArmor(entity.func_71124_b(slot + 1));
   }

   public static HeroIteration getHeroIterFromArmor(ItemStack stack) {
      return stack != null && stack.func_77973_b() instanceof ItemHeroArmor ? ItemHeroArmor.get(stack) : null;
   }

   public static Hero getHeroFromArmor(ItemStack stack) {
      HeroIteration iter = getHeroIterFromArmor(stack);
      return iter != null ? iter.hero : null;
   }

   public static HeroIteration getHeroIter(ItemStack[] stacks, Predicate<Hero> survivalPred) {
      HeroIteration iter = getHeroIterFromArmor(FiskServerUtils.nonNull(stacks));
      byte sig;
      return iter == null
            || ((sig = getHeroSignature(stacks)) & 15) != iter.hero.getArmorSignature()
            || survivalPred != null && (sig & 16) != 0 && !survivalPred.test(iter.hero)
         ? null
         : iter;
   }

   public static boolean isHeroCore(ItemStack stack) {
      HeroIteration iter = getHeroIterFromArmor(stack);
      return iter != null && ((ItemHeroArmor)stack.func_77973_b()).field_77881_a == iter.hero.getCorePieceOfSet();
   }

   public static ItemStack getHeroCore(EntityLivingBase entity, Hero hero) {
      return entity.func_71124_b(4 - hero.getCorePieceOfSet());
   }

   public static ItemStack getHeroCore(EntityLivingBase entity) {
      HeroIteration iter = iter(entity);
      return iter != null ? getHeroCore(entity, iter.hero) : null;
   }

   public static HeroIteration iter(EntityPlayer player) {
      return player instanceof IHeroTrackedEntity ? ((IHeroTrackedEntity)player).getWornSuit() : SHPlayerData.getData(player).getWornSuit();
   }

   public static HeroIteration iter(Entity entity) {
      if (entity instanceof IHeroTrackedEntity) {
         return ((IHeroTrackedEntity)entity).getWornSuit();
      } else {
         return entity instanceof EntityPlayer ? SHPlayerData.getData((EntityPlayer)entity).getWornSuit() : null;
      }
   }

   public static boolean has(EntityPlayer player) {
      return iter(player) != null;
   }

   public static boolean has(Entity entity) {
      return iter(entity) != null;
   }

   public static Hero get(EntityPlayer player) {
      HeroIteration iter = iter(player);
      return iter != null ? iter.hero : null;
   }

   public static Hero get(Entity entity) {
      HeroIteration iter = iter(entity);
      return iter != null ? iter.hero : null;
   }
}
