package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class RenderInvisible extends Render {
   public RenderInvisible() {
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }
}
