package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.BeamRendererHolder;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ShapeHolder;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.shape.JsonShape;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.util.function.QuadConsumer;
import java.util.List;
import com.fiskmods.heroes.client.compat.util.vector.Point2f;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectLines extends AbstractHeroEffectPositioned {
   ShapeHolder shapeHolder;
   BeamRendererHolder rendererHolder;
   public final CachedColor color = new CachedColor();
   public float progress = 1.0F;
   public float opacity = 1.0F;

   public HeroEffectLines() {
      super(BodyPart.RIGHT_ARM);
   }

   @Accessor.ParamNames("shape")
   @Accessor.ParamDescs("The shape resource object")
   @Accessor.Desc("Sets the shape to use when rendering the lines.")
   public HeroEffectJS setShape(ShapeHolder obj) {
      this.shapeHolder = obj;
      return this;
   }

   @Accessor.ParamNames("beamRenderer")
   @Accessor.ParamDescs("The beam renderer resource object")
   @Accessor.Desc("Sets the beam renderer to use when rendering the lines.")
   public HeroEffectJS setRenderer(BeamRendererHolder obj) {
      this.rendererHolder = obj;
      return this;
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F
         && this.progress > 0.0F
         && this.shapeHolder != null
         && (HolderAccess.get(this.shapeHolder) != null || !HolderAccess.getLines(this.shapeHolder).isEmpty())) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return true;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectLines.Renderer(this);
   }

   private static class Renderer extends AbstractHeroEffectPositioned.Renderer {
      private final ShapeHolder shapeHolder;
      private final BeamRendererHolder rendererHolder;
      private final CachedColor color;
      private final float progress;
      private final float opacity;

      public Renderer(HeroEffectLines effect) {
         super(effect);
         this.shapeHolder = new ShapeHolder(effect.shapeHolder);
         this.rendererHolder = effect.rendererHolder;
         this.color = new CachedColor(effect.color);
         this.progress = effect.progress;
         this.opacity = effect.opacity;
      }

      @Override
      protected AbstractHeroEffectPositioned.MirrorScalingMode getMirrorMode() {
         return AbstractHeroEffectPositioned.MirrorScalingMode.SCALED;
      }

      @Override
      protected boolean canRenderPass(int pass) {
         return pass == 1;
      }

      private void render(Entity entity, float time, float scale, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
         JsonShape shape = HolderAccess.get(this.shapeHolder);
         List<ShapeHolder.Line> lines = HolderAccess.getLines(this.shapeHolder);
         JsonBeam type;
         if (this.rendererHolder == null || (type = HolderAccess.get(this.rendererHolder)) == null) {
            type = SHResourceHandler.getHeatVisionBeam();
         }

         for (BeamAspect aspect : type.aspects) {
            QuadConsumer<Vec3, Vec3, Point2f, Long> func = (srcx, dstx, size, seed) -> aspect.renderer
               .render(
                  entity,
                  size,
                  aspect.scale,
                  seed,
                  srcx,
                  dstx,
                  this.color.toVector(),
                  this.opacity * aspect.opacityStart,
                  this.opacity * aspect.opacityEnd,
                  1.0F,
                  1.0F,
                  time,
                  scale / 16.0F,
                  isClientPlayer,
                  isFirstPerson,
                  partialTicks
               );
            aspect.renderer.preRender(true);
            if (shape != null) {
               shape.dataFormat.format.renderLines(shape, entity, scale, this.progress, time, func);
            }

            for (ShapeHolder.Line line : lines) {
               Vec3 src = Vec3.create(line.start.x * scale, line.start.y * scale, line.start.z * scale);
               Vec3 dst = Vec3.create(line.end.x * scale, line.end.y * scale, line.end.z * scale);
               if (this.progress > 0.0F) {
                  dst = Vectors.interpolate(dst, src, this.progress);
               }

               func.accept(src, dst, line.size, line.seed);
            }

            aspect.renderer.postRender(true);
         }
      }

      @Override
      protected void render(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand) {
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && Minecraft.getInstance().gameSettings.thirdPersonView == 0;
         boolean flag = GL11.glGetBoolean(2884);
         float alpha = SHRenderHelper.getAlpha();
         float partialTicks = FiskHeroes.proxy.getRenderTick();
         float time = entity.tickCount + partialTicks;
         GL11.glEnable(2884);
         this.pushTexture();
         super.renderAll(model, entity, pass, scale, hand, mirrored -> this.render(entity, time, scale, isClientPlayer, isFirstPerson, partialTicks));
         if (!flag) {
            GL11.glDisable(2884);
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
         this.popTexture();
      }
   }
}
