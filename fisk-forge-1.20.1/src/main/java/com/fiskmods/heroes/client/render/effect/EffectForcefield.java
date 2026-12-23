package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropForcefield;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.client.compat.GL11;

public enum EffectForcefield implements Effect {
   INSTANCE;

   EffectForcefield() {
   }

   @Override
   public void doRender(Effect.Entry e, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
      HeroIteration iter = HeroTracker.iter(anchor);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, anchor);
         List<RenderPropForcefield> list = renderer.getProps(RenderPropForcefield.class, t -> t.shouldRender(anchor));
         if (!list.isEmpty()) {
            float scale = anchor.height / 1.8F;
            GL11.glPushMatrix();
            if (isFirstPerson) {
               GL11.glTranslatef(0.0F, -0.21F * scale, 0.0F);
            } else {
               GL11.glTranslatef(0.0F, (float)Vectors.getOffset(anchor) - 0.21F * scale, 0.0F);
            }

            GL11.glScalef(scale, -scale, -scale);
            GL11.glRotatef(SHRenderHelper.interpolate(anchor.renderYawOffset, anchor.prevRenderYawOffset), 0.0F, 1.0F, 0.0F);
            SHRenderHelper.setupRenderHero(true);
            GL11.glDepthMask(false);
            if (isFirstPerson) {
               GL11.glScalef(-1.0F, 1.0F, 1.0F);
            }

            for (RenderPropForcefield prop : list) {
               prop.renderForcefield(anchor, 0.0625F);
            }

            SHRenderHelper.setupRenderHero(false);
            GL11.glDepthMask(true);
            GL11.glPopMatrix();
         }
      }
   }

   @Override
   public void onUpdate(Effect.Entry e, LivingEntity anchor) {
      HeroIteration iter = HeroTracker.iter(anchor);
      HeroRenderer renderer;
      if (iter == null
         || (renderer = HeroRenderer.get(iter, anchor)) == null
         || renderer.getPropStream(RenderPropForcefield.class, t -> t.shouldRender(anchor)).count() <= 0L) {
         e.markForDeletion();
      }
   }
}
