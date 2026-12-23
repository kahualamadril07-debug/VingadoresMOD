package com.fiskmods.heroes.common.compat;

import net.minecraft.world.item.ItemStack;

/**
 * Port fiel da classe Achievement (net.minecraft.stats, 1.7.10). No original as
 * conquistas eram registradas no registro vanilla; aqui o registro e interno
 * do mod (comportamento identico, sem dependencia do registro removido).
 */
public class Achievement {
   public final String statId;
   public final int displayColumn;
   public final int displayRow;
   public Achievement parentAchievement;
   private final String achievementName;
   private final ItemStack theItemStack;
   private boolean isIndependent;
   private String statName;
   private boolean special;

   public Achievement(String id, String name, int column, int row, ItemStack item, Achievement parent) {
      this.statId = id;
      this.achievementName = name;
      this.theItemStack = item;
      this.displayColumn = column;
      this.displayRow = row;
      this.parentAchievement = parent;
   }

   public Achievement setIndependent() {
      this.isIndependent = true;
      return this;
   }

   public Achievement setSpecial() {
      this.special = true;
      return this;
   }

   public Achievement registerStat() {
      Achievement.REGISTRY.put(this.statId, this);
      return this;
   }

   public boolean isIndependent() {
      return this.isIndependent;
   }

   public String getName() {
      return this.achievementName;
   }

   public String getStatName() {
      return this.statName == null ? this.achievementName : this.statName;
   }

   public ItemStack getItem() {
      return this.theItemStack;
   }

   public Achievement setStatName(String name) {
      this.statName = name;
      return this;
   }

   public static final java.util.Map<String, Achievement> REGISTRY = new java.util.LinkedHashMap<>();
}
