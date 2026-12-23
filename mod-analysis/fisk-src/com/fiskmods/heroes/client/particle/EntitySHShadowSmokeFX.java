package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHShadowSmokeFX extends EntitySHCloudSmokeFX {
   private static final ParticleColor[] COLOR = new ParticleColor[]{
      new ParticleColor(0.1F, 0.1F), new ParticleColor(0.1F, 0.1F), new ParticleColor(0.12F, 0.12F)
   };

   public EntitySHShadowSmokeFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, COLOR, x, y, z, motionX, motionY, motionZ);
      this.field_70544_f = (float)(this.field_70544_f * 0.25);
      this.field_70159_w *= 0.25;
      this.field_70181_x *= 0.25;
      this.field_70179_y *= 0.25;
   }
}
