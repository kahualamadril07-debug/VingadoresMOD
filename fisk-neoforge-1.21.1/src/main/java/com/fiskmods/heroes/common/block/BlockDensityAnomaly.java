package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockDensityAnomaly (1.7.10): inquebravel (hardness -1 fiel), resistance 6000000 fiel. */
public class BlockDensityAnomaly extends BaseEntityBlock {
   public BlockDensityAnomaly() {
      super(Material.props(Material.rock, -1.0F, 6000000.0F, -1.0F, Material.SOUND_METAL));
   }

   public BlockDensityAnomaly(float hardness, float resistance) {
      super(Material.props(Material.rock, hardness, resistance, -1.0F, Material.SOUND_METAL));
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityDensityAnomaly(pos, state);
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockDensityAnomaly> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockDensityAnomaly());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }

   // fiel: passe do renderizador TESR (RenderDensityAnomaly alterna 1/0)
   public static int renderPass;

   // fiel: tipo do núcleo por metadata (get() com fallback POSITIVE)
   public enum CoreType {
      POSITIVE(false),
      NEGATIVE(true),
      BLACK(false),
      WHITE(true);

      public final boolean isCollidable;

      CoreType(boolean collidable) {
         this.isCollidable = collidable;
      }

      public static CoreType get(int metadata) {
         return metadata >= 0 && metadata < values().length ? values()[metadata] : POSITIVE;
      }
   }
}
