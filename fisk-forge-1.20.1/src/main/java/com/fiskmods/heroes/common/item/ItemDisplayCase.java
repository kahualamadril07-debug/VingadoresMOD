package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.BlockStack;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;

public class ItemDisplayCase extends ItemUntextured {
   public ItemDisplayCase() {
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      ItemDisplayCase.DisplayCase casing = getCasing(stack);
      this.format(list, casing.top, "top");
      this.format(list, casing.bottom, "bottom");
      this.format(list, casing.corners, "corners");
      this.format(list, casing.front, "front");
      this.format(list, casing.walls, "walls");
   }

   private String format(List list, BlockStack stack, String s) {
      if (stack != null && stack.block.defaultBlockState() != Material.air) {
         list.add(
            EnumChatFormatting.DARK_GRAY
               + Language.translateToLocalFormatted(
                  "tooltip.displayCase." + s,
                  new Object[]{EnumChatFormatting.GRAY + new ItemStack(stack.block, 1, stack.metadata).getHoverName() + EnumChatFormatting.DARK_GRAY}
               )
         );
      }

      return null;
   }

   public static ItemDisplayCase.DisplayCase getCasing(ItemStack stack) {
      ItemDisplayCase.DisplayCase casing = new ItemDisplayCase.DisplayCase();
      if (stack != null) {
         if (isModified(stack)) {
            CompoundTag nbttagcompound = stack.getTagCompound().getCompound("Case");
            casing.setTop(BlockStack.fromString(nbttagcompound.getString("Top")));
            casing.setBottom(BlockStack.fromString(nbttagcompound.getString("Bottom")));
            casing.setCorners(BlockStack.fromString(nbttagcompound.getString("Corners")));
            casing.setFront(BlockStack.fromString(nbttagcompound.getString("Front")));
            casing.setWalls(BlockStack.fromString(nbttagcompound.getString("Walls")));
         } else {
            casing.setTop(new BlockStack(Blocks.stone_slab));
            casing.setBottom(new BlockStack(Blocks.stone_slab));
            casing.setCorners(new BlockStack(Blocks.stone_slab));
            casing.setFront(new BlockStack(Blocks.stained_glass));
            casing.setWalls(new BlockStack(Blocks.stained_glass));
         }
      }

      return casing;
   }

   public static void setCasing(ItemStack stack, ItemDisplayCase.DisplayCase casing) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      CompoundTag compound = new CompoundTag();
      compound.putString("Top", BlockStack.toStringSafe(casing.top));
      compound.putString("Bottom", BlockStack.toStringSafe(casing.bottom));
      compound.putString("Corners", BlockStack.toStringSafe(casing.corners));
      compound.putString("Front", BlockStack.toStringSafe(casing.front));
      compound.putString("Walls", BlockStack.toStringSafe(casing.walls));
      stack.getTagCompound().put("Case", compound);
   }

   public static boolean isModified(ItemStack stack) {
      return stack.hasTagCompound() && stack.getTagCompound().contains("Case", 10);
   }

   public static class DisplayCase {
      public BlockStack top;
      public BlockStack bottom;
      public BlockStack corners;
      public BlockStack front;
      public BlockStack walls;

      public DisplayCase() {
         this.setBottom(new BlockStack(Blocks.stone_slab));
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
         return this.bottom != null && this.bottom.block != Blocks.air;
      }

      public Map<List<AABB>, BlockStack> getBounds(int metadata) {
         Map<List<AABB>, BlockStack> map = new LinkedHashMap<>();
         List<AABB> topList = new LinkedList<>();
         List<AABB> bottomList = new LinkedList<>();
         List<AABB> cornersList = new LinkedList<>();
         List<AABB> frontList = new LinkedList<>();
         List<AABB> wallsList = new LinkedList<>();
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
               topList.add(AABB.getBoundingBox(0.0, maxY - f, 0.0, 1.0, maxY, 1.0));
            } else {
               bottomList.add(AABB.getBoundingBox(0.0, minY, 0.0, 1.0, minY + f, 1.0));
            }

            minY += i == 0 ? f : 0.0F;
            maxY -= i == 1 ? f : 0.0F;
            int index = rotation / 2;
            List[] alist = rotation % 2 == 0 ? new List[]{frontList, wallsList, wallsList, wallsList} : new List[]{frontList, wallsList, wallsList, frontList};
            alist[(index + 0) % 4].add(AABB.getBoundingBox(f, minY, 1.0F - thickness, 1.0F - f, maxY, 1.0));
            alist[(index + 1) % 4].add(AABB.getBoundingBox(1.0F - thickness, minY, f, 1.0, maxY, 1.0F - f));
            alist[(index + 2) % 4].add(AABB.getBoundingBox(f, minY, 0.0, 1.0F - f, maxY, thickness));
            alist[(index + 3) % 4].add(AABB.getBoundingBox(0.0, minY, f, thickness, maxY, 1.0F - f));
            alist = rotation % 2 == 1
               ? new List[]{frontList, cornersList, cornersList, cornersList}
               : new List[]{cornersList, cornersList, cornersList, cornersList};
            alist[(index + 0) % 4].add(AABB.getBoundingBox(0.0, minY, 1.0F - f, f, maxY, 1.0));
            alist[(index + 1) % 4].add(AABB.getBoundingBox(1.0F - f, minY, 1.0F - f, 1.0, maxY, 1.0));
            alist[(index + 2) % 4].add(AABB.getBoundingBox(1.0F - f, minY, 0.0, 1.0, maxY, f));
            alist[(index + 3) % 4].add(AABB.getBoundingBox(0.0, minY, 0.0, f, maxY, f));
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
