package com.fiskmods.heroes.common.entity.attribute;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de IAttributeProfile (1.7.10) — 62 linhas originais: perfil de atributos por heroi.
 * EMPTY fiel (perfil vazio); implementacao completa na fase 3.
 */
public interface IAttributeProfile extends Iterable<IAttributeEntry> {
   IAttributeProfile EMPTY = new IAttributeProfile() {};

   default void apply(LivingEntity entity, ItemStack stack, EquipmentSlot slot) {
   }

   default void remove(LivingEntity entity) {
   }

   // fiel: iteração das entradas de atributo (implementação completa na fase 3 lote atributos)
   @Override
   default java.util.Iterator<IAttributeEntry> iterator() {
      return java.util.Collections.emptyIterator();
   }
}
