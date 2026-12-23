package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemPizza extends ItemBlock implements IAnimatedItem {
   public static final String TAG_PIZZA = "Pizza";
   public final boolean isBoxed;

   public ItemPizza(Block block, boolean boxed) {
      super(block);
      this.isBoxed = boxed;
      this.func_77625_d(this.isBoxed ? 4 : 1);
      this.func_77627_a(true);
      this.func_77656_e(0);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.PIZZA;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void applyItemAnimations(
      ModelBiped model,
      EntityLivingBase entity,
      ItemStack stack,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      float aiming
   ) {
      model.field_78112_f.field_78795_f -= (float) (Math.PI / 10);
   }

   public String func_77667_c(ItemStack stack) {
      String s = super.func_77667_c(stack);
      return this.isBoxed && stack.func_77960_j() > 7 ? s + ".empty" : s;
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean advancedTooltips) {
      Pizza pizza = get(stack);
      if (pizza != null) {
         pizza.addInformation(list);
      }
   }

   public boolean func_77648_a(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      Block block = world.func_147439_a(x, y, z);
      if (block == Blocks.field_150431_aC && (world.func_72805_g(x, y, z) & 7) < 1) {
         side = 1;
      } else if (block != Blocks.field_150395_bd && block != Blocks.field_150329_H && block != Blocks.field_150330_I) {
         if (side == 0) {
            y--;
         }

         if (side == 1) {
            y++;
         }

         if (side == 2) {
            z--;
         }

         if (side == 3) {
            z++;
         }

         if (side == 4) {
            x--;
         }

         if (side == 5) {
            x++;
         }
      }

      if (!player.func_82247_a(x, y, z, side, stack)) {
         return false;
      }

      if (stack.field_77994_a == 0) {
         return false;
      }

      if (world.func_147472_a(this.field_150939_a, x, y, z, false, side, null, stack)) {
         int i = this.field_150939_a.func_149660_a(world, x, y, z, side, hitX, hitY, hitZ, 0);
         if (world.func_147465_d(x, y, z, this.field_150939_a, i, 3)) {
            if (world.func_147439_a(x, y, z) == this.field_150939_a) {
               this.field_150939_a.func_149689_a(world, x, y, z, player, stack);
               this.field_150939_a.func_149714_e(world, x, y, z, i);
            }

            world.func_72908_a(
               x + 0.5F,
               y + 0.5F,
               z + 0.5F,
               this.field_150939_a.field_149762_H.func_150496_b(),
               (this.field_150939_a.field_149762_H.func_150497_c() + 1.0F) / 2.0F,
               this.field_150939_a.field_149762_H.func_150494_d() * 0.8F
            );
            stack.field_77994_a--;
         }
      }

      return true;
   }

   public static Pizza get(ItemStack stack) {
      return stack.func_77942_o() ? Pizza.readFromNBT(stack.func_77978_p().func_74775_l("Pizza")) : null;
   }

   public static ItemStack set(ItemStack stack, Pizza pizza) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74782_a("Pizza", pizza.writeToNBT(new NBTTagCompound()));
      return stack;
   }
}
