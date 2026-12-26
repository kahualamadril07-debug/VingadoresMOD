// Port fiel do original 1.7.10 (Fase 6l) - beam em linha simples (+bloom por camadas).
// NOTA (1.21.1): Tessellator/glLineWidth viram BufferBuilder LINES (largura de
// linha do GL nao existe no pipeline — padrao F6k/shape); field_74348_k vira
// graphicsMode ordinal; setLighting/resetLighting nao existem no port (F6h).
package com.fiskmods.heroes.client.pack.json.beam;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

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
      float partialTicks,
      PoseStack pose
   ) {
      if (this.bloom == null) {
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
         buffer.addVertex(pose.last().pose(), (float)src.x, (float)src.y, (float)src.z).setColor((float)color.x, (float)color.y, (float)color.z, opacity0);
         buffer.addVertex(pose.last().pose(), (float)dst.x, (float)dst.y, (float)dst.z).setColor((float)color.x, (float)color.y, (float)color.z, opacity1);
         BufferUploader.drawWithShader(buffer.build());
      } else {
         int layers = Math.max((int)((6 + MC.options.graphicsMode().get().ordinal() * 10) * this.bloom.getQuality()), 2);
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

            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
            buffer.addVertex(pose.last().pose(), (float)src.x, (float)src.y, (float)src.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha * opacity0);
            buffer.addVertex(pose.last().pose(), (float)dst.x, (float)dst.y, (float)dst.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha * opacity1);
            BufferUploader.drawWithShader(buffer.build());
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
            // NOTA (1.21.1): SHRenderHelper.setLighting nao existe no port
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
            // NOTA (1.21.1): SHRenderHelper.resetLighting nao existe no port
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
