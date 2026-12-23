package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.BlockStack;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

public class ItemDisplayCase extends ItemUntextured {
   public ItemDisplayCase() {
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      ItemDisplayCase.DisplayCase casing = getCasing(stack);
      this.format(list, casing.top, "top");
      this.format(list, casing.bottom, "bottom");
      this.format(list, casing.corners, "corners");
      this.format(list, casing.front, "front");
      this.format(list, casing.walls, "walls");
   }

   private String format(List list, BlockStack stack, String s) {
      if (stack != null && stack.block.func_149688_o() != Material.field_151579_a) {
         list.add(
            EnumChatFormatting.DARK_GRAY
               + StatCollector.func_74837_a(
                  "tooltip.displayCase." + s,
                  new Object[]{EnumChatFormatting.GRAY + new ItemStack(stack.block, 1, stack.metadata).func_82833_r() + EnumChatFormatting.DARK_GRAY}
               )
         );
      }

      return null;
   }

   public static ItemDisplayCase.DisplayCase getCasing(ItemStack stack) {
      ItemDisplayCase.DisplayCase casing = new ItemDisplayCase.DisplayCase();
      if (stack != null) {
         if (isModified(stack)) {
            NBTTagCompound nbttagcompound = stack.func_77978_p().func_74775_l("Case");
            casing.setTop(BlockStack.fromString(nbttagcompound.func_74779_i("Top")));
            casing.setBottom(BlockStack.fromString(nbttagcompound.func_74779_i("Bottom")));
            casing.setCorners(BlockStack.fromString(nbttagcompound.func_74779_i("Corners")));
            casing.setFront(BlockStack.fromString(nbttagcompound.func_74779_i("Front")));
            casing.setWalls(BlockStack.fromString(nbttagcompound.func_74779_i("Walls")));
         } else {
            casing.setTop(new BlockStack(Blocks.field_150333_U));
            casing.setBottom(new BlockStack(Blocks.field_150333_U));
            casing.setCorners(new BlockStack(Blocks.field_150333_U));
            casing.setFront(new BlockStack(Blocks.field_150399_cn));
            casing.setWalls(new BlockStack(Blocks.field_150399_cn));
         }
      }

      return casing;
   }

   public static void setCasing(ItemStack stack, ItemDisplayCase.DisplayCase casing) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      NBTTagCompound compound = new NBTTagCompound();
      compound.func_74778_a("Top", BlockStack.toStringSafe(casing.top));
      compound.func_74778_a("Bottom", BlockStack.toStringSafe(casing.bottom));
      compound.func_74778_a("Corners", BlockStack.toStringSafe(casing.corners));
      compound.func_74778_a("Front", BlockStack.toStringSafe(casing.front));
      compound.func_74778_a("Walls", BlockStack.toStringSafe(casing.walls));
      stack.func_77978_p().func_74782_a("Case", compound);
   }

   public static boolean isModified(ItemStack stack) {
      return stack.func_77942_o() && stack.func_77978_p().func_150297_b("Case", 10);
   }

   public static class DisplayCase {
      public BlockStack top;
      public BlockStack bottom;
      public BlockStack corners;
      public BlockStack front;
      public BlockStack walls;

      public DisplayCase() {
         this.setBottom(new BlockStack(Blocks.field_150333_U));
      }

      public ItemDisplayCase.DisplayCase copy() {
         return new ItemDisplayCase.DisplayCase().setTop(this.top).setBottom(this.bottom).setCorners(this.corners).setFront(this.front).setWalls(this.walls);
      }

      public ItemDisplayCase.DisplayCase setTop(BlockStack stack) {
         this.top = stack;
         return this;
      }

      public ItemDisplayCase.DisplayCase setBottom(BlockStack stack) {
         this.bottom = stack;
         return this;
      }

      public ItemDisplayCase.DisplayCase setCorners(BlockStack stack) {
         this.corners = stack;
         return this;
      }

      public ItemDisplayCase.DisplayCase setFront(BlockStack stack) {
         this.front = stack;
         return this;
      }

      public ItemDisplayCase.DisplayCase setWalls(BlockStack stack) {
         this.walls = stack;
         return this;
      }

      public boolean hasBaseplate() {
         return this.bottom != null && this.bottom.block != Blocks.field_150350_a;
      }

      public Map<List<AxisAlignedBB>, BlockStack> getBounds(int metadata) {
         Map<List<AxisAlignedBB>, BlockStack> map = new LinkedHashMap<>();
         List<AxisAlignedBB> topList = new LinkedList<>();
         List<AxisAlignedBB> bottomList = new LinkedList<>();
         List<AxisAlignedBB> cornersList = new LinkedList<>();
         List<AxisAlignedBB> frontList = new LinkedList<>();
         List<AxisAlignedBB> wallsList = new LinkedList<>();
         int rotation = metadata % 8;
         float thickness = 0.015625F;
         float f = 0.0625F;

         for (int i = 0; i < 2; i++) {
            float minY = metadata < 8 ? i : i - 1;
            float maxY = metadata < 8 ? i + 1 : i;
            if (!this.hasBaseplate()) {
               if (i == 1) {
                  maxY -= f;
               } else {
                  minY -= f;
               }
            }

            if (i == 1) {
               topList.add(AxisAlignedBB.func_72330_a(0.0, maxY - f, 0.0, 1.0, maxY, 1.0));
            } else {
               bottomList.add(AxisAlignedBB.func_72330_a(0.0, minY, 0.0, 1.0, minY + f, 1.0));
            }

            minY += i == 0 ? f : 0.0F;
            maxY -= i == 1 ? f : 0.0F;
            int index = rotation / 2;
            List[] alist = rotation % 2 == 0 ? new List[]{frontList, wallsList, wallsList, wallsList} : new List[]{frontList, wallsList, wallsList, frontList};
            alist[(index + 0) % 4].add(AxisAlignedBB.func_72330_a(f, minY, 1.0F - thickness, 1.0F - f, maxY, 1.0));
            alist[(index + 1) % 4].add(AxisAlignedBB.func_72330_a(1.0F - thickness, minY, f, 1.0, maxY, 1.0F - f));
            alist[(index + 2) % 4].add(AxisAlignedBB.func_72330_a(f, minY, 0.0, 1.0F - f, maxY, thickness));
            alist[(index + 3) % 4].add(AxisAlignedBB.func_72330_a(0.0, minY, f, thickness, maxY, 1.0F - f));
            alist = rotation % 2 == 1
               ? new List[]{frontList, cornersList, cornersList, cornersList}
               : new List[]{cornersList, cornersList, cornersList, cornersList};
            alist[(index + 0) % 4].add(AxisAlignedBB.func_72330_a(0.0, minY, 1.0F - f, f, maxY, 1.0));
            alist[(index + 1) % 4].add(AxisAlignedBB.func_72330_a(1.0F - f, minY, 1.0F - f, 1.0, maxY, 1.0));
            alist[(index + 2) % 4].add(AxisAlignedBB.func_72330_a(1.0F - f, minY, 0.0, 1.0, maxY, f));
            alist[(index + 3) % 4].add(AxisAlignedBB.func_72330_a(0.0, minY, 0.0, f, maxY, f));
         }

         map.put(topList, this.top);
         map.put(bottomList, this.bottom);
         map.put(cornersList, this.corners);
         map.put(frontList, this.front);
         map.put(wallsList, this.walls);
         return map;
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         }

         if (!(obj instanceof ItemDisplayCase.DisplayCase)) {
            return false;
         }

         ItemDisplayCase.DisplayCase other = (ItemDisplayCase.DisplayCase)obj;
         return Objects.equals(this.bottom, other.bottom)
            && Objects.equals(this.corners, other.corners)
            && Objects.equals(this.front, other.front)
            && Objects.equals(this.top, other.top)
            && Objects.equals(this.walls, other.walls);
      }

      private boolean matching(BlockStack stack1, BlockStack stack2) {
         if (stack1 == null && stack2 == null) {
            return true;
         } else {
            return stack1 != null ? stack1.equals(stack2) : false;
         }
      }
   }
}
