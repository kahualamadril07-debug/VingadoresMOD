package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.shield.ShieldHelper;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementShieldIndicator extends HudElement {
   private float fade;
   private float prevFade;

   public HudElementShieldIndicator(Minecraft mc) {
      super(mc);
   }

   @Override
   public void updateTick() {
      this.prevFade = this.fade;
      int cooldown = Vars.SHIELD_COOLDOWN.get(this.mc.field_71439_g);
      if (cooldown > 0 && ShieldHelper.hasShieldOut(this.mc.field_71439_g)) {
         this.fade = 0.25F + MathHelper.func_76126_a((float)((cooldown - ClientRenderHandler.renderTick) * Math.PI) / 8.0F) / 4.0F;
      } else {
         ShieldInfo shieldInfo;
         if (cooldown == 0
            && (shieldInfo = ShieldHelper.getShieldInfo(this.mc.field_71439_g)) != null
            && (shieldInfo.getShieldType() != ShieldInfo.ShieldType.ITEM || this.mc.field_71439_g.func_71039_bw())) {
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
            GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
            this.mc.func_110434_K().func_110577_a(ICONS);
            this.func_73729_b(x, y, 36, 119, 18, 18);
            x += 20;
            GL11.glDisable(3553);
            GL11.glColor4f(0.0F, 0.0F, 0.0F, f);
            this.func_73729_b(x, y, 0, 0, 2, 18);
            ShieldInfo shieldInfo = ShieldHelper.getShieldInfo(this.mc.field_71439_g);
            if (shieldInfo != null) {
               int i = MathHelper.func_76123_f((1.0F - Vars.SHIELD_DAMAGE.get(this.mc.field_71439_g) / shieldInfo.getShield().health) * 17.0F);
               if (i > 0) {
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
                  this.func_73729_b(x, y + 17 - i, 0, 0, 1, i);
               }
            }

            GL11.glEnable(3553);
            this.finishAlpha();
         }
      }

      return true;
   }
}
