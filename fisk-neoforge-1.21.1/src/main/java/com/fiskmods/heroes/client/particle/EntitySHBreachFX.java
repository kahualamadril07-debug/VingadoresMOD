package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.Vec3Container;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHBreachFX extends EntitySHFX {
   private Vec3Container origin;
   private ParticleColors colors;
   private double destX;
   private double destY;
   private double destZ;
   private float originScale;

   public EntitySHBreachFX(ClientLevel level, Vec3Container vec, ParticleColor[] color, double dx, double dy, double dz, float scale, SpriteSet sprites) {
      super(level, vec.getX(), vec.getY(), vec.getZ(), 0.0, 0.0, 0.0, sprites);
      this.lifetime = 12;
      this.noClip = true; this.hasPhysics = !true;
      this.origin = vec;
      this.xo = this.origin.getX();
      this.yo = this.origin.getY();
      this.zo = this.origin.getZ();
      this.destX = dx + this.random.nextFloat() * this.random.nextFloat() * 0.3;
      this.destY = dy + this.random.nextFloat() * this.random.nextFloat() * 0.3;
      this.destZ = dz + this.random.nextFloat() * this.random.nextFloat() * 0.3;
      this.colors = new ParticleColors(color, this.random);
      this.originScale = scale;
   }

   @Override protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override public float getQuadSize(float partialTicks) {
      return 1.0F;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      float f = (float)this.age / this.lifetime;
      f = FiskMath.curveCrests(f * 2.0F);
      this.x = this.origin.getX() + this.destX * f;
      this.y = this.origin.getY() + this.destY * f;
      this.z = this.origin.getZ() + this.destZ * f;
      this.quadSize = this.originScale * f * 3.0F;
      this.rCol = this.colors.red(f);
      this.gCol = this.colors.green(f);
      this.bCol = this.colors.blue(f);
      this.setSpriteFromAtlas(Math.round(4.0F + 3.0F * f));
      if (++this.age > this.lifetime + 1) {
         this.remove();
      }
   }
}
