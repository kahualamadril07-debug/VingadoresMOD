package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHCryoSmokeFX extends EntitySHFreezeSmokeFX {
   public EntitySHCryoSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleScale = this.rand.nextFloat() * this.rand.nextFloat() * 1.0F + 1.0F;
   }
}
