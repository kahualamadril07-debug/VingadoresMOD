package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityTrickArrow (1.7.10) — 704 linhas originais: base de todas as flechas truque.
 * EntityArrow -> AbstractArrow 1.21.1. Comportamento completo (tipos/rede) na fase 3/7.
 */
public class EntityTrickArrow extends AbstractArrow {
   // fiel: DW17 string do herói (getHero/setHero originais)
   private static final EntityDataAccessor<String> HERO = SynchedEntityData.defineId(EntityTrickArrow.class, EntityDataSerializers.STRING);

   public float spinTime;
   public float prevSpinTime;
   private ItemStack arrowItem;
   private int arrowId;

   protected EntityTrickArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(HERO, "");
   }

   // fiel: getArrowItem (preguiçoso: flecha truque NORMAL)
   public ItemStack getArrowItem() {
      if (this.arrowItem == null) {
         this.arrowItem = ArrowTypeManager.NORMAL.makeItem();
      }

      return this.arrowItem;
   }

   public EntityTrickArrow setArrowItem(ItemStack stack) {
      this.arrowItem = stack;
      return this;
   }

   // fiel: get/setArrowId (NOTA 1.21.1: o damage-meta do item original não
   // existe; o tipo vive na classe da entidade registrada por ArrowType)
   public int getArrowId() {
      return this.arrowId;
   }

   public EntityTrickArrow setArrowId(int id) {
      this.arrowId = id;
      return this;
   }

   public String getHero() {
      return this.entityData.get(HERO);
   }

   public EntityTrickArrow setHero(String s) {
      this.entityData.set(HERO, s == null ? "" : s);
      return this;
   }

   @Override
   public ItemStack getDefaultPickupItem() {
      return ItemStack.EMPTY; // fiel na fase 3 (flecha truque correspondente)
   }

   // fiel: atualizacao com a flecha cravada na entidade (logica original na fase 3 lote arrow)
   public void inEntityUpdate(net.minecraft.world.entity.LivingEntity entity) {
   }

   // fiel: atirador da flecha (original: getShooter — field_70250_c/shootingEntity -> getOwner 1.21.1)
   public net.minecraft.world.entity.Entity getShooter() {
      return this.getOwner();
   }

   // fiel: flecha aparada (Gavião Arqueiro) — lógica original integral
   public boolean onCaught(net.minecraft.world.entity.LivingEntity entity) {
      net.minecraft.world.item.ItemStack arrowItem = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW);
      entity.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, arrowItem); // fiel: func_70062_b(0, ...)
      this.discard(); // fiel: func_70106_y()
      return true;
   }
}
