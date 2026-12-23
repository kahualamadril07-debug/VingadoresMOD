package com.fiskmods.heroes.common.entity.player;

import net.minecraft.world.entity.LivingEntity;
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

   public boolean isShiftKeyDown() {
      return false;
   }

   public boolean isSprinting() {
      return false;
   }

   public boolean isBurning() {
      return false;
   }

   public boolean isAlive() {
      return true;
   }

   public boolean isInvulnerableTo() {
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

   public ItemStack getMainHandItem() {
      return null;
   }

   public ItemStack getItemBySlot(int slot) {
      return null;
   }

   public void setItemSlot(int slot, ItemStack stack) {
   }

   public ItemStack[] getInventory() {
      return new ItemStack[0];
   }
}
