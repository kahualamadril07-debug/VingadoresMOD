package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.model.ModelBulletCasing;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class EntitySHBulletCasingFX extends EntityFX {
   private static final ModelBulletCasing MODEL = new ModelBulletCasing();
   public float field_70177_z;
   public float field_70126_B;
   public float field_70125_A;
   public float field_70127_C;
   public float rotYaw;
   public float rotPitch;
   public final ResourceLocation textureLocation;

   public EntitySHBulletCasingFX(
      Entity entity, ResourceLocation location, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed
   ) {
      super(entity.field_70170_p, xCoord, yCoord, zCoord, xSpeed, ySpeed, zSpeed);
      this.field_70126_B = this.field_70177_z = entity.field_70177_z;
      this.field_70127_C = this.field_70125_A = entity.field_70125_A;
      this.textureLocation = location;
      this.field_70544_f = 0.75F;
      this.field_70547_e = 40;
      this.field_70545_g = 2.0F;
      this.rotYaw = this.field_70146_Z.nextFloat() * 2.0F - 1.0F;
      this.rotPitch = this.field_70146_Z.nextFloat() * 2.0F - 1.0F;
      float f = Math.max(Math.abs(this.rotYaw), Math.abs(this.rotPitch));
      this.rotYaw /= f;
      this.rotPitch /= f;
   }

   public int func_70537_b() {
      return 3;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
      Entity entity = Minecraft.func_71410_x().field_71451_h;
      EntityFX.field_70556_an = entity.field_70142_S + (entity.field_70165_t - entity.field_70142_S) * partialTicks;
      EntityFX.field_70554_ao = entity.field_70137_T + (entity.field_70163_u - entity.field_70137_T) * partialTicks;
      EntityFX.field_70555_ap = entity.field_70136_U + (entity.field_70161_v - entity.field_70136_U) * partialTicks;
      float x = (float)(SHRenderHelper.interpolate(this.field_70165_t, this.field_70169_q) - field_70556_an);
      float y = (float)(SHRenderHelper.interpolate(this.field_70163_u, this.field_70167_r) - field_70554_ao);
      float z = (float)(SHRenderHelper.interpolate(this.field_70161_v, this.field_70166_s) - field_70555_ap);
      RenderHelper.func_74519_b();
      SHRenderHelper.setLighting(this.func_70070_b(partialTicks));
      GL11.glEnable(32826);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y - 0.08F, z);
      GL11.glRotatef(this.field_70126_B + (this.field_70177_z - this.field_70126_B) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.field_70127_C + (this.field_70125_A - this.field_70127_C) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glScalef(this.field_70544_f, this.field_70544_f, this.field_70544_f);
      Minecraft.func_71410_x().func_110434_K().func_110577_a(this.textureLocation);
      MODEL.render(0.0625F);
      SHRenderHelper.resetLighting();
      RenderHelper.func_74518_a();
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      this.field_70126_B = this.field_70177_z;
      this.field_70127_C = this.field_70125_A;
      if (this.field_70122_E) {
         double d = 0.6;
         this.field_70159_w *= d;
         this.field_70179_y *= d;
      } else {
         float f = 40.0F;
         this.field_70177_z = this.field_70177_z + this.rotYaw * f;
         this.field_70125_A = this.field_70125_A + this.rotPitch * f;
         f = 0.9F;
         this.field_70177_z *= f;
         this.field_70125_A *= f;
      }
   }
}
