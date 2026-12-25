package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.util.FiskServerUtils;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * Port fiel de HeroTracker (1.7.10) para NeoForge 1.21.1: rastreio do heroi vestido.
 * Todos os metodos originais preservados (isTracking/getHeroSignature/getHeroFromArmor/iter/get/has/...);
 * adaptacoes de plataforma: Player/LivingEntity/Container 1.21.1, EntityEquipmentSlot -> EquipmentSlot.
 */
public class HeroTracker {
   public HeroTracker() {
   }

   public static boolean isTracking(Entity entity) {
      return entity instanceof Player || entity instanceof IHeroTrackedEntity;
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
         } else if (stacks[i] != null && !stacks[i].isEmpty()) {
            return 0;
         }
      }

      return prev != null ? b : 0;
   }

   public static Hero getPartialHero(Container inventory) {
      Hero hero = null;

      for (int i = 0; i < 4; i++) {
         ItemStack stack = inventory.getItem(i);
         if (stack != null && !stack.isEmpty()) {
            Hero hero1 = getHeroFromArmor(stack);
            if (hero1 == null || hero != hero1 && hero != null) {
               return null;
            }

            hero = hero1;
         }
      }

      return hero;
   }

   public static Hero getHeroFromArmor(LivingEntity entity, int slot) {
      return getHeroFromArmor(getArmor(entity, slot));
   }

   public static HeroIteration getHeroIterFromArmor(LivingEntity entity, int slot) {
      return getHeroIterFromArmor(getArmor(entity, slot));
   }

   // fiel: func_71124_b(slot+1) — armadura por indice (0=boots..3=helmet no 1.7.10)
   private static ItemStack getArmor(LivingEntity entity, int slot) {
      EquipmentSlot[] slots = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
      return entity.getItemBySlot(slots[slot]);
   }

   public static HeroIteration getHeroIterFromArmor(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemHeroArmor ? ItemHeroArmor.get(stack) : null;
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
      return iter != null && ((ItemHeroArmor)stack.getItem()).getType().ordinal() == iter.hero.getCorePieceOfSet();
   }

   public static ItemStack getHeroCore(LivingEntity entity, Hero hero) {
      return getArmor(entity, hero.getCorePieceOfSet());
   }

   public static ItemStack getHeroCore(LivingEntity entity) {
      HeroIteration iter = iter(entity);
      return iter != null ? getHeroCore(entity, iter.hero) : null;
   }

   public static HeroIteration iter(Player player) {
      return player instanceof IHeroTrackedEntity ? ((IHeroTrackedEntity)player).getWornSuit() : SHPlayerData.getData(player).getWornSuit();
   }

   public static HeroIteration iter(Entity entity) {
      if (entity instanceof IHeroTrackedEntity) {
         return ((IHeroTrackedEntity)entity).getWornSuit();
      } else {
         return entity instanceof Player ? SHPlayerData.getData((Player)entity).getWornSuit() : null;
      }
   }

   public static boolean has(Player player) {
      return iter(player) != null;
   }

   public static boolean has(Entity entity) {
      return iter(entity) != null;
   }

   public static Hero get(Player player) {
      HeroIteration iter = iter(player);
      return iter != null ? iter.hero : null;
   }

   public static Hero get(Entity entity) {
      HeroIteration iter = iter(entity);
      return iter != null ? iter.hero : null;
   }
}
