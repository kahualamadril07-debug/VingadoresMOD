package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementFlashbang extends HudElement {
   private StatusEffect effect;

   public HudElementFlashbang(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HELMET && this.effect != null) {
         Tessellator tessellator = Tessellator.field_78398_a;
         float f = this.effect.duration - partialTicks;
         GL11.glDepthMask(false);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, Math.min(f / 20.0F, 0.9F + MathHelper.func_76126_a(f / 8.0F) * 0.1F));
         this.setupAlpha();
         tessellator.func_78382_b();
         tessellator.func_78377_a(0.0, height, -90.0);
         tessellator.func_78377_a(width, height, -90.0);
         tessellator.func_78377_a(width, 0.0, -90.0);
         tessellator.func_78377_a(0.0, 0.0, -90.0);
         tessellator.func_78381_a();
         this.finishAlpha();
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
      }

      return true;
   }

   @Override
   public void updateTick() {
      this.effect = StatusEffect.get(this.mc.field_71439_g, StatEffect.FLASHBANG);
   }
}
