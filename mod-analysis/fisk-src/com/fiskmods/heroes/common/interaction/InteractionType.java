package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.network.MessageInteraction;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

public enum InteractionType {
   KEY_PRESS,
   KEY_HOLD,
   KEY_RELEASE,
   RIGHT_CLICK_AIR,
   RIGHT_CLICK_ENTITY,
   RIGHT_CLICK_BLOCK,
   LEFT_CLICK_BLOCK;

   public static final InteractionType[] RIGHT_CLICK = new InteractionType[]{RIGHT_CLICK_AIR, RIGHT_CLICK_ENTITY, RIGHT_CLICK_BLOCK};

   InteractionType() {
   }

   public boolean interact(EntityPlayer player, boolean queued) {
      return this.interact(player, 0, 0, queued);
   }

   public boolean interact(EntityPlayer player, int pressTime, int pressIndex, boolean queued) {
      return this.interact(player, new InteractionInfo(this, 0, 0, 0, 0, pressTime, pressIndex), queued);
   }

   public boolean interact(EntityPlayer player, int x, int y, int z, int side, boolean queued) {
      return this.interact(player, new InteractionInfo(this, x, y, z, side, 0, 0), queued);
   }

   public boolean interact(EntityPlayer player, InteractionInfo info, boolean queued) {
      boolean flag = false;
      if (player.field_70170_p.field_72995_K) {
         for (Interaction interaction : Interaction.REGISTRY) {
            if (interaction.tryListen(player, player, info, Side.CLIENT)) {
               if (interaction.syncWithServer()) {
                  SHNetworkManager.wrapper.sendToServer(new MessageInteraction(player, interaction, info));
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
}
