package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.IBattlegearSheathed;
import net.minecraftforge.fml.eventhandler.SubscribeEvent;
import mods.battlegear2.api.RenderPlayerEventChild.PlayerElementType;
import mods.battlegear2.api.RenderPlayerEventChild.PreRenderSheathed;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public enum ClientEventHandlerBG {
   INSTANCE;

   ClientEventHandlerBG() {
   }

   @SubscribeEvent
   public void onPreRenderSheathed(PreRenderSheathed event) {
      Player player = event.entityPlayer;
      ItemStack stack = event.element;
      if (stack != null) {
         if (stack.getItem() instanceof IBattlegearSheathed) {
            IBattlegearSheathed sheathed = (IBattlegearSheathed)stack.getItem();
            if (!sheathed.renderSheathed(event.isOnBack)) {
               event.setCanceled(true);
               return;
            }
         }

         if (!event.isOnBack) {
            boolean flag = player.getCurrentArmor(2) != null || player.getCurrentArmor(1) != null;
            if (player.getCurrentArmor(2) != null && HeroTracker.getHeroFromArmor(player, 2) == null
               || player.getCurrentArmor(1) != null && HeroTracker.getHeroFromArmor(player, 1) == null) {
               flag = false;
            }

            if (flag) {
               float f = 0.065F;
               if (event.type == PlayerElementType.ItemMainhandSheathed) {
                  f = -0.05F;
               }

               GL11.glTranslatef(f, 0.0F, f);
            }
         }
      }
   }
}
