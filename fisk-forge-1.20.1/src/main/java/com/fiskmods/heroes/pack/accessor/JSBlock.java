package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

@Accessor
public class JSBlock {
   public static final JSBlock EMPTY = new JSBlock.Empty();
   private final Level world;
   private final Block block;
   private final int x;
   private final int y;
   private final int z;
   private int metadata = -1;

   private JSBlock(Level world, Block block, int x, int y, int z) {
      this.world = world;
      this.block = block;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public static JSBlock wrap(Level world, int x, int y, int z) {
      if (world == null) {
         return EMPTY;
      }

      Block block = world.getBlock(x, y, z);
      return block != Blocks.air ? new JSBlock(world, block, x, y, z) : EMPTY;
   }

   @Accessor.ParamNames("block")
   @Accessor.Desc("Checks if this block is the same type and metadata as the specified block.")
   public boolean matches(JSBlock t) {
      return this.block == t.block && this.metadata() == t.metadata();
   }

   @Accessor.Desc("Checks if this block doesn't exist or is an air block.")
   public boolean isEmpty() {
      return false;
   }

   @Accessor.Desc("Gets the registry name of this block.")
   public String name() {
      return Block.blockRegistry.getNameForObject(this.block);
   }

   @Accessor.Desc("Gets the metadata of this block.")
   public int metadata() {
      if (this.metadata == -1) {
         this.metadata = this.world.getBlockMetadata(this.x, this.y, this.z);
      }

      return this.metadata;
   }

   @Accessor.Desc("Gets the hardness of this block, i.e. a value representing how long it takes to be mined.")
   public float hardness() {
      return this.block.getBlockHardness(this.world, this.x, this.y, this.z);
   }

   @Accessor.Desc("Checks if this block is solid, i.e. it can be collided with.")
   public boolean isSolid() {
      return this.block.getCollisionBoundingBoxFromPool(this.world, this.x, this.y, this.z) != null;
   }

   @Accessor.Desc("Gets this block in item form, as it would appear in an inventory.")
   public JSItem item() {
      return JSItem.wrap(new ItemStack(this.block));
   }

   @Accessor.Desc("Gets the item that this block will drop when mined.")
   public JSItem itemDropped() {
      int meta = this.metadata();
      return JSItem.wrap(
         new ItemStack(
            this.block.getItemDropped(meta, this.world.rand, 0),
            this.block.quantityDropped(meta, 0, this.world.rand),
            this.block.damageDropped(meta)
         )
      );
   }

   @Override
   public String toString() {
      return this.name() + "@" + this.metadata();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof String && this.name().equals(obj) ? true : this.toString().equals(String.valueOf(obj));
      }
   }

   private static class Empty extends JSBlock {
      public Empty() {
         super(null, null, 0, 0, 0);
      }

      @Override
      public boolean matches(JSBlock t) {
         return t == EMPTY;
      }

      @Override
      public boolean isEmpty() {
         return true;
      }

      @Override
      public String name() {
         return "minecraft:air";
      }

      @Override
      public int metadata() {
         return 0;
      }

      @Override
      public float hardness() {
         return 0.0F;
      }

      @Override
      public boolean isSolid() {
         return false;
      }

      @Override
      public JSItem item() {
         return JSItem.EMPTY;
      }

      @Override
      public JSItem itemDropped() {
         return JSItem.EMPTY;
      }
   }
}
