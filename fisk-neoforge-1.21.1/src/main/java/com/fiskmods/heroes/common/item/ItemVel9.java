package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Port fiel de ItemVel9 (1.7.10) — velocity_nine: drink que aplica VELOCITY_9
 * (cura SPEED_SICKNESS concedendo SHAchievements.SPEED_CURE).
 * NOTA (1.21.1): cor/overlay das texturas (func_82790_a/func_77617_a/func_77618_c)
 * e isFull3D (func_77623_v) via modelos JSON — lote de assets; o brilho do
 * hasEffect(stack, pass) vira isFoil.
 */
public class ItemVel9 extends Item {
   public ItemVel9() {
      super(new Item.Properties().stacksTo(1));
   }

   // fiel: func_77654_b (onItemUseFinish) original
   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      if (!(entity instanceof Player player)) {
         return stack;
      }

      if (!player.getAbilities().instabuild) {
         stack.shrink(1);
      }

      if (!level.isClientSide()) {
         StatusEffect effectVel9 = StatusEffect.get(player, StatEffect.VELOCITY_9);
         StatusEffect effectSpeedSickness = StatusEffect.get(player, StatEffect.SPEED_SICKNESS);
         int duration = 6000;
         int amplifier = 0;
         if (effectVel9 != null) {
            amplifier = effectVel9.amplifier + 1;
         } else if (effectSpeedSickness != null) {
            amplifier = effectSpeedSickness.amplifier + 1;
            SHAchievements.SPEED_CURE.award(player);
         }

         StatusEffect.add(player, StatEffect.VELOCITY_9, duration / (amplifier + 1), amplifier);
      }

      if (!player.getAbilities().instabuild) {
         if (stack.isEmpty()) {
            return new ItemStack(Items.GLASS_BOTTLE);
         }

         player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
      }

      return stack;
   }

   // fiel: func_77626_a (getMaxItemUseDuration) original
   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 32;
   }

   // fiel: func_77661_b (getItemUseAction) original
   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.DRINK;
   }

   // fiel: func_77659_a (onItemRightClick) original
   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      player.startUsingItem(hand);
      return InteractionResultHolder.success(stack);
   }

   // fiel: hasEffect(stack, pass) original (pass == 0)
   @Override
   public boolean isFoil(ItemStack stack) {
      return true;
   }
}
