package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public abstract class EntitySHTexturedFX extends EntityFX {
   protected float minU;
   protected float minV;
   protected float maxU = 1.0F;
   protected float maxV = 1.0F;

   public EntitySHTexturedFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
   }

   public abstract ResourceLocation getTexture();

   public int func_70537_b() {
      return 3;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float rx, float rz, float ryz, float rxy, float rxz) {
      Entity entity = Minecraft.func_71410_x().field_71451_h;
      EntityFX.field_70556_an = entity.field_70142_S + (entity.field_70165_t - entity.field_70142_S) * partialTicks;
      EntityFX.field_70554_ao = entity.field_70137_T + (entity.field_70163_u - entity.field_70137_T) * partialTicks;
      EntityFX.field_70555_ap = entity.field_70136_U + (entity.field_70161_v - entity.field_70136_U) * partialTicks;
      float x = (float)(SHRenderHelper.interpolate(this.field_70165_t, this.field_70169_q) - field_70556_an);
      float y = (float)(SHRenderHelper.interpolate(this.field_70163_u, this.field_70167_r) - field_70554_ao);
      float z = (float)(SHRenderHelper.interpolate(this.field_70161_v, this.field_70166_s) - field_70555_ap);
      float scale = 0.1F * this.field_70544_f;
      GL11.glDepthMask(false);
      GL11.glEnable(3042);
      GL11.glDisable(2884);
      GL11.glBlendFunc(770, 771);
      GL11.glAlphaFunc(516, 0.003921569F);
      RenderHelper.func_74518_a();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.func_71410_x().func_110434_K().func_110577_a(this.getTexture());
      tessellator.func_78382_b();
      tessellator.func_78380_c(this.func_70070_b(partialTicks));
      tessellator.func_78369_a(this.field_70552_h, this.field_70553_i, this.field_70551_j, this.field_82339_as);
      tessellator.func_78374_a(x - rx * scale - rxy * scale, y - rz * scale, z - ryz * scale - rxz * scale, this.maxU, this.maxV);
      tessellator.func_78374_a(x - rx * scale + rxy * scale, y + rz * scale, z - ryz * scale + rxz * scale, this.maxU, this.minV);
      tessellator.func_78374_a(x + rx * scale + rxy * scale, y + rz * scale, z + ryz * scale + rxz * scale, this.minU, this.minV);
      tessellator.func_78374_a(x + rx * scale - rxy * scale, y - rz * scale, z + ryz * scale - rxz * scale, this.minU, this.maxV);
      tessellator.func_78381_a();
      RenderHelper.func_74519_b();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glDepthMask(true);
   }
}
