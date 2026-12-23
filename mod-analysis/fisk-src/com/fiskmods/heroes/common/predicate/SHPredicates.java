package com.fiskmods.heroes.common.predicate;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;

public class SHPredicates {
   public static final Map<Class, Map<String, Predicate>> METHODS = new HashMap<>();
   public static final String AND = " && ";
   public static final Predicate<EntityLivingBase> EMPTY_HAND = t -> t.func_70694_bm() == null;
   public static final Predicate<Entity> IS_FLYING = t -> t instanceof EntityPlayer && ((EntityPlayer)t).field_71075_bZ.field_75100_b;
   public static final Predicate<Entity> IS_INTANGIBLE = t -> Vars.INTANGIBLE.get(t)
      && (!(t instanceof EntityLivingBase) || Modifier.INTANGIBILITY.isActive((EntityLivingBase)t));
   public static final DataPredicate ABSOLUTE_INTANGIBILITY = (e, h) -> h != null
      && h.hero.getEnabledModifier(e, Modifier.INTANGIBILITY, PowerProperty.IS_ABSOLUTE.isValue(true)) != null;
   public static final DataPredicate GLIDING_FLIGHT_ANY = (e, h) -> h != null
      && h.hero.getEnabledModifier(e, Modifier.GLIDING, PowerProperty.IS_POWERED.isValue(true)) != null;
   public static final DataPredicate GLIDING_FLIGHT = (e, h) -> h != null
      && h.hero.getEnabledModifier(e, Modifier.GLIDING, PowerProperty.IS_POWERED.isValue(true).and(PowerProperty.IS_CONTROLLED.isValue(false))) != null;
   public static final DataPredicate GLIDING_FLIGHT2 = (e, h) -> h != null
      && h.hero.getEnabledModifier(e, Modifier.GLIDING, PowerProperty.IS_POWERED.isValue(true).and(PowerProperty.IS_CONTROLLED.isValue(true))) != null;
   public static final DataPredicate TENTACLES_CLIMBING = (e, h) -> h != null
      && h.hero.getEnabledModifier(e, Modifier.TENTACLES, t -> t.get(PowerProperty.CLIMBING).minAnchors > -1) != null;
   public static final DataPredicate WEB_SWINGING_ANY = Modifier.WEB_SWINGING.or(Modifier.WEB_ZIP);
   public static final DataPredicate CAN_USE_TREADMILL = (e, h) -> h != null
      && h.hero.getEnabledModifier(e, Modifier.SUPER_SPEED, PowerProperty.CAN_USE_TREADMILL.isValue(true)) != null;

   public SHPredicates() {
   }

   public static Predicate<EntityLivingBase> isHolding(Item item) {
      return t -> t.func_70694_bm() != null && t.func_70694_bm().func_77973_b() == item;
   }

   public static Predicate<Entity> isHolding(Class<?> c) {
      return t -> t instanceof EntityLivingBase
         && ((EntityLivingBase)t).func_70694_bm() != null
         && c.isInstance(((EntityLivingBase)t).func_70694_bm().func_77973_b());
   }

   public static Predicate<Entity> entityPred(Predicate<EntityLivingBase> p) {
      return t -> t instanceof EntityLivingBase && p.test((EntityLivingBase)t);
   }

   public static Predicate<Entity> heroPred(Predicate<Hero> p) {
      return t -> {
         Hero hero = HeroTracker.get(t);
         return hero != null && p.test(hero);
      };
   }

   public static <T> Predicate<T> forInput(Class<T> clazz, String input) {
      String[] astring = input.split(" && ");
      Predicate<T> pred = t -> true;

      for (String s : astring) {
         boolean inverted;
         for (inverted = false; s.startsWith("!"); inverted = !inverted) {
            s = s.substring(1);
         }

         Predicate<T> p = getHook(clazz, s);
         if (p != null) {
            if (inverted) {
               p = p.negate();
            }

            pred = pred.and(p);
         }
      }

      return pred;
   }

   public static <T> void addHook(String key, Class<T> clazz, Predicate<T> p) {
      getHooks(clazz).put(key, p);
   }

   public static Map<String, Predicate> getHooks(Class clazz) {
      Map<String, Predicate> map = METHODS.get(clazz);
      if (map == null) {
         METHODS.put(clazz, map = new HashMap<>());
      }

      return map;
   }

   public static Predicate getHook(Class clazz, String key) {
      Predicate p = getHooks(clazz).get(key);
      return p == null ? t -> false : p;
   }

   public static void register() {
      addHook("isHeroArmor", Item.class, t -> t instanceof ItemHeroArmor);
      addHook("hasTab", Item.class, t -> t.func_77640_w() != null);

      for (ModContainer mod : Loader.instance().getModList()) {
         addHook("fromMod_" + mod.getModId(), Item.class, t -> t.delegate.name().startsWith(mod.getModId() + ":"));
      }
   }
}
