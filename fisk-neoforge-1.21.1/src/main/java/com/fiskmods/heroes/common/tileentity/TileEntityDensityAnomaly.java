package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de TileEntityDensityAnomaly (1.7.10): campos/inventário do
 * renderer fiéis; comportamento completo (gravidade/NBT/rede) na fase entity.
 */
public class TileEntityDensityAnomaly extends BlockEntity {
   public int radius;
   public float gravity;
   public float draining;
   public float prevDraining;
   public String lastInteraction;
   // fiel: 6 slots (um por direção, ordinal de ForgeDirection)
   public final ItemStack[] inventory = new ItemStack[6];

   public TileEntityDensityAnomaly(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityDensityAnomaly"), pos, state);
   }

   public ItemStack getItemStack(int slot) {
      return this.inventory[slot];
   }

   // fiel: CoreType.get(metadata) — NOTA: sem metadata no 1.21.1 (bloco sem propriedade; fase block)
   public BlockDensityAnomaly.CoreType getType() {
      return BlockDensityAnomaly.CoreType.POSITIVE;
   }
}
