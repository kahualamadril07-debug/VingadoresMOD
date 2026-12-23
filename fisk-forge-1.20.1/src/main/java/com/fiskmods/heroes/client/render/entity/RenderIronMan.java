package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderIronMan extends RenderBiped {
   public RenderIronMan() {
      super(new ModelBiped(), 0.5F);
   }

   protected void preRenderCallback(LivingEntity entity, float partialTicks) {
      float f1 = 0.9375F;
      GL11.glScalef(f1, f1, f1);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return new ResourceLocation("fiskheroes", "textures/null.png");
   }
}
