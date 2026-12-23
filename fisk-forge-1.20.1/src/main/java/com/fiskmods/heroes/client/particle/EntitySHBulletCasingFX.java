package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.model.ModelBulletCasing;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class EntitySHBulletCasingFX extends EntityFX {
   private static final ModelBulletCasing MODEL = new ModelBulletCasing();
   public float rotationYaw;
   public float prevRotationYaw;
   public float rotationPitch;
   public float prevRotationPitch;
   public float rotYaw;
   public float rotPitch;
   public final ResourceLocation textureLocation;

   public EntitySHBulletCasingFX(
      Entity entity, ResourceLocation location, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed
   ) {
      super(entity.worldObj, xCoord, yCoord, zCoord, xSpeed, ySpeed, zSpeed);
      this.prevRotationYaw = this.rotationYaw = entity.rotationYaw;
      this.prevRotationPitch = this.rotationPitch = entity.rotationPitch;
      this.textureLocation = location;
      this.particleScale = 0.75F;
      this.particleMaxAge = 40;
      this.particleGravity = 2.0F;
      this.rotYaw = this.rand.nextFloat() * 2.0F - 1.0F;
      this.rotPitch = this.rand.nextFloat() * 2.0F - 1.0F;
      float f = Math.max(Math.abs(this.rotYaw), Math.abs(this.rotPitch));
      this.rotYaw /= f;
      this.rotPitch /= f;
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
      Entity entity = Minecraft.getMinecraft().renderViewEntity;
      EntityFX.interpPosX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
      EntityFX.interpPosY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
      EntityFX.interpPosZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
      float x = (float)(SHRenderHelper.interpolate(this.posX, this.prevPosX) - interpPosX);
      float y = (float)(SHRenderHelper.interpolate(this.posY, this.prevPosY) - interpPosY);
      float z = (float)(SHRenderHelper.interpolate(this.posZ, this.prevPosZ) - interpPosZ);
      RenderHelper.enableStandardItemLighting();
      SHRenderHelper.setLighting(this.getBrightnessForRender(partialTicks));
      GL11.glEnable(32826);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y - 0.08F, z);
      GL11.glRotatef(this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glScalef(this.particleScale, this.particleScale, this.particleScale);
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.textureLocation);
      MODEL.render(0.0625F);
      SHRenderHelper.resetLighting();
      RenderHelper.disableStandardItemLighting();
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   public void onUpdate() {
      super.onUpdate();
      this.prevRotationYaw = this.rotationYaw;
      this.prevRotationPitch = this.rotationPitch;
      if (this.onGround) {
         double d = 0.6;
         this.motionX *= d;
         this.motionZ *= d;
      } else {
         float f = 40.0F;
         this.rotationYaw = this.rotationYaw + this.rotYaw * f;
         this.rotationPitch = this.rotationPitch + this.rotPitch * f;
         f = 0.9F;
         this.rotationYaw *= f;
         this.rotationPitch *= f;
      }
   }
}
