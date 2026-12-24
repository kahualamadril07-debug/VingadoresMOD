package com.fiskmods.heroes.client.compat.event;

import net.minecraft.world.entity.player.Player;

/** Espelho fiel de net.minecraftforge.client.event.RenderPlayerEvent (1.7.10). */
public class RenderPlayerEvent {
   public Player entityPlayer;
   public Object renderer;
   public double x, y, z;
   public RenderPlayerEvent(Player player, Object renderer, double x, double y, double z) {
      this.entityPlayer = player; this.renderer = renderer; this.x = x; this.y = y; this.z = z;
   }
   public static class Pre extends RenderPlayerEvent {
      public Pre(Player p, Object r, double x, double y, double z) { super(p, r, x, y, z); }
      public boolean isCancelable() { return true; }
      public boolean isCanceled() { return false; }
      public void setCanceled(boolean cancel) { }
   }
   public static class Post extends RenderPlayerEvent {
      public Post(Player p, Object r, double x, double y, double z) { super(p, r, x, y, z); }
   }
   public static class SpecialsPre extends RenderPlayerEvent {
      public SpecialsPre(Player p, Object r, double x, double y, double z) { super(p, r, x, y, z); }
   }
   public static class SpecialsPost extends RenderPlayerEvent {
      public SpecialsPost(Player p, Object r, double x, double y, double z) { super(p, r, x, y, z); }
   }
}
