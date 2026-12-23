package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementStatusEffects extends HudElement {
   public HudElementStatusEffects(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR) {
         return true;
      }

      boolean flag = this.mc.field_71466_p.func_82883_a();
      this.mc.field_71466_p.func_78264_a(true);
      this.setupAlpha();

      for (StatusEffect status : StatusEffect.get(this.mc.field_71439_g)) {
         StatEffect e = status.effect;
         if (status.duration >= 0) {
            int left = HudElementPowerIcons.xPos - (SHClientConfig.hudAlign.left ? -3 : 27);
            int top = HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : 24);
            this.mc.func_110434_K().func_110577_a(ICONS);
            this.func_73729_b(left, top, 0, 138, 24, 24);
            if (e != null) {
               if (e.hasStatusIcon()) {
                  int index = e.getStatusIconIndex();
                  int i = status.duration;
                  GL11.glColor4f(
                     1.0F, 1.0F, 1.0F, i <= 100 && i != 0 ? 0.5F + MathHelper.func_76126_a((i - partialTicks) * (float) Math.PI * 0.125F) * 0.5F : 1.0F
                  );
                  this.func_73729_b(left + 3, top + 3, index % 8 * 18, 162 + index / 8 * 18, 18, 18);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               }

               String s = e.getFormattedString(status);
               String s1 = e.getDurationString(status);
               this.func_73731_b(this.mc.field_71466_p, s, left + (SHClientConfig.hudAlign.left ? 29 : -this.mc.field_71466_p.func_78256_a(s) - 5), top + 3, -1);
               this.func_73731_b(
                  this.mc.field_71466_p,
                  s1,
                  left + (SHClientConfig.hudAlign.left ? 29 : -this.mc.field_71466_p.func_78256_a(s1) - 5),
                  top + this.mc.field_71466_p.field_78288_b + 2,
                  -1
               );
            }

            HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? 26 : -26);
         }
      }

      this.mc.field_71466_p.func_78264_a(flag);
      this.finishAlpha();
      return true;
   }
}
