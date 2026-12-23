package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderSpellDuplicate extends Render {
   public RenderSpellDuplicate() {
   }

   private void render(EntitySpellDuplicate entity, double x, double y, double z, float f, float partialTicks) {
      EntityLivingBase owner = entity.getOwner();
      if (owner != null) {
         boolean flag = RenderManager.field_85095_o;
         float f1 = this.field_76990_c.field_78735_i;
         float f2 = entity.getMirroredRotation(partialTicks);
         if (entity.field_70725_aQ > 0) {
            GL11.glColorMask(false, entity.field_70725_aQ >= 2, true, true);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef((float)x, (float)y + owner.field_70129_M, (float)z);
         GL11.glRotatef(f2, 0.0F, 1.0F, 0.0F);
         this.field_76990_c.field_78735_i += f2;
         RenderManager.field_85095_o = false;
         RenderManager.field_78727_a.func_147940_a(owner, 0.0, 0.0, 0.0, f, partialTicks);
         RenderManager.field_85095_o = flag;
         this.field_76990_c.field_78735_i = f1;
         GL11.glColorMask(true, true, true, true);
         GL11.glPopMatrix();
      }
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntitySpellDuplicate)entity, x, y, z, f, partialTicks);
   }
}
