package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.BlockStack;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

// fiel: ItemDisplayCase original (1.7.10) integral — tooltip, parse/gravação do casing (NBT "Case") e DisplayCase (getBounds com AABBs por camada/rotação)
// NOTA (1.21.1): field_150333_U (stone slab) -> STONE_SLAB; field_150399_cn (stained glass) -> STAINED_GLASS; Material.field_151579_a (air) -> Blocks.AIR
// NOTA (1.21.1): tooltip via appendHoverText; EnumChatFormatting -> ChatFormatting; StatCollector -> Component.translatable
public class ItemDisplayCase extends ItemUntextured {
   public ItemDisplayCase() {
      super(new Properties().stacksTo(1));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      ItemDisplayCase.DisplayCase casing = getCasing(stack);
      this.format(tooltip, casing.top, "top");
      this.format(tooltip, casing.bottom, "bottom");
      this.format(tooltip, casing.corners, "corners");
      this.format(tooltip, casing.front, "front");
      this.format(tooltip, casing.walls, "walls");
   }

   private String format(List<Component> tooltip, BlockStack stack, String s) {
      if (stack != null && stack.block != Blocks.AIR) {
         tooltip.add(
            Component.translatable(
                  "tooltip.displaycase." + s,
                  Component.literal(new ItemStack(stack.block).getHoverName().getString()).withStyle(ChatFormatting.GRAY)
               )
               .withStyle(ChatFormatting.DARK_GRAY)
         );
      }

      return null;
   }

   public static ItemDisplayCase.DisplayCase getCasing(ItemStack stack) {
      ItemDisplayCase.DisplayCase casing = new ItemDisplayCase.DisplayCase();
      if (stack != null) {
         if (isModified(stack)) {
            CompoundTag nbttagcompound = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound("Case");
            casing.setTop(BlockStack.fromString(nbttagcompound.getString("Top")));
            casing.setBottom(BlockStack.fromString(nbttagcompound.getString("Bottom")));
            casing.setCorners(BlockStack.fromString(nbttagcompound.getString("Corners")));
            casing.setFront(BlockStack.fromString(nbttagcompound.getString("Front")));
            casing.setWalls(BlockStack.fromString(nbttagcompound.getString("Walls")));
         } else {
            casing.setTop(new BlockStack(Blocks.STONE_SLAB));
            casing.setBottom(new BlockStack(Blocks.STONE_SLAB));
            casing.setCorners(new BlockStack(Blocks.STONE_SLAB));
            casing.setFront(new BlockStack(Blocks.WHITE_STAINED_GLASS));
            casing.setWalls(new BlockStack(Blocks.WHITE_STAINED_GLASS));
         }
      }

      return casing;
   }

   public static void setCasing(ItemStack stack, ItemDisplayCase.DisplayCase casing) {
      CompoundTag root = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      CompoundTag compound = new CompoundTag();
      compound.putString("Top", BlockStack.toStringSafe(casing.top));
      compound.putString("Bottom", BlockStack.toStringSafe(casing.bottom));
      compound.putString("Corners", BlockStack.toStringSafe(casing.corners));
      compound.putString("Front", BlockStack.toStringSafe(casing.front));
      compound.putString("Walls", BlockStack.toStringSafe(casing.walls));
      root.put("Case", compound);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
   }

   public static boolean isModified(ItemStack stack) {
      return stack.has(DataComponents.CUSTOM_DATA) && stack.get(DataComponents.CUSTOM_DATA).copyTag().contains("Case", 10);
   }

   // fiel: DisplayCase original — campos, copy/setters, hasBaseplate, getBounds (AABBs top/bottom/corners/front/walls por rotação) e equals
   public static class DisplayCase {
      public BlockStack top;
      public BlockStack bottom;
      public BlockStack corners;
      public BlockStack front;
      public BlockStack walls;

      public DisplayCase() {
         this.setBottom(new BlockStack(Blocks.STONE_SLAB));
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
         return this.bottom != null && this.bottom.block != Blocks.AIR;
      }

      public Map<List<AABB>, BlockStack> getBounds(int metadata) {
         Map<List<AABB>, BlockStack> map = new LinkedHashMap<List<AABB>, BlockStack>();
         List<AABB> topList = new LinkedList<AABB>();
         List<AABB> bottomList = new LinkedList<AABB>();
         List<AABB> cornersList = new LinkedList<AABB>();
         List<AABB> frontList = new LinkedList<AABB>();
         List<AABB> wallsList = new LinkedList<AABB>();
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
               topList.add(new AABB(0.0, maxY - f, 0.0, 1.0, maxY, 1.0));
            } else {
               bottomList.add(new AABB(0.0, minY, 0.0, 1.0, minY + f, 1.0));
            }

            minY += i == 0 ? f : 0.0F;
            maxY -= i == 1 ? f : 0.0F;
            int index = rotation / 2;
            @SuppressWarnings("unchecked")
            List<AABB>[] alist = rotation % 2 == 0 ? new List[]{frontList, wallsList, wallsList, wallsList} : new List[]{frontList, wallsList, wallsList, frontList};
            alist[(index + 0) % 4].add(new AABB(f, minY, 1.0F - thickness, 1.0F - f, maxY, 1.0));
            alist[(index + 1) % 4].add(new AABB(1.0F - thickness, minY, f, 1.0, maxY, 1.0F - f));
            alist[(index + 2) % 4].add(new AABB(f, minY, 0.0, 1.0F - f, maxY, thickness));
            alist[(index + 3) % 4].add(new AABB(0.0, minY, f, thickness, maxY, 1.0F - f));
            alist = rotation % 2 == 1
               ? new List[]{frontList, cornersList, cornersList, cornersList}
               : new List[]{cornersList, cornersList, cornersList, cornersList};
            alist[(index + 0) % 4].add(new AABB(0.0, minY, 1.0F - f, f, maxY, 1.0));
            alist[(index + 1) % 4].add(new AABB(1.0F - f, minY, 1.0F - f, 1.0, maxY, 1.0));
            alist[(index + 2) % 4].add(new AABB(1.0F - f, minY, 0.0, 1.0, maxY, f));
            alist[(index + 3) % 4].add(new AABB(0.0, minY, 0.0, f, maxY, f));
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
