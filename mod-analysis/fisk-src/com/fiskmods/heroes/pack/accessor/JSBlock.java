package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

@Accessor
public class JSBlock {
   public static final JSBlock EMPTY = new JSBlock.Empty();
   private final World world;
   private final Block block;
   private final int x;
   private final int y;
   private final int z;
   private int metadata = -1;

   private JSBlock(World world, Block block, int x, int y, int z) {
      this.world = world;
      this.block = block;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public static JSBlock wrap(World world, int x, int y, int z) {
      if (world == null) {
         return EMPTY;
      }

      Block block = world.func_147439_a(x, y, z);
      return block != Blocks.field_150350_a ? new JSBlock(world, block, x, y, z) : EMPTY;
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
      return Block.field_149771_c.func_148750_c(this.block);
   }

   @Accessor.Desc("Gets the metadata of this block.")
   public int metadata() {
      if (this.metadata == -1) {
         this.metadata = this.world.func_72805_g(this.x, this.y, this.z);
      }

      return this.metadata;
   }

   @Accessor.Desc("Gets the hardness of this block, i.e. a value representing how long it takes to be mined.")
   public float hardness() {
      return this.block.func_149712_f(this.world, this.x, this.y, this.z);
   }

   @Accessor.Desc("Checks if this block is solid, i.e. it can be collided with.")
   public boolean isSolid() {
      return this.block.func_149668_a(this.world, this.x, this.y, this.z) != null;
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
            this.block.func_149650_a(meta, this.world.field_73012_v, 0),
            this.block.quantityDropped(meta, 0, this.world.field_73012_v),
            this.block.func_149692_a(meta)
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
