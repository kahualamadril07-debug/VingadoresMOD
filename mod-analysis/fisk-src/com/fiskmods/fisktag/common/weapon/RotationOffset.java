package com.fiskmods.fisktag.common.weapon;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class RotationOffset {
   public static final RotationOffset ZERO = new RotationOffset(0.0F, 0.0F);
   public final float yaw;
   public final float pitch;

   public RotationOffset(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   public Vec3 get(Entity entity, float offsetPitch, float offsetYaw) {
      float f1 = MathHelper.func_76134_b(-this.yaw - offsetYaw - (float) Math.PI);
      float f2 = MathHelper.func_76126_a(-this.yaw - offsetYaw - (float) Math.PI);
      float f3 = -MathHelper.func_76134_b(this.pitch + offsetPitch);
      float f4 = MathHelper.func_76126_a(this.pitch + offsetPitch);
      Vec3 v = Vec3.func_72443_a(f2 * f3, f4, f1 * f3);
      v.func_72440_a((float)Math.toRadians(-entity.field_70125_A));
      v.func_72442_b((float)Math.toRadians(-entity.field_70177_z));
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
