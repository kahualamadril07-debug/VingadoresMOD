package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

public class ArrowTypeCarrot<T extends EntityTrickArrow> extends ArrowType<T> {
   public ArrowTypeCarrot(Class<T> clazz) {
      super(clazz);
   }

   @Override
   public ItemStack[] onEaten(ItemStack stack, Level world, Player player) {
      return new ItemStack[]{ArrowTypeManager.NORMAL.makeItem()};
   }

   @Override
   public boolean isEdible(ItemStack stack, Player player) {
      return player.canEat(false);
   }

   @Override
   public int getHealAmount(ItemStack stack) {
      return 4;
   }

   @Override
   public float getSaturationModifier(ItemStack stack) {
      return 0.6F;
   }

   @Override
   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.eat;
   }
}
