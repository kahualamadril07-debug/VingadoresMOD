package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.shield.ShieldHelper;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Port fiel de HudElementShieldIndicator (1.7.10): icone/barra do escudo com fade e piscada de cooldown. */
public class HudElementShieldIndicator extends HudElement {
   private float fade;
   private float prevFade;

   public HudElementShieldIndicator(Minecraft mc) {
      super(mc);
   }

   @Override
   public void updateTick() {
      this.prevFade = this.fade;
      int cooldown = Vars.SHIELD_COOLDOWN.get(this.mc.player);
      if (cooldown > 0 && ShieldHelper.hasShieldOut(this.mc.player)) {
         this.fade = 0.25F + Mth.sin((float)((cooldown - ClientRenderHandler.renderTick) * Math.PI) / 8.0F) / 4.0F;
      } else {
         ShieldInfo shieldInfo;
         if (cooldown == 0
            && (shieldInfo = ShieldHelper.getShieldInfo(this.mc.player)) != null
            && (shieldInfo.getShieldType() != ShieldInfo.ShieldType.ITEM || this.mc.player.isUsingItem())) {
            if (this.fade < 1.0F) {
               this.fade += 0.33333334F;
            }
         } else if (this.fade > 0.0F) {
            this.fade -= 0.33333334F;
         }
      }
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         float f = SHRenderHelper.interpolate(this.fade, this.prevFade);
         if (f > 0.0F) {
            int x = width / 2 + 12;
            int y = height / 2 - 9;
            this.setupAlpha();
            this.glColor(1.0F, 1.0F, 1.0F, f);
            this.bindTexture(ICONS);
            this.blit(x, y, 36, 119, 18, 18);
            x += 20;
            this.glColor(0.0F, 0.0F, 0.0F, f);
            this.fillRect(x, y, 2, 18);
            ShieldInfo shieldInfo = ShieldHelper.getShieldInfo(this.mc.player);
            if (shieldInfo != null) {
               int i = Mth.floor((1.0F - Vars.SHIELD_DAMAGE.get(this.mc.player) / shieldInfo.getShield().health) * 17.0F);
               if (i > 0) {
                  this.glColor(1.0F, 1.0F, 1.0F, f);
                  this.fillRect(x, y + 17 - i, 1, i);
               }
            }

            this.resetColor();
            this.finishAlpha();
         }
      }

      return true;
   }
}
