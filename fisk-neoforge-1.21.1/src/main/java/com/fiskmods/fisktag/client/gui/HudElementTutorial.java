package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.client.gui.tutorial.TutorialElementAbility;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElementLoadout;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElementScope;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElementShoot;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialHandler;
import com.fiskmods.fisktag.common.config.FTConfig;
import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.hud.HudElement;
import net.minecraft.client.Minecraft;

/**
 * Port fiel de HudElementTutorial (fisktag 1.7.10): hospeda o TutorialHandler no HUD.
 * NOTA (1.21.1): FTConfig (Configuration do Forge) vira o properties simples do port;
 * o load dos passos concluídos acontece aqui na construção.
 */
public class HudElementTutorial extends HudElement {
   private final TutorialHandler handler = new TutorialHandler(t -> {
      FTConfig.tutorialCompletion = t.save();
      FTConfig.save();
   });

   public HudElementTutorial(Minecraft mc) {
      super(mc);
      this.handler.register("loadout", new TutorialElementLoadout());
      this.handler.register("scope", new TutorialElementScope());
      this.handler.register("shoot", new TutorialElementShoot());
      this.handler.register("ability", new TutorialElementAbility());
      FTConfig.loadClient();
      this.handler.load(FTConfig.tutorialCompletion);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && !this.handler.isEmpty() && FTHelper.isFiskTagActive(this.mc.level)) {
         this.setupAlpha();
         this.handler.render(this.graphics, width, height, partialTicks);
         this.finishAlpha();
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused() && FTHelper.isFiskTagActive(this.mc.level)) {
         this.handler.tick();
      }
   }

   public static TutorialHandler get() {
      return ClientProxyFT.GUI_OVERLAY.hudTutorial.handler;
   }
}
