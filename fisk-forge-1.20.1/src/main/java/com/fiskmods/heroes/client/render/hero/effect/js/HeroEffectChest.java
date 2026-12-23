package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectChest extends HeroEffectJS {
   private BodyPart anchor = BodyPart.BODY;
   private ShapeRenderer[] base;
   private ShapeRenderer[] overlay;
   float extrude = 1.0F;
   float yOffset = 1.0F;
   public float opacity = 1.0F;

   public HeroEffectChest() {
   }

   @Accessor.ParamNames("bodyPart")
   @Accessor.ParamDescs("The body part")
   @Accessor.Desc("Sets this effect to be anchored to the given body part.")
   public HeroEffectJS setAnchor(String s) {
      this.anchor = BodyPart.getOrDefault(s, BodyPart.BODY);
      return this;
   }

   @Accessor.ParamNames("extrude")
   @Accessor.ParamDescs("Amount to extrude by")
   @Accessor.Desc("Sets the distance that this effect will protrude from the chest, in pixels.\n\nCan only be invoked during the init() phase.")
   public HeroEffectJS setExtrude(float extrude) {
      this.assertInit("setExtrude");
      this.extrude = extrude;
      return this;
   }

   @Accessor.ParamNames("yOffset")
   @Accessor.Desc(
      "Sets how far down from the base of the neck that this effect should render. Given in pixels.\n\nCan only be invoked during the init() phase."
   )
   public HeroEffectJS setYOffset(float yOffset) {
      this.assertInit("setYOffset");
      this.yOffset = yOffset;
      return this;
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F && this.base != null && this.overlay != null) {
         super.render();
      }
   }

   @Override
   protected void load(IResourceManager manager) throws IOException {
      if (this.extrude != 0.0F) {
         this.base = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};
         this.overlay = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};

         for (int glint = 0; glint < 2; glint++) {
            float x = 0.0F;
            float y = this.yOffset;
            float defTexWidth = 6.0F;
            float defTexX = 20.0F + (8.0F - defTexWidth) / 2.0F;
            float defTexY = y + (glint == 1 ? 4 : 20);
            float texHeight = 2.0F;

            for (int layer = 0; layer < 2; layer++) {
               ShapeRenderer renderer = new ShapeRenderer[]{this.base[glint], this.overlay[glint]}[layer];
               float texY = defTexY;
               float texX = defTexX;
               float texWidth = defTexWidth;
               y = this.yOffset;
               if (layer == 1) {
                  texY += 16.0F;
               }

               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.build();
               texX = defTexX;
               texWidth = defTexWidth;
               y += 2.0F;
               texY += 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.build();
               texX = defTexX;
               texWidth = defTexWidth;
               y += 2.0F;
               texY += 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.build();
            }
         }
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectChest.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final BodyPart anchor;
      private final ShapeRenderer[] base;
      private final ShapeRenderer[] overlay;
      private final float opacity;

      public Renderer(HeroEffectChest effect) {
         this.anchor = effect.anchor;
         this.base = effect.base;
         this.overlay = effect.overlay;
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
         if ((!hand || this.anchor == BodyPart.RIGHT_ARM) && renderer.isPassTextured(pass)) {
            ModelRenderer r = this.anchor.getPart(model);
            this.pushAlpha(this.opacity, true, true);
            model.renderParts(entity, r, scale, anim -> {
               int glint = pass == 2 ? 1 : 0;
               float s = 1.1F;
               this.pushTexture();
               renderer.bindDefaultTexture(pass);
               GL11.glPushMatrix();
               GL11.glEnable(2884);
               r.postRender(scale);
               this.base[glint].render(scale);
               GL11.glTranslatef(r.offsetX, r.offsetY, r.offsetZ);
               GL11.glTranslatef(r.rotationPointX * scale, r.rotationPointY * scale, r.rotationPointZ * scale);
               GL11.glScalef(s, s, s);
               GL11.glTranslatef(-r.offsetX, -r.offsetY, -r.offsetZ);
               GL11.glTranslatef(-r.rotationPointX * scale, -r.rotationPointY * scale, -r.rotationPointZ * scale);
               GL11.glTranslatef(0.0F, -0.5F * scale, 0.0F);
               this.overlay[glint].render(scale);
               GL11.glDisable(2884);
               GL11.glPopMatrix();
               this.popTexture();
            });
            this.popAlpha();
         }
      }
   }
}
