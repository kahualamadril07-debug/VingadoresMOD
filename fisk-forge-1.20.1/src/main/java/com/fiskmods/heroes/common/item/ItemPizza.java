package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class ItemPizza extends BlockItem implements IAnimatedItem {
   public static final String TAG_PIZZA = "Pizza";
   public final boolean isBoxed;

   public ItemPizza(Block block, boolean boxed) {
      super(block);
      this.isBoxed = boxed;
      this.setMaxStackSize(this.isBoxed ? 4 : 1);
      this.setHasSubtypes(true);
      this.setMaxDurability(0);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.PIZZA;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void applyItemAnimations(
      ModelBiped model,
      LivingEntity entity,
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
      model.bipedRightArm.rotateAngleX -= (float) (Math.PI / 10);
   }

   public String getUnlocalizedName(ItemStack stack) {
      String s = super.getUnlocalizedName(stack);
      return this.isBoxed && stack.getMetadata() > 7 ? s + ".empty" : s;
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, Player player, List list, boolean advancedTooltips) {
      Pizza pizza = get(stack);
      if (pizza != null) {
         pizza.addInformation(list);
      }
   }

   public boolean onItemUse(ItemStack stack, Player player, Level world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      Block block = world.getBlock(x, y, z);
      if (block == Blocks.snow_layer && (world.getBlockMetadata(x, y, z) & 7) < 1) {
         side = 1;
      } else if (block != Blocks.vine && block != Blocks.tallgrass && block != Blocks.deadbush) {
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

      if (!player.canPlayerEdit(x, y, z, side, stack)) {
         return false;
      }

      if (stack.stackSize == 0) {
         return false;
      }

      if (world.canPlaceEntityOnSide(this.blockInstance, x, y, z, false, side, null, stack)) {
         int i = this.blockInstance.onBlockPlaced(world, x, y, z, side, hitX, hitY, hitZ, 0);
         if (world.setBlock(x, y, z, this.blockInstance, i, 3)) {
            if (world.getBlock(x, y, z) == this.blockInstance) {
               this.blockInstance.onBlockPlacedBy(world, x, y, z, player, stack);
               this.blockInstance.onPostBlockPlaced(world, x, y, z, i);
            }

            world.playSoundEffect(
               x + 0.5F,
               y + 0.5F,
               z + 0.5F,
               this.blockInstance.stepSound.getPlaceSound(),
               (this.blockInstance.stepSound.getVolume() + 1.0F) / 2.0F,
               this.blockInstance.stepSound.getFrequency() * 0.8F
            );
            stack.stackSize--;
         }
      }

      return true;
   }

   public static Pizza get(ItemStack stack) {
      return stack.hasTagCompound() ? Pizza.readFromNBT(stack.getTagCompound().getCompoundTag("Pizza")) : null;
   }

   public static ItemStack set(ItemStack stack, Pizza pizza) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setTag("Pizza", pizza.writeToNBT(new CompoundTag()));
      return stack;
   }
}
