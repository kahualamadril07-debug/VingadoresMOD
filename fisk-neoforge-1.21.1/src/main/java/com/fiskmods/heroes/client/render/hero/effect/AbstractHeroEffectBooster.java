// Port fiel do original 1.7.10 (Fase 6i) - base dos boosters de chama (velocidade -> escala, icones de fogo).
// NOTA (1.21.1): IIcon[] vira TextureAtlasSprite[] via IconTextureMap (padrao
// da F6c); fallback sem icones = fire_0/fire_1 do atlas de blocos (o
// Blocks.fire do 1.7); posicao anterior via xo/yo/zo do 1.21.1.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.texture.IconTextureMap;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public abstract class AbstractHeroEffectBooster extends HeroEffectJson {
   protected float[] size = new float[]{2.0F, 4.0F};
   protected float opacity = 1.0F;
   protected TextureAtlasSprite[] icons;
   protected String icon;
   protected BodyPart anchor = BodyPart.BODY;
   protected FloatData data = FloatData.NULL;

   public AbstractHeroEffectBooster() {
   }

   protected TextureAtlasSprite[] bindIcons() {
      if (this.icons == null) {
         java.util.function.Function<ResourceLocation, TextureAtlasSprite> sprites = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
         return new TextureAtlasSprite[]{
            sprites.apply(ResourceLocation.fromNamespaceAndPath("minecraft", "block/fire_0")),
            sprites.apply(ResourceLocation.fromNamespaceAndPath("minecraft", "block/fire_1"))
         };
      } else {
         return this.icons;
      }
   }

   public void renderBoosters(Entity entity, float[] size, float mult, float scale, BiConsumer<Float, Float> c) {
      double vel = Math.sqrt(
         (entity.xo - entity.getX()) * (entity.xo - entity.getX())
            + (entity.yo - entity.getY()) * (entity.yo - entity.getY())
            + (entity.zo - entity.getZ()) * (entity.zo - entity.getZ())
      );
      double d = Math.sin((entity.tickCount + ClientRenderHandler.renderTick) * 3.0F) / 15.0;
      vel = Mth.clamp(vel, 0.0, 8.0);
      mult = FiskMath.curve(mult);
      mult = (float)(mult * (vel * 2.0 + size[1]));
      mult = (float)(mult - d / 3.0);
      d = ++d * (size[0] * scale);
      SHRenderHelper.setAlpha(this.opacity * Math.max(0.6F, 1.0F - (float)vel / 5.0F));
      c.accept(-((float)d), mult);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else if (name.equals("icon") && next == JsonToken.STRING) {
         this.icon = in.nextString();
         IconTextureMap.listenFor(String.format(this.icon, 0));
         IconTextureMap.listenFor(String.format(this.icon, 1));
      } else if (name.equals("scale") && next == JsonToken.BEGIN_ARRAY) {
         this.size = JsonHelper.readArray(in, new float[2], f -> f);
      } else if (name.equals("opacity") && next == JsonToken.NUMBER) {
         this.opacity = (float)in.nextDouble();
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void load(JsonHeroRenderer json, ResourceManager manager, TextureManager textureManager) throws IOException {
      if (this.icon != null) {
         this.icons = new TextureAtlasSprite[2];
         this.icons[0] = IconTextureMap.get(String.format(this.icon, 0));
         this.icons[1] = IconTextureMap.get(String.format(this.icon, 1));
         if (this.icons[0] == null || this.icons[1] == null) {
            this.icons = null;
         }
      }
   }
}
