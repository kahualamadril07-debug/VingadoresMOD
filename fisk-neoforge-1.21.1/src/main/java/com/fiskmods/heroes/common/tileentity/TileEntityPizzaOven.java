package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de TileEntityPizzaOven (1.7.10): constantes/campos do renderer fiéis; cozimento na fase entity. */
public class TileEntityPizzaOven extends BlockEntity {
   public static final int INPUT = 0;
   public static final int FUEL = 1;
   public static final int INGRED1 = 2;
   public static final int INGRED2 = 3;
   public static final int INGRED3 = 4;
   public static final int INGRED4 = 5;
   public static final int[] INGREDIENTS = new int[]{2, 3, 4, 5};
   public static final int COOK_TIME = 400;
   public static final int OVERCOOK_TIME = 600;
   public static final int MAX_FUEL_AMOUNT = 8;
   public int fuelAmount;
   public int burnTime;
   public int cookTime;
   // fiel: 6 slots do original
   public final ItemStack[] inventory = new ItemStack[6];

   public TileEntityPizzaOven(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityPizzaOven"), pos, state);
   }

   public ItemStack getItemStack(int slot) {
      return this.inventory[slot];
   }
}
