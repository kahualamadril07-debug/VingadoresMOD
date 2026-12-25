package com.fiskmods.heroes.client.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.client.event.GuiScreenEvent (1.7.10). */
public class GuiScreenEvent extends Event {
   public Object gui;
   public java.util.List buttonList;

   public static class InitGuiEvent extends GuiScreenEvent {
      public static class Pre extends InitGuiEvent { }
      public static class Post extends InitGuiEvent { }
   }
   public static class ActionPerformedEvent extends GuiScreenEvent {
      public Object button;
   }
   public static class DrawScreenEvent extends GuiScreenEvent {
      public static class Pre extends DrawScreenEvent { }
      public static class Post extends DrawScreenEvent { }
   }
   public static class BackgroundDrawnEvent extends GuiScreenEvent { }
   public static class MouseInputEvent extends GuiScreenEvent { }
   public static class KeyboardInputEvent extends GuiScreenEvent { }
}
