package com.fiskmods.fisktag.client.render.weapon;

import com.fiskmods.heroes.client.pack.js.hero.InitializableResource;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.VecMath.Point2f;
import com.google.common.base.Preconditions;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.BufferUploader;
import net.minecraft.server.packs.resources.ResourceManager;

/** Port fiel de WeaponCrosshair (fisktag 1.7.10): mira customizavel do renderer de arma.
 *  NOTA (1.21.1): javax.vecmath.Point2f vira VecMath.Point2f (molde do port);
 *  JsonHelper.readArray2f do port retorna float[] (o original, Point2f) — set(float[]) direto;
 *  o Tessellator imediato vira BufferBuilder POSITION_TEX (molde CachedImage); como no
 *  original, o draw nao bindava textura (o chamador bindava — HudElementWeaponOverlay futuro). */
@Accessor("JS Renderer Resources")
public class WeaponCrosshair extends InitializableResource {
   public final MultiTexture texture = MultiTexture.empty();
   public float opacity = 1.0F;
   public int width = 16;
   public int height = 16;
   public float baseDistance;
   public float dilationDistance;
   public float compressionDistance;
   private String cutoutsRaw;
   private List<WeaponCrosshair.Cutout> cutouts;

   public WeaponCrosshair() {
   }

   @Accessor.ParamNames("obj")
   @Accessor.ParamDescs("Cutout array JSON object")
   @Accessor.Desc("Loads and binds the specified JSON representations of cutout objects to this crosshair.\n\nCan only be invoked during the init() phase.")
   public void setCutouts(Object obj) {
      this.assertInit("setCutouts");
      this.cutoutsRaw = (String)Preconditions.checkNotNull(JsonHelper.fromJSSafe(obj));
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      if (this.cutoutsRaw != null) {
         try {
            JsonReader in = new JsonReader(new StringReader(this.cutoutsRaw));
            Throwable var3 = null;

            try {
               if (in.peek() == JsonToken.BEGIN_ARRAY) {
                  this.cutoutsRaw = null;
                  this.cutouts = new ArrayList<>();
                  in.beginArray();

                  while (in.hasNext()) {
                     WeaponCrosshair.Cutout cutout = this.readCutout(in);
                     if (cutout != null) {
                        this.cutouts.add(cutout);
                     }
                  }

                  in.endArray();
               }
            } catch (Throwable var19) {
               var3 = var19;
               throw var19;
            } finally {
               if (in != null) {
                  if (var3 != null) {
                     try {
                        in.close();
                     } catch (Throwable var18) {
                        var3.addSuppressed(var18);
                     }
                  } else {
                     in.close();
                  }
               }
            }
         } finally {
            if (this.cutouts.isEmpty()) {
               this.cutouts = null;
            }
         }
      }
   }

   void draw(int x, int y, float zLevel, float offset) {
      if (this.cutouts == null) {
         BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         double minX = x - this.width / 2;
         double minY = y - this.height / 2;
         double maxX = minX + this.width;
         double maxY = minY + this.height;
         buffer.addVertex((float)minX, (float)maxY, zLevel).setUv(0.0F, 1.0F);
         buffer.addVertex((float)maxX, (float)maxY, zLevel).setUv(1.0F, 1.0F);
         buffer.addVertex((float)maxX, (float)minY, zLevel).setUv(1.0F, 0.0F);
         buffer.addVertex((float)minX, (float)minY, zLevel).setUv(0.0F, 0.0F);
         BufferUploader.drawWithShader(buffer.build());
      } else {
         float u = 1.0F / this.width;
         float v = 1.0F / this.height;
         this.cutouts.forEach(t -> t.draw(x, y, zLevel, u, v, offset));
      }
   }

   private WeaponCrosshair.Cutout readCutout(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      Point2f pos = new Point2f();
      Point2f size = new Point2f();
      Point2f axis = new Point2f();
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (in.peek() == JsonToken.BEGIN_ARRAY) {
               if (name.equals("pos")) {
                  pos.set(JsonHelper.readArray2f(in));
                  continue;
               }

               if (name.equals("size")) {
                  size.set(JsonHelper.readArray2f(in));
                  continue;
               }

               if (name.equals("axis")) {
                  axis.set(JsonHelper.readArray2f(in));
                  continue;
               }
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new WeaponCrosshair.Cutout(pos, size, axis);
   }

   public class Cutout {
      public final Point2f pos;
      public final Point2f size;
      public final Point2f axis;

      public Cutout(Point2f pos, Point2f size, Point2f axis) {
         this.pos = pos;
         this.size = size;
         this.axis = axis;
      }

      public void draw(int x, int y, float zLevel, float u, float v, float offset) {
         if (!(this.size.x <= 0.0F) && !(this.size.y <= 0.0F)) {
            BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            double minX = x - WeaponCrosshair.this.width / 2 + this.pos.x + this.axis.x * offset;
            double minY = y - WeaponCrosshair.this.height / 2 + this.pos.y + this.axis.y * offset;
            double maxX = minX + this.size.x;
            double maxY = minY + this.size.y;
            buffer.addVertex((float)minX, (float)maxY, zLevel).setUv(u * this.pos.x, v * (this.pos.y + this.size.y));
            buffer.addVertex((float)maxX, (float)maxY, zLevel).setUv(u * (this.pos.x + this.size.x), v * (this.pos.y + this.size.y));
            buffer.addVertex((float)maxX, (float)minY, zLevel).setUv(u * (this.pos.x + this.size.x), v * this.pos.y);
            buffer.addVertex((float)minX, (float)minY, zLevel).setUv(u * this.pos.x, v * this.pos.y);
            BufferUploader.drawWithShader(buffer.build());
         }
      }
   }
}
