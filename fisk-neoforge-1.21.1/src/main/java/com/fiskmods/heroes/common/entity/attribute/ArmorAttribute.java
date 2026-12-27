package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.augment.AugmentFunc;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

/**
 * Port fiel de ArmorAttribute (1.7.10) para NeoForge 1.21.1: ATRIBUTOS de traje com funcoes de aumento.
 * TODOS os 17 valores originais com nomes/ordem/AugmentFunc EXATOS do original.
 * API fiel (get(String)/isAdditive/augmentFunc/iconIndex/createUUID/get(entity,hero,value));
 * SHAttributes (modificadores de atributo) na fase 3.
 */
public enum ArmorAttribute {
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
   STEP_HEIGHT("stepHeight", true, 12, AugmentFunc.builder().set(0, 0.2).create(0)),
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

   // fiel: clean() original — remove os UUIDs nao validados (modificadores orfos) do mapa global
   public void clean(LivingEntity entity, AttributeInstance instance, List<UUID> validated) {
      Map<AttributePair, UUID> map = this.getGlobalUUIDs(entity);
      Map<AttributePair, UUID> map1 = new HashMap<>(map);
      List<Map.Entry<AttributePair, UUID>> list = new ArrayList<>(map.entrySet());

      for (Map.Entry<AttributePair, UUID> e : list) {
         UUID uuid = e.getValue();
         if (!validated.contains(uuid) && instance != null && instance.getModifier(ResourceLocation.fromNamespaceAndPath("fiskheroes", uuid.toString())) != null) {
            this.reset(entity, instance, uuid);
            map1.remove(e.getKey());
         }
      }

      if (map1.size() < map.size()) {
         map.clear();
         map.putAll(map1);
      }
   }

   public void reset(LivingEntity entity, AttributeInstance instance, UUID uuid) {
      // fiel: SHAttributes.removeModifier(instance, uuid)
      SHAttributes.removeModifier(instance, uuid);
   }

   public Map<AttributePair, UUID> getGlobalUUIDs(LivingEntity entity) {
      return this.globalUUIDs.computeIfAbsent(entity.getUUID(), k -> new HashMap<>());
   }

   public UUID createUUID(LivingEntity entity, AttributePair pair) {
      return this.getGlobalUUIDs(entity).computeIfAbsent(pair, k -> UUID.randomUUID());
   }

   public UUID createUUID(LivingEntity entity, double amount, int operation) {
      return this.createUUID(entity, new AttributePair(amount, operation));
   }

   public double get(LivingEntity entity, double baseValue) {
      // fiel: SHAttributes.getModifier(entity, this, baseValue)
      return SHAttributes.getModifier(entity, this, baseValue);
   }

   public float get(LivingEntity entity, float baseValue) {
      // fiel: SHAttributes.getModifier(entity, this, baseValue)
      return SHAttributes.getModifier(entity, this, baseValue);
   }

   public double get(LivingEntity entity, Hero hero, double baseValue) {
      // fiel: SHAttributes.getModifier(entity, hero, this, baseValue)
      return SHAttributes.getModifier(entity, hero, this, baseValue);
   }

   public float get(LivingEntity entity, Hero hero, float baseValue) {
      // fiel: SHAttributes.getModifier(entity, hero, this, baseValue)
      return SHAttributes.getModifier(entity, hero, this, baseValue);
   }

   public static ArmorAttribute get(String key) {
      try {
         return valueOf(key);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   // fiel: par (amount, operation) para UUIDs de modificador (inner class original)
   public static class AttributePair {
      public final double amount;
      public final int operation;

      public AttributePair(double amount, int operation) {
         this.amount = amount;
         this.operation = operation;
      }

      @Override
      public boolean equals(Object o) {
         return o instanceof AttributePair && ((AttributePair)o).amount == this.amount && ((AttributePair)o).operation == this.operation;
      }

      @Override
      public int hashCode() {
         return Double.hashCode(this.amount) * 31 + this.operation;
      }
   }
}
