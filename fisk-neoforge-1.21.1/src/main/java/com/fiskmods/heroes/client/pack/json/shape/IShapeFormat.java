// Port fiel do original 1.7.10 (Fase 6k) - formato de dados de um JsonShape.
// NOTA (1.21.1): o render() via Tessellator (line strip + cor GL implicita)
// vira BufferBuilder LINES (padrao SHRenderHooks.drawLightningLine) com
// PoseStack/cor explicitos; javax.vecmath vira util.VecMath.
package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface IShapeFormat {
   float[] read(JsonReader var1) throws IOException;

   void render(JsonShape var1, Entity var2, float var3, float var4, PoseStack var5, Vec3 var6, float var7);

   default void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, com.fiskmods.heroes.util.VecMath.Point2f, Long> func) {
   }
}
