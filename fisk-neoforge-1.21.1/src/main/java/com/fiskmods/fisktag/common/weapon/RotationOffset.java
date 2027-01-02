package com.fiskmods.fisktag.common.weapon;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de RotationOffset (1.7.10): Vec3 mutavel vira cadeia xRot/yRot (mesma ordem). */
public class RotationOffset {
   public static final RotationOffset ZERO = new RotationOffset(0.0F, 0.0F);
   public final float yaw;
   public final float pitch;

   public RotationOffset(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   public Vec3 get(Entity entity, float offsetPitch, float offsetYaw) {
      float f1 = Mth.sin(-this.yaw - offsetYaw - (float)Math.PI);
      float f2 = Mth.cos(-this.yaw - offsetYaw - (float)Math.PI);
      float f3 = -Mth.sin(this.pitch + offsetPitch);
      float f4 = Mth.cos(this.pitch + offsetPitch);
      Vec3 v = new Vec3(f2 * f3, f4, f1 * f3);
      v = v.xRot((float)Math.toRadians(-entity.getXRot()));
      v = v.yRot((float)Math.toRadians(-entity.getYRot()));
      return v;
   }

   public Vec3 get(Entity entity) {
      return this.get(entity, 0.0F, 0.0F);
   }

   public static RotationOffset read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return ZERO;
      }

      float yaw = 0.0F;
      float pitch = 0.0F;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("yaw") && in.peek() == JsonToken.NUMBER) {
               yaw = (float)Math.toRadians(in.nextDouble());
               continue;
            }

            if (name.equals("pitch") && in.peek() == JsonToken.NUMBER) {
               pitch = (float)Math.toRadians(in.nextDouble());
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new RotationOffset(yaw, pitch);
   }
}
