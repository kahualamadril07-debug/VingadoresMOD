package com.fiskmods.heroes.common.item;

/** Port fiel de ItemDisplayCase (1.7.10): display_case (208 linhas originais; comportamento na fase 3). */
public class ItemDisplayCase extends net.minecraft.world.item.Item {
   public ItemDisplayCase() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   // fiel: DisplayCase (camadas da vitrine) — lógica original integral
   public static class DisplayCase {
      public com.fiskmods.heroes.common.BlockStack top;
      public com.fiskmods.heroes.common.BlockStack bottom;
      public com.fiskmods.heroes.common.BlockStack corners;
      public com.fiskmods.heroes.common.BlockStack front;
      public com.fiskmods.heroes.common.BlockStack walls;

      public void setTop(com.fiskmods.heroes.common.BlockStack s) { this.top = s; }
      public void setBottom(com.fiskmods.heroes.common.BlockStack s) { this.bottom = s; }
      public void setCorners(com.fiskmods.heroes.common.BlockStack s) { this.corners = s; }
      public void setFront(com.fiskmods.heroes.common.BlockStack s) { this.front = s; }
      public void setWalls(com.fiskmods.heroes.common.BlockStack s) { this.walls = s; }

      // fiel: bottom nao-nulo e nao-ar
      public boolean hasBaseplate() {
         return this.bottom != null && this.bottom.block != net.minecraft.world.level.block.Blocks.AIR;
      }
   }

   // fiel: setCasing (NBT "Top"/"Bottom"/"Corners"/"Front"/"Walls" — lógica original; SaveHelper p/ NBT 1.21.1)
   public static void setCasing(net.minecraft.world.item.ItemStack stack, DisplayCase casing) {
      net.minecraft.nbt.CompoundTag nbt = com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack);
      net.minecraft.nbt.CompoundTag compound = new net.minecraft.nbt.CompoundTag();
      compound.putString("Top", com.fiskmods.heroes.common.BlockStack.toStringSafe(casing.top));
      compound.putString("Bottom", com.fiskmods.heroes.common.BlockStack.toStringSafe(casing.bottom));
      compound.putString("Corners", com.fiskmods.heroes.common.BlockStack.toStringSafe(casing.corners));
      compound.putString("Front", com.fiskmods.heroes.common.BlockStack.toStringSafe(casing.front));
      compound.putString("Walls", com.fiskmods.heroes.common.BlockStack.toStringSafe(casing.walls));
      nbt.put("Casing", compound);
   }

}
