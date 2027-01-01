package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.util.Side;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de InteractionType (1.7.10): tipos de interação + disparo client-side.
 * O enum Action do PlayerInteractEvent (Forge 1.7.10) não existe no NeoForge 1.21.1 —
 * portado como enum aninhado fiel (mesmos valores), mapeado nos handlers de evento (fase 7).
 */
public enum InteractionType {   KEY_PRESS,
   KEY_HOLD,
   KEY_RELEASE,
   RIGHT_CLICK_AIR,
   RIGHT_CLICK_ENTITY,
   RIGHT_CLICK_BLOCK,
   LEFT_CLICK_BLOCK;

   public static final InteractionType[] RIGHT_CLICK = new InteractionType[]{RIGHT_CLICK_AIR, RIGHT_CLICK_ENTITY, RIGHT_CLICK_BLOCK};

   InteractionType() {
   }

   public boolean interact(Player player, boolean queued) {
      return this.interact(player, 0, 0, queued);
   }

   public boolean interact(Player player, int pressTime, int pressIndex, boolean queued) {
      return this.interact(player, new InteractionInfo(this, 0, 0, 0, 0, pressTime, pressIndex), queued);
   }

   public boolean interact(Player player, int x, int y, int z, int side, boolean queued) {
      return this.interact(player, new InteractionInfo(this, x, y, z, side, 0, 0), queued);
   }

   public boolean interact(Player player, InteractionInfo info, boolean queued) {
      boolean flag = false;
      if (player.level().isClientSide()) {
         for (Interaction interaction : Interaction.REGISTRY) {
            if (interaction.tryListen(player, player, info, Side.CLIENT)) {
               if (interaction.syncWithServer()) {
                  com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToServer(new com.fiskmods.heroes.common.network.MessageInteraction(player, interaction, info));
               }

               if (queued) {
                  return true;
               }

               flag = true;
            }
         }
      }

      return flag;
   }

   public static InteractionType get(Action action) {
      switch (action) {
         case RIGHT_CLICK_AIR:
            return RIGHT_CLICK_AIR;
         case RIGHT_CLICK_BLOCK:
            return RIGHT_CLICK_BLOCK;
         case LEFT_CLICK_BLOCK:
            return LEFT_CLICK_BLOCK;
         default:
            return KEY_PRESS;
      }
   }

   // fiel: PlayerInteractEvent.Action (Forge 1.7.10) — mapeamento dos handlers de evento na fase 7
   public enum Action {
      RIGHT_CLICK_AIR,
      RIGHT_CLICK_BLOCK,
      LEFT_CLICK_BLOCK
   }
}
