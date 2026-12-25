package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.Tier;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de IAttributeProfile (1.7.10) — interface original completa (postInit/addAttribute/
 * inheritDefaults/revokeAugments/supply/get/Empty). Implementacao concreta (AttributeProfile) na fase 3 lote atributos.
 */
public interface IAttributeProfile extends Iterable<IAttributeEntry> {
   IAttributeProfile EMPTY = new IAttributeProfile.Empty();

   void postInit(Hero var1, IAttributeProfile var2);

   void addAttribute(String var1, double var2, int var4);

   void inheritDefaults();

   void revokeAugments();

   IAttributeProfile supply(LivingEntity var1, ItemStack var2, Hero var3, Tier var4);

   Collection<IAttributeEntry> get(ArmorAttribute var1);

   class Empty implements IAttributeProfile {
      public Empty() {
      }

      @Override
      public void postInit(Hero hero, IAttributeProfile defaultProfile) {
      }

      @Override
      public void addAttribute(String key, double value, int operator) {
      }

      @Override
      public void inheritDefaults() {
      }

      @Override
      public void revokeAugments() {
      }

      @Override
      public IAttributeProfile supply(LivingEntity entity, ItemStack stack, Hero hero, Tier tier) {
         return this;
      }

      @Override
      public Collection<IAttributeEntry> get(ArmorAttribute attribute) {
         return Collections.emptyList();
      }

      @Override
      public Iterator<IAttributeEntry> iterator() {
         return Collections.emptyIterator();
      }
   }
}
