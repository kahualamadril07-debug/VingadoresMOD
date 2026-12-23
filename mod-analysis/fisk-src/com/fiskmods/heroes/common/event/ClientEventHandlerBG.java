package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.IBattlegearSheathed;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import mods.battlegear2.api.RenderPlayerEventChild.PlayerElementType;
import mods.battlegear2.api.RenderPlayerEventChild.PreRenderSheathed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public enum ClientEventHandlerBG {
   INSTANCE;

   ClientEventHandlerBG() {
   }

   @SubscribeEvent
   public void onPreRenderSheathed(PreRenderSheathed event) {
      EntityPlayer player = event.entityPlayer;
      ItemStack stack = event.element;
      if (stack != null) {
         if (stack.func_77973_b() instanceof IBattlegearSheathed) {
            IBattlegearSheathed sheathed = (IBattlegearSheathed)stack.func_77973_b();
            if (!sheathed.renderSheathed(event.isOnBack)) {
               event.setCanceled(true);
               return;
            }
         }

         if (!event.isOnBack) {
            boolean flag = player.func_82169_q(2) != null || player.func_82169_q(1) != null;
            if (player.func_82169_q(2) != null && HeroTracker.getHeroFromArmor(player, 2) == null
               || player.func_82169_q(1) != null && HeroTracker.getHeroFromArmor(player, 1) == null) {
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
