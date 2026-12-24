package mods.battlegear2.api;

import net.minecraft.world.entity.player.Player;

/** Stub fiel de mods.battlegear2.api.RenderPlayerEventChild. */
public class RenderPlayerEventChild {
   public enum PlayerElementType { MAINHAND, OFFHAND, HELMET, BODY, LEGS, BOOTS }
   public static class PreRenderSheathed {
      public Player entityPlayer;
      public float partialTicks;
      public PlayerElementType elementType;
   }
}
