package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public abstract class HeroEffectRenderer implements HeroRenderer.Pass {
   private int prevTexture = -1;
   private boolean prevCullFace;
   private Float prevAlpha;

   public HeroEffectRenderer() {
   }

   public abstract void render(
      HeroRendererJS var1,
      ModelBipedMultiLayer var2,
      Entity var3,
      int var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      boolean var11,
      SlotType var12,
      Runnable var13
   );

   protected boolean shouldIgnoreAnchorFP() {
      return false;
   }

   protected void pushTexture() {
      this.prevTexture = GL11.glGetInteger(32873);
   }

   protected void popTexture() {
      if (this.prevTexture != -1) {
         GL11.glBindTexture(3553, this.prevTexture);
      }
   }

   protected void pushCull(boolean enable) {
      this.prevCullFace = GL11.glGetBoolean(2884);
      if (enable) {
         GL11.glEnable(2884);
      } else {
         GL11.glDisable(2884);
      }
   }

   protected void popCull() {
      if (this.prevCullFace) {
         GL11.glEnable(2884);
      } else {
         GL11.glDisable(2884);
      }
   }

   protected void pushAlpha(float opacity, boolean preserve, boolean multiply) {
      if (opacity < 1.0F) {
         if (preserve) {
            this.prevAlpha = SHRenderHelper.getAlpha();
            if (multiply) {
               opacity *= this.prevAlpha;
            }

            SHRenderHelper.setAlpha(opacity);
         } else {
            this.prevAlpha = 1.0F;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, opacity);
         }

         if (opacity < 0.6F) {
            GL11.glDepthMask(false);
         }
      }
   }

   protected void pushAlpha(float opacity, boolean preserve) {
      this.pushAlpha(opacity, preserve, false);
   }

   protected void popAlpha() {
      if (this.prevAlpha != null) {
         SHRenderHelper.setAlpha(this.prevAlpha);
         GL11.glDepthMask(true);
         this.prevAlpha = null;
      }
   }
}
