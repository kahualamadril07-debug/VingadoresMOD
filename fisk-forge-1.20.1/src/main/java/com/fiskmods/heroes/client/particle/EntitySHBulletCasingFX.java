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
   public float yRot;
   public float yRotO;
   public float xRot;
   public float xRotO;
   public float rotYaw;
   public float rotPitch;
   public final ResourceLocation textureLocation;

   public EntitySHBulletCasingFX(
      Entity entity, ResourceLocation location, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
   ) {
      super(entity.level, x, y, z, xSpeed, ySpeed, zSpeed);
      this.yRotO = this.yRot = entity.yRot;
      this.xRotO = this.xRot = entity.xRot;
      this.textureLocation = location;
      this.particleScale = 0.75F;
      this.particleMaxAge = 40;
      this.particleGravity = 2.0F;
      this.rotYaw = this.random.nextFloat() * 2.0F - 1.0F;
      this.rotPitch = this.random.nextFloat() * 2.0F - 1.0F;
      float f = Math.max(Math.abs(this.rotYaw), Math.abs(this.rotPitch));
      this.rotYaw /= f;
      this.rotPitch /= f;
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
      Entity entity = Minecraft.getInstance().renderViewEntity;
      EntityFX.interpPosX = entity.lastTickPosX + (entity.getX() - entity.lastTickPosX) * partialTicks;
      EntityFX.interpPosY = entity.lastTickPosY + (entity.getY() - entity.lastTickPosY) * partialTicks;
      EntityFX.interpPosZ = entity.lastTickPosZ + (entity.getZ() - entity.lastTickPosZ) * partialTicks;
      float x = (float)(SHRenderHelper.interpolate(this.getX(), this.xo) - interpPosX);
      float y = (float)(SHRenderHelper.interpolate(this.getY(), this.yo) - interpPosY);
      float z = (float)(SHRenderHelper.interpolate(this.getZ(), this.zo) - interpPosZ);
      RenderHelper.enableStandardItemLighting();
      SHRenderHelper.setLighting(this.getBrightnessForRender(partialTicks));
      GL11.glEnable(32826);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y - 0.08F, z);
      GL11.glRotatef(this.yRotO + (this.yRot - this.yRotO) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.xRotO + (this.xRot - this.xRotO) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glScalef(this.particleScale, this.particleScale, this.particleScale);
      Minecraft.getInstance().getTextureManager().bindTexture(this.textureLocation);
      MODEL.render(0.0625F);
      SHRenderHelper.resetLighting();
      RenderHelper.disableStandardItemLighting();
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   public void onUpdate() {
      super.onUpdate();
      this.yRotO = this.yRot;
      this.xRotO = this.xRot;
      if (this.onGround) {
         double d = 0.6;
         this.getDeltaMovement().x *= d;
         this.getDeltaMovement().z *= d;
      } else {
         float f = 40.0F;
         this.yRot = this.yRot + this.rotYaw * f;
         this.xRot = this.xRot + this.rotPitch * f;
         f = 0.9F;
         this.yRot *= f;
         this.xRot *= f;
      }
   }
}
