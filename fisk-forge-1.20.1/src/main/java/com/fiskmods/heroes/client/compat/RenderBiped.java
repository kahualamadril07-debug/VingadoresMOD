package com.fiskmods.heroes.client.compat;

import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.LivingEntity;

/** Stub fiel de net.minecraft.client.renderer.entity.RenderBiped (1.7.10) — removido no 1.20.1. */
public abstract class RenderBiped extends RenderLiving {
   public RenderBiped(Object renderManager, EntityModel model, float shadowSize) {
      super(renderManager, model, shadowSize);
   }
   protected Object func_82421_b() { return null; }
   protected void func_82422_c() { }
   protected boolean func_82420_a(LivingEntity entity) { return false; }
}
