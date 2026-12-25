package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.MeshHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.CapeRenderHandler;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectCape extends HeroEffectJS {
   private MeshHolder meshHolder;
   public final MultiTexture texture = MultiTexture.undefined();
   private BodyPart anchor = BodyPart.BODY;
   private final Point3f offset = new Point3f();
   @Accessor.Desc("Used for \"freezing\" the cape in a rigid, non-moving state. 1.0 = fully rigid.")
   public float rigid;
   @Accessor.Desc("How long this cape should be, in pixels.")
   public float length = 24.0F;
   @Accessor.Desc("How wide this cape should be, in pixels.")
   public float width = 14.0F;
   public float opacity = 1.0F;

   public HeroEffectCape() {
   }

   @Accessor.ParamNames("mesh")
   @Accessor.ParamDescs("The mesh resource object")
   @Accessor.Desc("Sets the mesh to render.")
   public HeroEffectJS setMesh(MeshHolder mesh) {
      this.meshHolder = mesh;
      return this;
   }

   @Accessor.ParamNames("bodyPart")
   @Accessor.ParamDescs("The body part")
   @Accessor.Desc("Sets this effect to be anchored to the given body part.")
   public HeroEffectJS setAnchor(String s) {
      this.anchor = BodyPart.getOrDefault(s, BodyPart.BODY);
      return this;
   }

   public HeroEffectJS setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F && this.meshHolder != null) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectCape.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final MeshHolder meshHolder;
      private final MultiTexture texture;
      private final BodyPart anchor;
      private final Point3f offset;
      private final float rigid;
      private final float length;
      private final float width;
      private final float opacity;

      public Renderer(HeroEffectCape effect) {
         this.meshHolder = effect.meshHolder;
         this.texture = MultiTexture.copy(effect.texture);
         this.anchor = effect.anchor;
         this.offset = new Point3f(effect.offset);
         this.rigid = effect.rigid;
         this.length = effect.length;
         this.width = effect.width;
         this.opacity = effect.opacity;
      }

      @Override
      public void render(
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
         if ((!hand || this.anchor == BodyPart.RIGHT_ARM) && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass))) {
            ModelRenderer r = this.anchor.getPart(model);
            this.pushAlpha(this.opacity, true, true);
            GL11.glPushMatrix();
            GL11.glTranslatef(-this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
            model.renderParts(entity, r, scale, anim -> this.renderCape(renderer, model, r, entity, pass));
            GL11.glPopMatrix();
            this.popAlpha();
         }
      }

      private void renderCape(HeroRendererJS renderer, ModelBipedMultiLayer model, ModelRenderer r, Entity entity, int pass) {
         this.pushTexture();
         renderer.bindTexture(entity, this.texture, pass);
         CapeRenderHandler.renderCape(renderer, model, r, entity, pass, this.meshHolder, this.texture, this.anchor, this.rigid, this.length, this.width);
         this.popTexture();
      }
   }
}
