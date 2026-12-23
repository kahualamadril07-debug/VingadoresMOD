package com.fiskmods.heroes.common.entity.player;

import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class FabricatorDummyEntity extends LivingEntity {
   public static final FabricatorDummyEntity INSTANCE = new FabricatorDummyEntity();

   private FabricatorDummyEntity() {
      super(FabricatorDummyWorld.INSTANCE);
   }

   public boolean isPotionActive(int id) {
      return false;
   }

   public float getAbsorptionAmount() {
      return 0.0F;
   }

   public int getAir() {
      return 300;
   }

   public boolean isSneaking() {
      return false;
   }

   public boolean isSprinting() {
      return false;
   }

   public boolean isBurning() {
      return false;
   }

   public boolean isEntityAlive() {
      return true;
   }

   public boolean isEntityInvulnerable() {
      return false;
   }

   public boolean isInWater() {
      return false;
   }

   public boolean isWet() {
      return false;
   }

   public void playSound(String sound, float volume, float pitch) {
   }

   public ItemStack getHeldItem() {
      return null;
   }

   public ItemStack getEquipmentInSlot(int slot) {
      return null;
   }

   public void setCurrentItemOrArmor(int slot, ItemStack stack) {
   }

   public ItemStack[] getInventory() {
      return new ItemStack[0];
   }
}
