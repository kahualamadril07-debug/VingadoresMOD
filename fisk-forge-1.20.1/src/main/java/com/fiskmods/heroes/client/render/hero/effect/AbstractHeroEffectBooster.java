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
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;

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
         this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         return new IIcon[]{Blocks.fire.getFireIcon(0), Blocks.fire.getFireIcon(1)};
      } else {
         this.mc.getTextureManager().bindTexture(IconTextureMap.LOCATION);
         return this.icons;
      }
   }

   public void renderBoosters(Entity entity, float[] size, float mult, float scale, BiConsumer<Float, Float> c) {
      double vel = Math.sqrt(
         (entity.prevPosX - entity.posX) * (entity.prevPosX - entity.posX)
            + (entity.prevPosY - entity.posY) * (entity.prevPosY - entity.posY)
            + (entity.prevPosZ - entity.posZ) * (entity.prevPosZ - entity.posZ)
      );
      double d = Math.sin((entity.ticksExisted + ClientRenderHandler.renderTick) * 3.0F) / 15.0;
      vel = Mth.clamp_double(vel, 0.0, 8.0);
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
