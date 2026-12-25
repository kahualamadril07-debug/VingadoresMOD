package com.fiskmods.fisktag.client.render.weapon;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.pack.js.hero.BeamRendererHolder;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.js.hero.CubeOffset;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ShapeHolder;
import com.fiskmods.heroes.client.pack.json.beam.BeamAspect;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.shape.JsonShape;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.util.function.QuadConsumer;
import java.util.List;
import com.fiskmods.heroes.client.compat.util.vector.Point2f;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

@Accessor("JS Renderer Resources")
public class WeaponLineEffect {
   ShapeHolder shapeHolder;
   BeamRendererHolder rendererHolder;
   public final CachedColor color = new CachedColor();
   public float progress = 1.0F;
   public float opacity = 1.0F;
   protected final Point3f offset = new Point3f();
   protected final Point3f rotation = new Point3f();
   protected final Point3f renderScale = new Point3f();
   private CubeOffset cubeOffset;
   boolean render;

   public WeaponLineEffect() {
   }

   public WeaponLineEffect setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   public WeaponLineEffect setRotation(float x, float y, float z) {
      this.rotation.set(x, y, z);
      return this;
   }

   public WeaponLineEffect setScale(float x, float y, float z) {
      this.renderScale.set(x, y, z);
      return this;
   }

   public WeaponLineEffect setScale(float scale) {
      return this.setScale(scale, scale, scale);
   }

   @Accessor.ParamNames("shape")
   @Accessor.ParamDescs("The shape resource object")
   @Accessor.Desc("Sets the shape to use when rendering the lines.")
   public WeaponLineEffect setShape(ShapeHolder obj) {
      this.shapeHolder = obj;
      return this;
   }

   @Accessor.ParamNames("beamRenderer")
   @Accessor.ParamDescs("The beam renderer resource object")
   @Accessor.Desc("Sets the beam renderer to use when rendering the lines.")
   public WeaponLineEffect setRenderer(BeamRendererHolder obj) {
      this.rendererHolder = obj;
      return this;
   }

   @Accessor.ParamNames("offset")
   @Accessor.ParamDescs("The cube offset to apply")
   @Accessor.Desc("Anchors this effect to the offset from a cube.")
   public WeaponLineEffect setAnchorCube(CubeOffset obj) {
      this.cubeOffset = obj;
      return this;
   }

   @Accessor.Desc("Renders this effect in its current state. \n\nONLY invoke during the render() phase!")
   public void render() {
      if (this.opacity > 0.0F
         && this.progress > 0.0F
         && this.shapeHolder != null
         && (HolderAccess.get(this.shapeHolder) != null || !HolderAccess.getLines(this.shapeHolder).isEmpty())) {
         this.render = true;
      }
   }

   private void doRender(
      LivingEntity entity, ItemStack stack, FiskTagWeapon weapon, float time, float partialTicks, boolean isClientPlayer, boolean isFirstPerson
   ) {
      float scale = 0.0625F;
      GL11.glPushMatrix();
      if (this.cubeOffset != null) {
         HolderAccess.primeAndPostRender(this.cubeOffset, entity, false, scale, GLProxy.RENDER);
      }

      GL11.glTranslatef(-this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
      SHRenderHelper.applyRotation(this.rotation, 1.0F, 1.0F, 1.0F);
      SHRenderHelper.applyScale(this.renderScale);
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
               scale,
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

      GL11.glPopMatrix();
   }

   static void renderAll(LivingEntity entity, ItemStack stack, FiskTagWeapon weapon, JSWeaponRenderer js) {
      if (entity != null && js.lines.stream().anyMatch(t -> t.render)) {
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
         boolean isFirstPerson = isClientPlayer && Minecraft.getInstance().gameSettings.thirdPersonView == 0;
         boolean flag = GL11.glGetBoolean(2884);
         float alpha = SHRenderHelper.getAlpha();
         float partialTicks = FiskHeroes.proxy.getRenderTick();
         float time = entity.tickCount + partialTicks;
         SHRenderHelper.setupRenderHero(true);
         GL11.glEnable(2884);

         for (WeaponLineEffect effect : js.lines) {
            if (effect.render) {
               effect.doRender(entity, stack, weapon, time, partialTicks, isClientPlayer, isFirstPerson);
            }

            effect.render = false;
         }

         if (!flag) {
            GL11.glDisable(2884);
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
         SHRenderHelper.finishRenderHero(true);
      }
   }
}
