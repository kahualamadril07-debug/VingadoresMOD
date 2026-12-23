package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.augment.AugmentFunc;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

public enum ArmorAttribute implements IAttribute {
   DAMAGE_REDUCTION("damageReduction", true, 0, AugmentFunc.builder().set(1, (d, l) -> 1.0 - (1.0 - d) / (1.0 + l.intValue() * 0.1)).create(1)),
   BASE_SPEED_LEVELS("baseSpeedLevels", true, 4, AugmentFunc.builder().set(0, 0.6).create(0)),
   PUNCH_DAMAGE("punchDamage", true, 3, AugmentFunc.builder().set(0, 1.0).set(1, 0.2).create(0)),
   WEAPON_DAMAGE("weaponDamage", true, 2, AugmentFunc.builder().set(0, 0.5).set(1, 0.1).create(0)),
   IMPACT_DAMAGE("impactDamage", true, 15, AugmentFunc.builder().set(0, 1.0).set(1, 0.1).create(1)),
   ARROW_DAMAGE("arrowDamage", true, 7, AugmentFunc.builder().set(0, 1.0).set(1, 0.1).create(1)),
   BOW_DRAWBACK("bowDrawback", false, 6, AugmentFunc.builder().set(1, 0.05).create(1)),
   REACH_DISTANCE("reachDistance", true, 16, AugmentFunc.builder().set(0, 0.5).set(1, 0.1).create(0)),
   BASE_SPEED("baseSpeed", true, 11, AugmentFunc.builder().set(1, 0.1).create(1)),
   JUMP_HEIGHT("jumpHeight", true, 5, AugmentFunc.builder().set(0, 0.5).set(1, 0.2).create(0)),
   FALL_RESISTANCE("fallResistance", false, 1, AugmentFunc.builder().set(0, 1.0).create(0)),
   KNOCKBACK("knockback", true, 8, AugmentFunc.builder().set(0, 0.5).set(1, 0.2).create(0)),
   MAX_HEALTH("maxHealth", true, 9, AugmentFunc.builder().set(0, 1.0).set(1, 0.1).create(0)),
   SPRINT_SPEED("sprintSpeed", true, 10, AugmentFunc.builder().set(1, 0.1).create(1)),
   STEP_HEIGHT("stepHeight", true, 12, AugmentFunc.builder().set(0, 0.2).create(0)) {
      @Override
      public void reset(EntityLivingBase entity, IAttributeInstance instance, UUID uuid) {
         super.reset(entity, instance, uuid);
         entity.field_70138_W = 0.5F;
      }
   },
   FISKTAG_HEALTH("fisktag.health", true, 9, AugmentFunc.EMPTY),
   FISKTAG_ARMOR("fisktag.armor", true, 0, AugmentFunc.EMPTY);

   private final Map<UUID, Map<AttributePair, UUID>> globalUUIDs = new HashMap<>();
   private final String unlocalizedName;
   private final boolean isAdditive;
   public final AugmentFunc augmentFunc;
   public final int iconIndex;

   ArmorAttribute(String name, boolean additive, int index, AugmentFunc func) {
      this.unlocalizedName = "armor." + name;
      this.isAdditive = additive;
      this.iconIndex = index;
      this.augmentFunc = func;
      if (name == null) {
         throw new IllegalArgumentException("Name cannot be null!");
      }
   }

   public String func_111108_a() {
      return this.unlocalizedName;
   }

   public double func_111110_b() {
      return 0.0;
   }

   public boolean func_111111_c() {
      return false;
   }

   public double func_111109_a(double value) {
      return value;
   }

   public boolean isAdditive() {
      return this.isAdditive;
   }

   public void clean(EntityLivingBase entity, IAttributeInstance instance, List<UUID> validated) {
      Map<AttributePair, UUID> map = this.getGlobalUUIDs(entity);
      Map<AttributePair, UUID> map1 = new HashMap<>(map);
      ImmutableList<Entry<AttributePair, UUID>> list = ImmutableList.copyOf(map.entrySet());
      UnmodifiableIterator var7 = list.iterator();

      while (var7.hasNext()) {
         Entry<AttributePair, UUID> e = (Entry<AttributePair, UUID>)var7.next();
         UUID uuid = e.getValue();
         if (!validated.contains(uuid) && instance.func_111127_a(uuid) != null) {
            this.reset(entity, instance, uuid);
            map1.remove(e.getKey());
         }
      }

      if (map1.size() < map.size()) {
         map.clear();
         map.putAll(map1);
      }
   }

   public void reset(EntityLivingBase entity, IAttributeInstance instance, UUID uuid) {
      SHAttributes.removeModifier(instance, uuid);
   }

   public Map<AttributePair, UUID> getGlobalUUIDs(EntityLivingBase entity) {
      return this.globalUUIDs.computeIfAbsent(entity.func_110124_au(), k -> new HashMap<>());
   }

   public UUID createUUID(EntityLivingBase entity, AttributePair pair) {
      return this.getGlobalUUIDs(entity).computeIfAbsent(pair, k -> UUID.randomUUID());
   }

   public UUID createUUID(EntityLivingBase entity, double amount, int operation) {
      return this.createUUID(entity, new AttributePair(amount, operation));
   }

   public double get(EntityLivingBase entity, double baseValue) {
      return SHAttributes.getModifier(entity, this, baseValue);
   }

   public float get(EntityLivingBase entity, float baseValue) {
      return SHAttributes.getModifier(entity, this, baseValue);
   }

   public double get(EntityLivingBase entity, Hero hero, double baseValue) {
      return SHAttributes.getModifier(entity, hero, this, baseValue);
   }

   public float get(EntityLivingBase entity, Hero hero, float baseValue) {
      return SHAttributes.getModifier(entity, hero, this, baseValue);
   }

   public static ArmorAttribute get(String key) {
      try {
         return valueOf(key);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }
}
