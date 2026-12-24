package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

public class EntitySHSpellWaveFX extends EntityFX {
   public EntitySHSpellWaveFX(Level world, double x, double y, double z, Vec3 motion, float[] color) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.motionX = motion.x * 1.5;
      this.motionY = motion.y * 1.5;
      this.motionZ = motion.z * 1.5;
      this.particleRed = color[0];
      this.particleGreen = color[1];
      this.particleBlue = color[2];
      this.particleMaxAge = 30;
      this.noClip = true;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float x = (float)(this.xo + (this.getX() - this.xo) * partialTicks - interpPosX);
      float y = (float)(this.yo + (this.getY() - this.yo) * partialTicks - interpPosY);
      float z = (float)(this.zo + (this.getZ() - this.zo) * partialTicks - interpPosZ);
      float f5 = (this.particleAge + partialTicks) / this.particleMaxAge;
      float opacity = 0.4F * FiskMath.curve(1.0F - f5);
      float radius = f5 + f5 * (1.0F + f5) * 10.0F;
      float radius1 = f5 + f5 * (1.0F + f5) * 5.0F;
      float corners = 36.0F;
      tessellator.draw();
      tessellator.startDrawingQuads();
      float[] pr = new float[]{0.0F, 0.0F};
      float[] pr1 = new float[]{0.0F, 0.0F};

      for (int i = 0; i <= corners; i++) {
         float rot = -((float)Math.toRadians(360.0F / corners * i));
         float[] r = new float[]{radius * Mth.cos(rot), radius * -Mth.sin(rot)};
         float[] r1 = new float[]{radius1 * Mth.cos(rot), radius1 * -Mth.sin(rot)};
         tessellator.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, 0.0F);
         tessellator.addVertex(r1[0], r1[1], 0.0);
         tessellator.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, opacity);
         tessellator.addVertex(r[0], r[1], 0.0);
         tessellator.addVertex(pr[0], pr[1], 0.0);
         tessellator.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, 0.0F);
         tessellator.addVertex(pr1[0], pr1[1], 0.0);
         pr = r;
         pr1 = r1;
      }

      GL11.glPushMatrix();
      GL11.glDisable(2896);
      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 32772);
      GL11.glTranslatef(x, y + this.height / 2.0F, z);
      SHRenderHelper.faceVec(
         Vec3.create(this.lastTickPosX, this.lastTickPosY, this.lastTickPosZ),
         Vec3.create(this.getX(), this.getY(), this.getZ())
      );
      SHRenderHelper.setLighting(15728880);
      tessellator.draw();
      SHRenderHelper.resetLighting();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3553);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      tessellator.startDrawingQuads();
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }

   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (++this.particleAge >= this.particleMaxAge) {
         this.discard();
      }

      this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
   }
}
