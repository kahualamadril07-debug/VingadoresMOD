package com.fiskmods.fisktag.common.weapon;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de Recoil (1.7.10): rotationPitch (field_70125_A) vira getXRot/setXRot. */
public class Recoil {
   public static final Recoil NONE = new Recoil(0.0F, 0.0F);
   public static final Recoil DEFAULT = new Recoil(0.5F, 1.5F);
   public final float amount;
   public final float cameraShake;

   public Recoil(float amount, float cameraShake) {
      this.amount = amount;
      this.cameraShake = cameraShake;
   }

   public void apply(LivingEntity entity, SplitShort side) {
      entity.setXRot(entity.getXRot() - this.amount);
      if (this.cameraShake != 0.0F && entity.level().isClientSide && FiskHeroes.proxy.isClientPlayer(entity)) {
         GunEffectManager.shake(side.ordinal(), this.cameraShake);
      }
   }

   public static Recoil read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return NONE;
      }

      float amount = 0.0F;
      float cameraShake = 0.0F;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("amount") && in.peek() == JsonToken.NUMBER) {
               amount = (float)in.nextDouble();
               continue;
            }

            if (name.equals("cameraShake") && in.peek() == JsonToken.NUMBER) {
               cameraShake = (float)in.nextDouble();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new Recoil(amount, cameraShake);
   }
}
