package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import javax.vecmath.Point2f;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface IShapeFormat {
   float[] read(JsonReader var1) throws IOException;

   void render(JsonShape var1, Entity var2, float var3, float var4);

   default void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Point2f, Long> func) {
   }
}
