package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.item.ModelBatarangBvS;
import com.fiskmods.heroes.common.entity.projectile.EntityBatarang;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderBatarang extends Render {
   private ModelBatarangBvS model = new ModelBatarangBvS();

   public RenderBatarang() {
   }

   public void render(EntityBatarang entity, double x, double y, double z, float f, float partialTicks) {
      this.bindEntityTexture(entity);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.1F, 0.0F);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      float f11 = entity.arrowShake - partialTicks;
      if (f11 > 0.0F) {
         float f12 = -Mth.sin(f11 * 3.0F) * f11;
         GL11.glRotatef(f12, 0.0F, 0.0F, 1.0F);
      }

      float scale = 0.25F;
      GL11.glScalef(scale, scale, scale);
      float f1 = entity.spinTime + (entity.spinTime - entity.prevSpinTime) * partialTicks;
      GL11.glRotatef(f1 * 32.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, 0.56F, 0.0F);
      this.model.render();
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return new ResourceLocation("fiskheroes", "textures/models/batarang_bvs.png");
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntityBatarang)entity, x, y, z, f, partialTicks);
   }
}
