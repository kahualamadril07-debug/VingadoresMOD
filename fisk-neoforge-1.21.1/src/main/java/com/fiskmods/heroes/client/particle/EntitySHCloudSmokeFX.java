package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHCloudSmokeFX extends EntitySHSmokeFX {
   protected ParticleColors colors;

   public EntitySHCloudSmokeFX(ClientLevel level, ParticleColor[] color, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.quadSize = this.random.nextFloat() * 4.0F + 2.0F;
      this.lifetime = (int)(14.0 / (this.random.nextFloat() * 0.5 + 0.5)) + 2;
      this.colors = new ParticleColors(color, this.random);
      this.noClip = false; this.hasPhysics = !false;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age > this.lifetime) {
         this.remove();
      }

      float f = (this.age + ClientRenderHandler.renderTick) / this.lifetime;
      f = FiskMath.curveCrests(f * 2.0F);
      this.rCol = this.colors.red(f);
      this.gCol = this.colors.green(f);
      this.bCol = this.colors.blue(f);
      this.setSpriteFromAtlas(7 - this.age * 8 / this.lifetime);
      this.move(this.xd, this.yd, this.zd);
      double d = 0.9;
      this.xd *= d;
      this.yd *= d;
      this.zd *= d;
      if (this.onGround) {
         this.xd *= 0.7;
         this.zd *= 0.7;
      }
   }
}
