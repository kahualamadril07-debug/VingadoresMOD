package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de TileEntitySuitFabricator (1.7.10): campos do renderer fiéis.
 * NOTA: getResult/getPrintProgress dependem do sistema de impressão/heróis
 * (lote entity) — o renderer adia a seção do fake player com NOTA.
 */
public class TileEntitySuitFabricator extends BlockEntity {
   public static final int SLOT_DRIVE = 10;
   public static final int SLOT_CORE = 11;
   public static final int SLOTS_OUTPUT = 12;
   public static final int MAX_PRINT_TIME = 1200;
   public boolean isPrinting;
   public boolean prevIsPrinting;
   public int printTime;
   public float warmup;
   public float prevWarmup;
   public int redstonePower;
   public boolean hasPlayedSound;

   public TileEntitySuitFabricator(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntitySuitFabricator"), pos, state);
   }

   // fiel: bloco == cosmicFabricator
   public boolean isCosmic() {
      return this.getBlockState().getBlock() == ModBlocks.cosmicFabricator;
   }
}
