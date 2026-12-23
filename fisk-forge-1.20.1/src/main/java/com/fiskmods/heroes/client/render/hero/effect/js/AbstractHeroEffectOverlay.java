package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.world.level.entity.Entity;

public abstract class AbstractHeroEffectOverlay extends HeroEffectJS {
   protected final List<HeroEffectJS> included = new ArrayList<>();

   public AbstractHeroEffectOverlay() {
   }

   @Accessor.ParamType("Array (HeroEffectJS)")
   @Accessor.ParamNames("effects")
   @Accessor.ParamDescs("The effect(s) to be included")
   @Accessor.Desc(
      "Marks the specified effect(s) to be included in this effect's rendering, allowing it to apply on top of them.\n\nCan only be invoked during the init() phase."
   )
   public void includeEffects(Object... effects) {
      this.assertInit("includeEffects");
      this.included.clear();

      for (Object obj : effects) {
         this.included.add((HeroEffectJS)obj);
      }
   }

   @Override
   public void render() {
      if (this.renderer != null) {
         Map<Boolean, List<HeroEffectRenderer>> map = this.included
            .stream()
            .filter(t -> t.rendered)
            .collect(Collectors.partitioningBy(HeroEffectJS::shouldRenderLast, Collectors.mapping(HeroEffectJS::createRenderer, Collectors.toList())));
         List<HeroEffectRenderer> list = map.get(true);
         if (!list.isEmpty()) {
            this.renderer.commitEffect(this.createRenderer(list, true), true);
         }

         this.renderer.commitEffect(this.createRenderer(map.get(false), false), false);
         this.rendered = true;
      }
   }

   @Override
   protected final HeroEffectRenderer createRenderer() {
      return null;
   }

   protected abstract AbstractHeroEffectOverlay.Renderer createRenderer(List<HeroEffectRenderer> var1, boolean var2);

   protected abstract static class Renderer extends HeroEffectRenderer {
      protected final List<HeroEffectRenderer> wrapped;
      protected final boolean last;

      public Renderer(List<HeroEffectRenderer> wrapped, boolean last) {
         this.wrapped = wrapped;
         this.last = last;
      }

      @Override
      public final void render(
         HeroRendererJS renderer,
         ModelBipedMultiLayer model,
         Entity entity,
         int pass,
         float f,
         float f1,
         float f2,
         float f3,
         float f4,
         float scale,
         boolean hand,
         SlotType slot,
         Runnable runnable
      ) {
         this.renderInternal(renderer, model, entity, pass, () -> {
            if (!this.last) {
               this.renderPart(renderer, model, entity, pass, f, f1, f2, f3, f4, scale, hand, slot, runnable);
            }

            this.wrapped.forEach(t -> t.render(renderer, model, entity, 4, f, f1, f2, f3, f4, scale, hand, slot, runnable));
         });
      }

      protected abstract void renderInternal(HeroRendererJS var1, ModelBipedMultiLayer var2, Entity var3, int var4, Runnable var5);

      protected void renderPart(
         HeroRendererJS renderer,
         ModelBipedMultiLayer model,
         Entity entity,
         int pass,
         float f,
         float f1,
         float f2,
         float f3,
         float f4,
         float scale,
         boolean hand,
         SlotType slot,
         Runnable runnable
      ) {
         runnable.run();
      }
   }
}
