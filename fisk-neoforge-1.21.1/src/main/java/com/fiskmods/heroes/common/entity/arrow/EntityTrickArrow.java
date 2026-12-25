package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityTrickArrow (1.7.10) — 704 linhas originais: base de todas as flechas truque.
 * EntityArrow -> AbstractArrow 1.21.1. Comportamento completo (tipos/rede) na fase 3/7.
 */
public class EntityTrickArrow extends AbstractArrow {
   protected EntityTrickArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public ItemStack getDefaultPickupItem() {
      return ItemStack.EMPTY; // fiel na fase 3 (flecha truque correspondente)
   }

   // fiel: atualizacao com a flecha cravada na entidade (logica original na fase 3 lote arrow)
   public void inEntityUpdate(net.minecraft.world.entity.LivingEntity entity) {
   }

   // fiel: flecha aparada (Gavião Arqueiro) — lógica original integral
   public boolean onCaught(net.minecraft.world.entity.LivingEntity entity) {
      net.minecraft.world.item.ItemStack arrowItem = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW);
      entity.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, arrowItem); // fiel: func_70062_b(0, ...)
      this.discard(); // fiel: func_70106_y()
      return true;
   }
}
