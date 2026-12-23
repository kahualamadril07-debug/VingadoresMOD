package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class BeamRendererLine implements IBeamRenderer {
   private static float prevLineWidth;
   private boolean isGlowing = true;
   private Bloom bloom;

   public BeamRendererLine() {
   }

   @Override
   public void render(
      Entity anchor,
      float width,
      float height,
      float beamScale,
      Long seed,
      Vec3 src,
      Vec3 dst,
      Vec3 color,
      float opacity0,
      float opacity1,
      float scale0,
      float scale1,
      float time,
      float scale,
      boolean isClientPlayer,
      boolean isFirstPerson,
      float partialTicks
   ) {
      Tessellator tessellator = Tessellator.instance;
      if (this.bloom == null) {
         double w = (width + height) * scale * 400.0F;
         tessellator.startDrawing(3);
         GL11.glLineWidth((float)((isFirstPerson ? w * 2.0 : w) * scale0));
         tessellator.setColorRGBA_F((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, opacity0);
         tessellator.addVertex(src.xCoord, src.yCoord, src.zCoord);
         GL11.glLineWidth((float)((isFirstPerson ? w * 2.0 : w) * scale1));
         tessellator.setColorRGBA_F((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, opacity1);
         tessellator.addVertex(dst.xCoord, dst.yCoord, dst.zCoord);
         tessellator.draw();
      } else {
         int layers = Math.max(Mth.floor_double((6 + MC.gameSettings.ambientOcclusion * 10) * this.bloom.getQuality()), 2);
         float alpha = 1.0F / layers * this.bloom.getStrength();
         if (alpha * opacity0 < 1.0F && alpha * opacity1 < 1.0F || this.isGlowing) {
            GL11.glDepthMask(false);
         }

         for (int layer = 1; layer <= layers; layer++) {
            double size = 0.0;
            if (layer < layers) {
               size = Math.pow((double)layer / layers, this.bloom.getDropoff()) * this.bloom.getSpread();
            } else {
               alpha = 1.0F;
               if (opacity1 >= 1.0F && opacity0 >= 1.0F && !this.isGlowing) {
                  GL11.glDepthMask(true);
               }
            }

            double w = (width + height + size * 2.0) * scale * 400.0;
            tessellator.startDrawing(3);
            GL11.glLineWidth((float)((isFirstPerson ? w * 2.0 : w) * scale0));
            tessellator.setColorRGBA_F((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, alpha * opacity0);
            tessellator.addVertex(src.xCoord, src.yCoord, src.zCoord);
            GL11.glLineWidth((float)((isFirstPerson ? w * 2.0 : w) * scale1));
            tessellator.setColorRGBA_F((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, alpha * opacity1);
            tessellator.addVertex(dst.xCoord, dst.yCoord, dst.zCoord);
            tessellator.draw();
         }
      }
   }

   @Override
   public void preRender(boolean isAlreadyGlowing) {
      if (this.isGlowing) {
         GL11.glShadeModel(7425);
         GL11.glBlendFunc(770, 32772);
         if (!isAlreadyGlowing) {
            GL11.glEnable(3042);
            GL11.glDisable(2896);
            GL11.glAlphaFunc(516, 0.003921569F);
            SHRenderHelper.setLighting(15728880);
         }
      }

      GL11.glDisable(3553);
      prevLineWidth = GL11.glGetFloat(2849);
   }

   @Override
   public void postRender(boolean isAlreadyGlowing) {
      GL11.glLineWidth(prevLineWidth);
      GL11.glEnable(3553);
      GL11.glDepthMask(true);
      if (this.isGlowing) {
         if (!isAlreadyGlowing) {
            SHRenderHelper.resetLighting();
            GL11.glBlendFunc(770, 771);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
         }

         GL11.glShadeModel(7424);
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("isGlowing") && next == JsonToken.BOOLEAN) {
         this.isGlowing = in.nextBoolean();
      } else if (name.equals("bloom")) {
         this.bloom = Bloom.read(in);
      } else {
         in.skipValue();
      }
   }
}
