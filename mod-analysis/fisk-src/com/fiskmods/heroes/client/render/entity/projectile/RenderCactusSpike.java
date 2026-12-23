package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.ModelSpike;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderCactusSpike extends Render {
   private final ResourceLocation texture = new ResourceLocation("fiskheroes", "textures/blocks/cactus_spike.png");
   private final ModelSpike spike = new ModelSpike(0.085F, 0.8F, 0.125F);

   public RenderCactusSpike() {
   }

   public void renderSpike(EntityCactusSpike entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.field_70131_O / 2.0F, (float)z);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.field_70177_z, entity.field_70126_B) - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.field_70125_A, entity.field_70127_C) - 90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, -0.1F, 0.0F);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      this.func_110776_a(this.texture);
      this.spike.render(0.4F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderSpike((EntityCactusSpike)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return this.texture;
   }
}
