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
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;

public abstract class AbstractHeroEffectBooster extends HeroEffectJson {
   protected float[] size = new float[]{2.0F, 4.0F};
   protected float opacity = 1.0F;
   protected IIcon[] icons;
   protected String icon;
   protected BodyPart anchor = BodyPart.BODY;
   protected FloatData data = FloatData.NULL;

   public AbstractHeroEffectBooster() {
   }

   protected IIcon[] bindIcons() {
      if (this.icons == null) {
         this.mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
         return new IIcon[]{Blocks.field_150480_ab.func_149840_c(0), Blocks.field_150480_ab.func_149840_c(1)};
      } else {
         this.mc.func_110434_K().func_110577_a(IconTextureMap.LOCATION);
         return this.icons;
      }
   }

   public void renderBoosters(Entity entity, float[] size, float mult, float scale, BiConsumer<Float, Float> c) {
      double vel = Math.sqrt(
         (entity.field_70169_q - entity.field_70165_t) * (entity.field_70169_q - entity.field_70165_t)
            + (entity.field_70167_r - entity.field_70163_u) * (entity.field_70167_r - entity.field_70163_u)
            + (entity.field_70166_s - entity.field_70161_v) * (entity.field_70166_s - entity.field_70161_v)
      );
      double d = Math.sin((entity.field_70173_aa + ClientRenderHandler.renderTick) * 3.0F) / 15.0;
      vel = MathHelper.func_151237_a(vel, 0.0, 8.0);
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
   public void load(JsonHeroRenderer json, IResourceManager manager, TextureManager textureManager) throws IOException {
      if (this.icon != null) {
         this.icons = new IIcon[2];
         this.icons[0] = IconTextureMap.get(String.format(this.icon, 0));
         this.icons[1] = IconTextureMap.get(String.format(this.icon, 1));
         if (this.icons[0] == null || this.icons[1] == null) {
            this.icons = null;
         }
      }
   }
}
