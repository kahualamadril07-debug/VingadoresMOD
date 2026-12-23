package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.model.tile.ModelCreetleJar;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCreetleJar extends TileEntitySpecialRenderer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tiles/creetle_jar.png");
   public static final ModelCreetleJar MODEL = new ModelCreetleJar();

   public RenderCreetleJar() {
   }

   public void render(TileEntityCreetleJar tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.func_145831_w() != null) {
         metadata = tile.func_145832_p();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.5F, (float)z + 0.5F);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GL11.glEnable(2884);
      this.func_147499_a(TEXTURE);
      MODEL.render(0.0625F);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GL11.glTranslatef(0.0F, -1.5F, 0.0F);
      EntityCreetle creetle = tile.getCreetle();
      if (creetle != null) {
         float yaw = SHRenderHelper.interpolate(creetle.field_70177_z, creetle.field_70126_B);
         float scale = tile.getScale();
         GL11.glPushMatrix();
         GL11.glScalef(scale, scale, scale);
         RenderManager.field_78727_a.func_147940_a(creetle, 0.0, 0.0, 0.0, yaw, partialTicks);
         GL11.glPopMatrix();
         if (Minecraft.func_71382_s() && tile.getCustomName() != null) {
            MovingObjectPosition mop = Minecraft.func_71410_x().field_71476_x;
            Render render = RenderManager.field_78727_a.func_78713_a(creetle);
            if (render instanceof RendererLivingEntity
               && mop != null
               && mop.field_72311_b == tile.field_145851_c
               && mop.field_72312_c == tile.field_145848_d
               && mop.field_72309_d == tile.field_145849_e) {
               double dist = creetle.func_70068_e(Minecraft.func_71410_x().field_71439_g);
               float f = 0.02666667F;
               SHReflection.renderNametag((RendererLivingEntity)render, creetle, 0.0, 0.4, 0.0, tile.getCustomName(), f, dist);
            }
         }
      }

      GL11.glPopMatrix();
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityCreetleJar)tile, x, y, z, partialTicks);
   }
}
