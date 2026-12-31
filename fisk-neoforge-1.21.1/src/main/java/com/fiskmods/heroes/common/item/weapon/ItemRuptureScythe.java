package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

// fiel: ItemRuptureScythe original (1.7.10) integral — foice do Rip Hunter sobre ItemSwordSH
// (5.0F, 800): sem animacao de uso (func_77661_b none), duracao de uso 0 (func_77626_a) e
// clique direito sem acao (func_77659_a retorna o stack). O stub anterior estendia
// ItemDualOptWeapon(7.0F, 1000) — corrigido p/ o original.
public class ItemRuptureScythe extends ItemSwordSH {
   public ItemRuptureScythe() {
      super(5.0F, 800);
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.NONE;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 0;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      return InteractionResultHolder.pass(player.getItemInHand(hand));
   }
}
