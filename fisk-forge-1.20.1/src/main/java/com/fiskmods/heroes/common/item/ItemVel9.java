package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemPotion;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.level.Level;

public class ItemVel9 extends Item {
   public ItemVel9() {
      this.setMaxStackSize(1);
   }

   public ItemStack onItemUseFinish(ItemStack stack, Level world, Player player) {
      if (!player.capabilities.isCreativeMode) {
         stack.stackSize--;
      }

      if (!world.isRemote) {
         StatusEffect effectVel9 = StatusEffect.get(player, StatEffect.VELOCITY_9);
         StatusEffect effectSpeedSickness = StatusEffect.get(player, StatEffect.SPEED_SICKNESS);
         int duration = 6000;
         int amplifier = 0;
         if (effectVel9 != null) {
            amplifier = effectVel9.amplifier + 1;
         } else if (effectSpeedSickness != null) {
            amplifier = effectSpeedSickness.amplifier + 1;
            player.triggerAchievement(SHAchievements.SPEED_CURE);
         }

         StatusEffect.add(player, StatEffect.VELOCITY_9, duration / (amplifier + 1), amplifier);
      }

      if (!player.capabilities.isCreativeMode) {
         if (stack.stackSize <= 0) {
            return new ItemStack(Items.glass_bottle);
         }

         player.inventory.addItemStackToInventory(new ItemStack(Items.glass_bottle));
      }

      return stack;
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 32;
   }

   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.drink;
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
      return stack;
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      return pass == 0 ? 6356992 : super.getColorFromItemStack(stack, pass);
   }

   @SideOnly(Side.CLIENT)
   public boolean hasEffect(ItemStack stack, int pass) {
      return pass == 0;
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int p_77617_1_) {
      return ItemPotion.func_94589_d("bottle_drinkable");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
      return pass == 0 ? ItemPotion.func_94589_d("overlay") : ItemPotion.func_94589_d("bottle_drinkable");
   }

   public void registerIcons(IIconRegister iconRegister) {
   }
}
