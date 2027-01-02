package com.fiskmods.fisktag.common.block;

import com.fiskmods.heroes.client.particle.SHParticleType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.util.RandomSource;

/** Port fiel de BlockBarrier (1.7.10): campo de forca invisivel e inquebravel.
 *  NOTA (1.21.1): getRenderType/getRenderBlockPass sem equivalente (modelo/render via assets);
 *  a particula ao segurar o bloco fica no helper de cliente (molde AbstractMessage). */
public class BlockBarrier extends Block {
   public BlockBarrier() {
      super(
         Block.Properties.of()
            .mapColor(MapColor.NONE)
            .strength(-1.0F, 6000000.0F)
            .noOcclusion()
            .noLootTable()
      );
   }

   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (FMLEnvironment.dist == Dist.CLIENT) {
         this.animateTickClient(level, pos);
      }
   }

   @OnlyIn(Dist.CLIENT)
   private void animateTickClient(Level level, BlockPos pos) {
      if (net.minecraft.client.Minecraft.getInstance().player != null) {
         Player player = net.minecraft.client.Minecraft.getInstance().player;
         if (player.getMainHandItem().getItem() == Item.byBlock(this)) {
            SHParticleType.BARRIER.spawn(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
         }
      }
   }

}
