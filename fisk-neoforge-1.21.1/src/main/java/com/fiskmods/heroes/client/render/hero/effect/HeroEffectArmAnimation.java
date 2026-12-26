// Port fiel do original 1.7.10 (Fase 6e) - pose de bracos (aiming/sword) por dados.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.common.data.var.Vars;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;

public class HeroEffectArmAnimation extends HeroEffectJson {
   protected FloatData rightArm = FloatData.create(Vars.AIMING_TIMER::interpolate);
   protected FloatData leftArm = FloatData.NULL;
   protected FloatData swordPose = FloatData.NULL;

   public HeroEffectArmAnimation() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return false;
   }

   public float rightArm(Entity entity) {
      return this.rightArm.get(entity, 0.0F);
   }

   public float leftArm(Entity entity) {
      return this.leftArm.get(entity, 0.0F);
   }

   public float swordPose(Entity entity) {
      return this.swordPose.get(entity, 0.0F);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("dataRArmPose")) {
         this.rightArm = FloatData.read(in);
      } else if (name.equals("dataLArmPose")) {
         this.leftArm = FloatData.read(in);
      } else if (name.equals("dataSwordPose")) {
         this.swordPose = FloatData.read(in);
      }
   }
}
