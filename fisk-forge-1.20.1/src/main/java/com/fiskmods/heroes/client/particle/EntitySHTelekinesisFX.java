package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.particle.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHTelekinesisFX extends EntityFX {
   private final ParticleColors colors;
   private final Entity origin;
   private final Vec3 rotation;
   private final Vec3 direction;

   public EntitySHTelekinesisFX(Level world, Entity entity, ParticleColor[] color, Vec3 vec3, Vec3 vec31) {
      super(world, entity.posX, entity.posY, entity.posZ, 0.0, 0.0, 0.0);
      this.origin = entity;
      this.rotation = vec3;
      this.direction = vec31;
      this.colors = new ParticleColors(color, this.rand);
      this.setSize(0.05F, 0.05F);
      this.particleScale = this.particleScale * (0.8F + this.rand.nextFloat() * 0.2F);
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
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      float f5 = (this.particleAge + ClientRenderHandler.renderTick) / 20.0F;
      double x = this.origin.posX;
      double y = this.origin.boundingBox.minY + this.origin.height / 2.0F;
      double z = this.origin.posZ;
      float f7 = 0.4F;
      this.rotation.rotateAroundX((float)(this.direction.xCoord * f7));
      this.rotation.rotateAroundY((float)(this.direction.yCoord * f7));
      this.rotation.rotateAroundZ((float)(this.direction.zCoord * f7));
      float f6 = 2.5F;
      x += this.rotation.xCoord * this.origin.width / 2.0 * f6;
      y += this.rotation.yCoord * this.origin.height / 2.0 * f6 * 0.6F;
      z += this.rotation.zCoord * this.origin.width / 2.0 * f6;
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
         this.setDead();
      }
   }
}
