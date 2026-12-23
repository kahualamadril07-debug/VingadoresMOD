package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.level.level.Level;

public interface ParticleConstructor {
   Object create(Level var1, double var2, double var4, double var6, double var8, double var10, double var12) throws Exception;

   @SideOnly(Side.CLIENT)
   default EntityFX instantiate(Level world, double x, double y, double z, double mx, double my, double mz) throws Exception {
      return (EntityFX)this.create(world, x, y, z, mx, my, mz);
   }
}
