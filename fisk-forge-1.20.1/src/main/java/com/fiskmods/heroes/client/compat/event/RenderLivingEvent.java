package com.fiskmods.heroes.client.compat.event;

import net.minecraft.world.entity.LivingEntity;

/** Espelho fiel de net.minecraftforge.client.event.RenderLivingEvent (1.7.10). */
public class RenderLivingEvent {
   public LivingEntity entity;
   public Object renderer;
   public double x, y, z;
   public RenderLivingEvent(LivingEntity entity, Object renderer, double x, double y, double z) {
      this.entity = entity; this.renderer = renderer; this.x = x; this.y = y; this.z = z;
   }
   public static class Pre extends RenderLivingEvent {
      public Pre(LivingEntity e, Object r, double x, double y, double z) { super(e, r, x, y, z); }
      public boolean isCancelable() { return true; }
      public boolean isCanceled() { return false; }
      public void setCanceled(boolean cancel) { }
   }
   public static class Post extends RenderLivingEvent {
      public Post(LivingEntity e, Object r, double x, double y, double z) { super(e, r, x, y, z); }
   }
   public static class SpecialsPre extends RenderLivingEvent {
      public SpecialsPre(LivingEntity e, Object r, double x, double y, double z) { super(e, r, x, y, z); }
      public boolean isCancelable() { return true; }
      public boolean isCanceled() { return false; }
      public void setCanceled(boolean cancel) { }
   }
}
