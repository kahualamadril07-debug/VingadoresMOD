package com.fiskmods.heroes.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntitySHMysterioSmokeFX extends EntitySHTexturedFX {
   protected static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/particle/mysterio_smoke.png");
   private float baseScale;

   public EntitySHMysterioSmokeFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70159_w = this.field_70159_w * 0.01 + motionX;
      this.field_70181_x = this.field_70181_x * 0.01 + motionY;
      this.field_70179_y = this.field_70179_y * 0.01 + motionZ;
      this.field_70544_f = this.baseScale = 8.0F + this.field_70146_Z.nextFloat() * 3.0F;
      this.field_70547_e = (int)(18.0F / (this.field_70146_Z.nextFloat() * 0.2F + 0.8F)) + 4;
      this.field_70145_X = false;
      this.field_70169_q = x;
      this.field_70167_r = y;
      this.field_70166_s = z;
      this.field_70552_h = this.field_70552_h - this.field_70146_Z.nextFloat() * 0.1F;
      this.field_70551_j = this.field_70553_i = this.field_70552_h;
   }

   @Override
   public ResourceLocation getTexture() {
      return TEXTURE;
   }

   @Override
   public void func_70539_a(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float f5 = (this.field_70546_d + partialTicks) / this.field_70547_e;
      int i = MathHelper.func_76141_d(f5 * 12.0F);
      this.minU = i % 4 / 4.0F;
      this.maxU = this.minU + 0.26F;
      this.minV = i / 4 / 4.0F;
      this.maxV = this.minV + 0.25F;
      this.field_82339_as = 1.0F - f5;
      this.field_70544_f = this.baseScale * (1.0F - f5 * f5 * 0.5F);
      super.func_70539_a(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      if (++this.field_70546_d >= this.field_70547_e) {
         this.func_70106_y();
      }

      this.field_70181_x += 0.004F;
      this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
      this.field_70159_w *= 0.96;
      this.field_70181_x *= 0.96;
      this.field_70179_y *= 0.96;
   }
}
