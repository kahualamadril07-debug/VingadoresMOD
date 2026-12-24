package com.fiskmods.heroes.client.particle;

import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.heroes.client.compat.TextureMap;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class EntitySHBarrierFX extends EntitySHTexturedFX {
   public EntitySHBarrierFX(Level world, double x, double y, double z) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.particleScale = 5.0F;
      this.particleMaxAge = 60;
      this.xo = x;
      this.yo = y;
      this.zo = z;
      IIcon icon = FTBlocks.barrier.getIcon(0, 0);
      this.minU = icon.getMinU();
      this.maxU = icon.getMaxU();
      this.minV = icon.getMinV();
      this.maxV = icon.getMaxV();
   }

   @Override
   public ResourceLocation getTexture() {
      return TextureMap.locationBlocksTexture;
   }

   public void onUpdate() {
      if (++this.particleAge >= this.particleMaxAge) {
         this.discard();
      } else {
         int x = Mth.floor(this.getX());
         int y = Mth.floor(this.getY());
         int z = Mth.floor(this.getZ());
         if (this.level.getBlockState(x, y, z) != FTBlocks.barrier) {
            this.discard();
         }
      }
   }
}
