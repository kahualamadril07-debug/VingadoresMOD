package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Port fiel de ArrowTypeCarrot (1.7.10): flecha cenoura (comestível). */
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
      return player.getFoodData().needsFood();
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
   public UseAnim getItemUseAction(ItemStack stack) {
      return UseAnim.EAT;
   }
}
