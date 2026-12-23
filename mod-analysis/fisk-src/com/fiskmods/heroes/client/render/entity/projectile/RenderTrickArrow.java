package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.render.arrow.ArrowRenderer;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderTrickArrow extends Render {
   public RenderTrickArrow() {
   }

   public void renderArrow(EntityTrickArrow arrow, double x, double y, double z, float f, float partialTicks) {
      ArrowRenderer arrowRenderer = ArrowRenderer.get(ArrowType.getArrowById(arrow.getArrowId()));
      boolean inEntity = partialTicks >= 85.0F;
      if (inEntity) {
         partialTicks -= 85.0F;
      } else {
         arrowRenderer.preRender(arrow, x, y, z, partialTicks, false);
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(arrow.field_70126_B + (arrow.field_70177_z - arrow.field_70126_B) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(arrow.field_70127_C + (arrow.field_70125_A - arrow.field_70127_C) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GL11.glEnable(2896);
      GL11.glEnable(32826);
      float f11 = arrow.field_70249_b - partialTicks;
      if (f11 > 0.0F) {
         float f12 = -MathHelper.func_76126_a(f11 * 3.0F) * f11;
         GL11.glRotatef(f12, 0.0F, 0.0F, 1.0F);
      }

      GL11.glDisable(32826);
      if (inEntity) {
         GL11.glTranslatef(0.0F, 0.1F, 0.0F);
      } else {
         GL11.glTranslatef(0.0F, 0.5F, 0.0F);
      }

      if (arrowRenderer != null) {
         GL11.glRotatef(-SHRenderHelper.interpolate(arrow.spinTime, arrow.prevSpinTime) * 32.0F, 0.0F, 1.0F, 0.0F);
         arrowRenderer.render(arrow, x, y, z, partialTicks, false);
      }

      GL11.glPopMatrix();
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderArrow((EntityTrickArrow)entity, x, y, z, f, partialTicks);
   }
}
