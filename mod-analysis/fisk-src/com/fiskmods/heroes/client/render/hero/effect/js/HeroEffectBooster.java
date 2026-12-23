package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.IconHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import javax.vecmath.Point2f;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class HeroEffectBooster extends AbstractHeroEffectPositioned {
   private IconHolder iconHolder;
   private final Point2f size = new Point2f(2.0F, 4.0F);
   @Accessor.Desc("How far extended the flame is. 1.0 is fully extended.")
   public float progress = 1.0F;
   public float opacity = 1.0F;
   @Accessor.Desc("How much the width of the flame varies with time.")
   public float flutter = 1.0F;
   @Accessor.Desc("How much the length of the flame varies with speed.")
   public float speedScale = 1.0F;

   public HeroEffectBooster() {
      super(BodyPart.BODY);
   }

   @Accessor.ParamNames("icon")
   @Accessor.ParamDescs("The icon resource object")
   @Accessor.Desc("Sets the icon to use when rendering the flame.")
   public HeroEffectJS setIcon(IconHolder obj) {
      this.iconHolder = obj;
      return this;
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"The X-component of the flame's size", "The Y-component of the flame's size"})
   @Accessor.Desc("Sets the base size of the flame.")
   public HeroEffectJS setSize(float x, float y) {
      this.size.set(x, y);
      return this;
   }

   @Override
   public void render() {
      if (this.progress > 0.0F && this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F || this.speedScale > 0.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectBooster.Renderer(this);
   }

   private static class Renderer extends AbstractHeroEffectPositioned.Renderer {
      private final IconHolder iconHolder;
      private final Point2f size;
      private final float progress;
      private final float opacity;
      private final float flutter;
      private final float speedScale;

      public Renderer(HeroEffectBooster effect) {
         super(effect);
         this.iconHolder = effect.iconHolder;
         this.size = new Point2f(effect.size);
         this.progress = effect.progress;
         this.opacity = effect.opacity;
         this.flutter = effect.flutter;
         this.speedScale = effect.speedScale;
      }

      @Override
      protected boolean canRenderPass(int pass) {
         return pass == 1;
      }

      @Override
      protected void render(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand) {
         if (this.opacity < 0.6F) {
            GL11.glDepthMask(false);
         }

         this.pushTexture();
         IIcon[] l = HolderAccess.bindIcons(this.iconHolder);
         double d = Math.sin((entity.field_70173_aa + ClientRenderHandler.renderTick) * 3.0F) / 15.0;
         double vel = 0.0;
         if (this.speedScale > 0.0F) {
            vel = Math.sqrt(
               (entity.field_70169_q - entity.field_70165_t) * (entity.field_70169_q - entity.field_70165_t)
                  + (entity.field_70167_r - entity.field_70163_u) * (entity.field_70167_r - entity.field_70163_u)
                  + (entity.field_70166_s - entity.field_70161_v) * (entity.field_70166_s - entity.field_70161_v)
            );
            vel = MathHelper.func_151237_a(vel, 0.0, 8.0) * this.speedScale;
         }

         float mult = this.progress;
         mult = FiskMath.curve(mult);
         mult = (float)(mult * (vel * 2.0 + this.size.y));
         mult = (float)(mult - d / 3.0);
         d = (1.0 + d * this.flutter) * this.size.x * scale;
         SHRenderHelper.setAlpha(this.opacity * Math.max(0.6F, 1.0F - (float)vel / 5.0F));
         float f5 = -((float)d);
         float f6 = mult;
         super.renderAll(model, entity, pass, scale, hand, mirrored -> SHRenderHooks.renderFire(l[0], l[1], f5, f6));
         GL11.glDepthMask(true);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.popTexture();
      }
   }
}
