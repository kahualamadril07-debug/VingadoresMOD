package com.fiskmods.heroes.client.render.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderIronMan extends RenderBiped {
   public RenderIronMan() {
      super(new ModelBiped(), 0.5F);
   }

   protected void func_77041_b(EntityLivingBase entity, float partialTicks) {
      float f1 = 0.9375F;
      GL11.glScalef(f1, f1, f1);
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return new ResourceLocation("fiskheroes", "textures/null.png");
   }
}
