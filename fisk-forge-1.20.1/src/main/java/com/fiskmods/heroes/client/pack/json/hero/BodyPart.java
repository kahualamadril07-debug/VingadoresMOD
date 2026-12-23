package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public enum BodyPart {
   HEAD("head"),
   HEADWEAR("headwear"),
   BODY("body"),
   RIGHT_ARM("rightArm"),
   LEFT_ARM("leftArm"),
   RIGHT_LEG("rightLeg"),
   LEFT_LEG("leftLeg");

   public final String name;

   BodyPart(String s) {
      this.name = s;
   }

   public ModelRenderer getPart(HumanoidModel model) {
      switch (this) {
         case HEAD:
            return model.bipedHead;
         case HEADWEAR:
            return model.bipedHeadwear;
         case BODY:
            return model.bipedBody;
         case LEFT_ARM:
            return model.bipedLeftArm;
         case LEFT_LEG:
            return model.bipedLeftLeg;
         case RIGHT_ARM:
            return model.bipedRightArm;
         case RIGHT_LEG:
            return model.bipedRightLeg;
         default:
            return null;
      }
   }

   public ModelRenderer[] getPartL2(ModelBipedMultiLayer model) {
      switch (this) {
         case HEAD:
            return model.bipedHeadwear;
         case HEADWEAR:
         default:
            return null;
         case BODY:
            return model.bipedBodyL2;
         case LEFT_ARM:
            return model.bipedLeftArmL2;
         case LEFT_LEG:
            return model.bipedLeftLegL2;
         case RIGHT_ARM:
            return model.bipedRightArmL2;
         case RIGHT_LEG:
            return model.bipedRightLegL2;
      }
   }

   public ModelRenderer getPartL2(ModelBipedMultiLayer model, int pass) {
      ModelRenderer[] r = this.getPartL2(model);
      return r != null ? r[pass == 2 ? 1 : 0] : null;
   }

   public BodyPart opposite() {
      switch (this) {
         case LEFT_ARM:
            return RIGHT_ARM;
         case LEFT_LEG:
            return RIGHT_LEG;
         case RIGHT_ARM:
            return LEFT_ARM;
         case RIGHT_LEG:
            return LEFT_LEG;
         default:
            return this;
      }
   }

   public static BodyPart get(String name) {
      for (BodyPart part : values()) {
         if (name.equals(part.name)) {
            return part;
         }
      }

      return null;
   }

   public static BodyPart getOrDefault(String name, BodyPart def) {
      BodyPart part = get(name);
      return part != null ? part : def;
   }
}
