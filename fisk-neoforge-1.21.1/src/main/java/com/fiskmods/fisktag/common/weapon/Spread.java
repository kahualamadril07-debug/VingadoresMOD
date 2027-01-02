package com.fiskmods.fisktag.common.weapon;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de Spread (1.7.10): func_70093_af (isSneaking) vira isShiftKeyDown. */
public class Spread {
   public static final Spread DEFAULT = new Spread(1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.5F);
   public final float base;
   public final float moving;
   public final float sneaking;
   public final float sprinting;
   public final float falling;
   public final float scoping;

   public Spread(float base, float moving, float sneaking, float sprinting, float falling, float scoping) {
      this.base = base;
      this.moving = moving;
      this.sneaking = sneaking;
      this.sprinting = sprinting;
      this.falling = falling;
      this.scoping = scoping;
   }

   public float get(LivingEntity entity) {
      float accuracy = this.base;
      float scope;
      if (this.scoping != 1.0F && (scope = Vars.SCOPE_TIMER.get(entity)) > 0.0F) {
         scope = 1.0F - scope;
         accuracy *= FiskMath.lerp(1.0F, this.scoping, 1.0F - scope * scope * scope);
      }

      if (Vars.MOVING.get(entity)) {
         accuracy *= this.moving;
      }

      if (entity.isShiftKeyDown()) {
         accuracy *= this.sneaking;
      }

      if (entity.isSprinting()) {
         accuracy *= this.sprinting;
      }

      if (!SHHelper.isOnGroundOrFlying(entity)) {
         accuracy *= this.falling;
      }

      return accuracy;
   }

   public float apply(LivingEntity entity, float spread) {
      return spread * this.get(entity);
   }

   public static Spread read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      float base = 1.0F;
      float moving = 1.0F;
      float sneaking = 1.0F;
      float sprinting = 1.0F;
      float falling = 1.0F;
      float scoping = 1.0F;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("baseFactor") && in.peek() == JsonToken.NUMBER) {
               base = (float)in.nextDouble();
               continue;
            }

            if (name.equals("movingFactor") && in.peek() == JsonToken.NUMBER) {
               moving = (float)in.nextDouble();
               continue;
            }

            if (name.equals("sneakingFactor") && in.peek() == JsonToken.NUMBER) {
               sneaking = (float)in.nextDouble();
               continue;
            }

            if (name.equals("sprintingFactor") && in.peek() == JsonToken.NUMBER) {
               sprinting = (float)in.nextDouble();
               continue;
            }

            if (name.equals("fallingFactor") && in.peek() == JsonToken.NUMBER) {
               falling = (float)in.nextDouble();
               continue;
            }

            if (name.equals("scopingFactor") && in.peek() == JsonToken.NUMBER) {
               scoping = (float)in.nextDouble();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new Spread(base, moving, sneaking, sprinting, falling, scoping);
   }
}
