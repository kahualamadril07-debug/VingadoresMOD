package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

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

   public ModelRenderer getPart(ModelBiped model) {
      switch (this) {
         case HEAD:
            return model.field_78116_c;
         case HEADWEAR:
            return model.field_78114_d;
         case BODY:
            return model.field_78115_e;
         case LEFT_ARM:
            return model.field_78113_g;
         case LEFT_LEG:
            return model.field_78124_i;
         case RIGHT_ARM:
            return model.field_78112_f;
         case RIGHT_LEG:
            return model.field_78123_h;
         default:
            return null;
      }
   }

   public ModelRenderer[] getPartL2(ModelBipedMultiLayer model) {
      switch (this) {
         case HEAD:
            return model.field_78114_d;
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
