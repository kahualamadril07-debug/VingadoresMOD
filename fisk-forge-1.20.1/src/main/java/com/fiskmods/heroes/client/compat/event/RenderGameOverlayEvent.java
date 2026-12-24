package com.fiskmods.heroes.client.compat.event;

/** Espelho fiel de net.minecraftforge.client.event.RenderGameOverlayEvent (1.7.10). */
public class RenderGameOverlayEvent {
   public final float partialTicks;
   public final int width;
   public final int height;

   public RenderGameOverlayEvent(float partialTicks, int width, int height) {
      this.partialTicks = partialTicks; this.width = width; this.height = height;
   }

   public enum ElementType {
      ALL, HELMET, PORTAL, CROSSHAIRS, BOSSHEALTH, BOSSINFO, ARMOR, HEALTH, FOOD, AIR,
      HOTBAR, EXPERIENCE, TEXT, CHAT, PLAYER_LIST, DEBUG, POTION_ICONS, SUBTITLES, FPS_GRAPH, VIGNETTE
   }

   public static class Pre extends RenderGameOverlayEvent {
      public final ElementType type;
      public Pre(float partialTicks, int width, int height, ElementType type) { super(partialTicks, width, height); this.type = type; }
      public boolean isCancelable() { return true; }
      public boolean isCanceled() { return false; }
      public void setCanceled(boolean cancel) { }
   }

   public static class Post extends RenderGameOverlayEvent {
      public final ElementType type;
      public Post(float partialTicks, int width, int height, ElementType type) { super(partialTicks, width, height); this.type = type; }
   }

   public static class Text extends RenderGameOverlayEvent {
      public final java.util.List<String> left;
      public final java.util.List<String> right;
      public Text(float partialTicks, int width, int height, java.util.List<String> left, java.util.List<String> right) {
         super(partialTicks, width, height); this.left = left; this.right = right;
      }
   }
}
