package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemVel9 extends Item {
   public ItemVel9() {
      this.func_77625_d(1);
   }

   public ItemStack func_77654_b(ItemStack stack, World world, EntityPlayer player) {
      if (!player.field_71075_bZ.field_75098_d) {
         stack.field_77994_a--;
      }

      if (!world.field_72995_K) {
         StatusEffect effectVel9 = StatusEffect.get(player, StatEffect.VELOCITY_9);
         StatusEffect effectSpeedSickness = StatusEffect.get(player, StatEffect.SPEED_SICKNESS);
         int duration = 6000;
         int amplifier = 0;
         if (effectVel9 != null) {
            amplifier = effectVel9.amplifier + 1;
         } else if (effectSpeedSickness != null) {
            amplifier = effectSpeedSickness.amplifier + 1;
            player.func_71029_a(SHAchievements.SPEED_CURE);
         }

         StatusEffect.add(player, StatEffect.VELOCITY_9, duration / (amplifier + 1), amplifier);
      }

      if (!player.field_71075_bZ.field_75098_d) {
         if (stack.field_77994_a <= 0) {
            return new ItemStack(Items.field_151069_bo);
         }

         player.field_71071_by.func_70441_a(new ItemStack(Items.field_151069_bo));
      }

      return stack;
   }

   public int func_77626_a(ItemStack stack) {
      return 32;
   }

   public EnumAction func_77661_b(ItemStack stack) {
      return EnumAction.drink;
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      player.func_71008_a(stack, this.func_77626_a(stack));
      return stack;
   }

   @SideOnly(Side.CLIENT)
   public int func_82790_a(ItemStack stack, int pass) {
      return pass == 0 ? 6356992 : super.func_82790_a(stack, pass);
   }

   @SideOnly(Side.CLIENT)
   public boolean hasEffect(ItemStack stack, int pass) {
      return pass == 0;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_77623_v() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77617_a(int p_77617_1_) {
      return ItemPotion.func_94589_d("bottle_drinkable");
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77618_c(int damage, int pass) {
      return pass == 0 ? ItemPotion.func_94589_d("overlay") : ItemPotion.func_94589_d("bottle_drinkable");
   }

   public void func_94581_a(IIconRegister iconRegister) {
   }
}
