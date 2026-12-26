// Port fiel do original 1.7.10 (Fase 6l) - renderer de um aspecto de beam.
// NOTA (1.21.1): PoseStack explicito no render (era a matriz GL implicita —
// faceVec/translate/spin viram transforms na pilha); Point2f do shim VecMath.
package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.util.VecMath.Point2f;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface IBeamRenderer {
   Minecraft MC = Minecraft.getInstance();

   default void render(
      Entity anchor,
      Point2f size,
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
      this.render(
         anchor,
         size.x * beamScale,
         size.y * beamScale,
         beamScale,
         seed,
         src,
         dst,
         color,
         opacity0,
         opacity1,
         scale0,
         scale1,
         time,
         scale,
         isClientPlayer,
         isFirstPerson,
         partialTicks,
         pose
      );
   }

   void render(
      Entity var1,
      float var2,
      float var3,
      float var4,
      Long var5,
      Vec3 var6,
      Vec3 var7,
      Vec3 var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      boolean var15,
      boolean var16,
      float var17,
      PoseStack var18
   );

   void preRender(boolean var1);

   void postRender(boolean var1);

   void read(JsonReader var1, String var2, JsonToken var3) throws IOException;
}
