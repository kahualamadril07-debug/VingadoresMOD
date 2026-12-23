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
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;

public class HudElementTutorial extends HudElement {
   private final TutorialHandler handler = new TutorialHandler(t -> {
      FTConfig.tutorialCompletion.set(t.save());
      FTConfig.configFile.save();
   });

   public HudElementTutorial(Minecraft mc) {
      super(mc);
      this.handler.register("loadout", new TutorialElementLoadout());
      this.handler.register("scope", new TutorialElementScope());
      this.handler.register("shoot", new TutorialElementShoot());
      this.handler.register("ability", new TutorialElementAbility());
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && !this.handler.isEmpty() && FTHelper.isFiskTagActive(this.mc.field_71441_e)) {
         this.setupAlpha();
         this.handler.render(this, width, height, partialTicks);
         this.finishAlpha();
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T() && FTHelper.isFiskTagActive(this.mc.field_71441_e)) {
         this.handler.tick();
      }
   }

   public static TutorialHandler get() {
      return ClientProxyFT.GUI_OVERLAY.hudTutorial.handler;
   }
}
