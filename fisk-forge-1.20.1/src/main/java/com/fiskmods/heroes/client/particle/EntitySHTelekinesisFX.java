package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHTelekinesisFX extends EntityFX {
   private final ParticleColors colors;
   private final Entity origin;
   private final Vec3 rotation;
   private final Vec3 direction;

   public EntitySHTelekinesisFX(Level world, Entity entity, ParticleColor[] color, Vec3 vec3, Vec3 vec31) {
      super(world, entity.getX(), entity.getY(), entity.getZ(), 0.0, 0.0, 0.0);
      this.origin = entity;
      this.rotation = vec3;
      this.direction = vec31;
      this.colors = new ParticleColors(color, this.random);
      this.refreshDimensions(0.05F, 0.05F);
      this.particleScale = this.particleScale * (0.8F + this.random.nextFloat() * 0.2F);
      this.particleMaxAge = (int)(6.0 / (Math.random() * 0.4 + 0.6));
      this.noClip = true;
      this.onUpdate();
      this.particleAge--;
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      this.particleAlpha = 0.8F - (this.particleAge + ClientRenderHandler.renderTick) / this.particleMaxAge * 0.6F;
      super.renderParticle(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      float f5 = (this.particleAge + ClientRenderHandler.renderTick) / 20.0F;
      double x = this.origin.getX();
      double y = this.origin.getBoundingBox().minY + this.origin.height / 2.0F;
      double z = this.origin.getZ();
      float f7 = 0.4F;
      this.rotation.xRot((float)(this.direction.x * f7));
      this.rotation.yRot((float)(this.direction.y * f7));
      this.rotation.rotateAroundZ((float)(this.direction.z * f7));
      float f6 = 2.5F;
      x += this.rotation.x * this.origin.width / 2.0 * f6;
      y += this.rotation.y * this.origin.height / 2.0 * f6 * 0.6F;
      z += this.rotation.z * this.origin.width / 2.0 * f6;
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      float f = (float)this.particleAge / this.particleMaxAge;
      f = FiskMath.curveCrests(f * 2.0F);
      this.particleRed = this.colors.red(f);
      this.particleGreen = this.colors.green(f);
      this.particleBlue = this.colors.blue(f);
      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      if (++this.particleAge > this.particleMaxAge + 1) {
         this.discard();
      }
   }
}
