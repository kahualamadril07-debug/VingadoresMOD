package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.client.SHResourceHandler;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtils;

/** Port fiel de JsonTrailParticles (1.7.10): partículas do rastro — constantes originais. */
public class JsonTrailParticles extends JsonConstantContainer {
   private final JsonConstant<String> texture = this.init("texture", String.class, "");
   private final JsonConstant<Float> motion = this.init("motion", Float.class, 0.0F);
   private final JsonConstant<Float> speed = this.init("speed", Float.class, 1.0F);
   private final JsonConstant<Integer> fade = this.init("fade", Integer.class, 10);
   private final JsonConstant<Integer> density = this.init("density", Integer.class, 6);
   private final JsonConstant<Float> differ = this.init("differ", Float.class, 0.435F);
   private final JsonConstant<Float> opacity = this.init("opacity", Float.class, 1.0F);
   private final JsonConstant<Float> scale = this.init("scale", Float.class, 1.0F);
   private ResourceLocation textureLocation;

   public JsonTrailParticles() {
   }

   @Override
   public void postInit(JsonTrail trail) throws IOException {
      super.postInit(trail);
      if (StringUtils.isNullOrEmpty(this.texture.get())) {
         this.textureLocation = ResourceLocation.parse("fiskheroes:missing"); // fiel: TextureHelper.MISSING_TEXTURE (render fase 4)
      } else {
         SHResourceHandler.loadAndListen(this.textureLocation = ResourceLocation.parse(this.texture.get()));
      }
   }

   public ResourceLocation getTexture() {
      return this.textureLocation;
   }

   public Float getMotion() {
      return this.motion.get();
   }

   public Float getSpeed() {
      return this.speed.get();
   }

   public Integer getFade() {
      return this.fade.get();
   }

   public Integer getDensity() {
      return this.density.get();
   }

   public Float getDiffer() {
      return this.differ.get();
   }

   public Float getOpacity() {
      return this.opacity.get();
   }

   public Float getScale() {
      return this.scale.get();
   }
}
