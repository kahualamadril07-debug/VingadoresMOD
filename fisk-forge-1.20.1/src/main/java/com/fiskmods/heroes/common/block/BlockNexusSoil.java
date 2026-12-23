package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockRandomized;
import com.fiskmods.heroes.client.sound.SHSounds;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;

public class BlockNexusSoil extends BlockSH {
   public BlockNexusSoil() {
      super(Material.grass);
      this.setStepSound(Block.soundTypeGravel);
      this.setHarvestLevel("shovel", 2);
   }

   public int getRenderShape() {
      return RenderBlockRandomized.RENDER_ID;
   }

   public AABB getCollisionShape(Level world, int x, int y, int z) {
      float f = 0.75F;
      return AABB.getBoundingBox(x, y, z, x + 1, y + 1 - f, z + 1);
   }

   public void entityInside(Level world, int x, int y, int z, Entity entity) {
      double d = 0.75;
      entity.motionX = entity.getDeltaMovement().x + (world.random.nextFloat() * 2.0F - 1.0F) * d;
      entity.motionZ = entity.getDeltaMovement().z + (world.random.nextFloat() * 2.0F - 1.0F) * d;
      entity.getDeltaMovement().y -= 100.0;
      entity.setInWeb();
      if (!world.isClientSide && world.isEmptyBlock(x, y + 1, z)) {
         world.setBlock(x, y + 1, z, Blocks.fire);
         world.playSound(x + 0.5, y + 0.5, z + 0.5, SHSounds.BLOCK_NEXUSSOIL_IGNITE.toString(), 1.0F, 1.0F);
      }
   }

   public int quantityDropped(Random random) {
      return 0;
   }
}
