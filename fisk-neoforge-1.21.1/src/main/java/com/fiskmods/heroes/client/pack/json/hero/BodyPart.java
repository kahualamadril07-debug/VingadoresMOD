// Port fiel do original 1.7.10 (Fase 6a) - partes do corpo do modelo bipede.
package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import net.minecraft.client.model.geom.ModelPart;

/**
 * NOTA (1.21.1): nao existe ModelBiped/ModelRenderer — getPart opera sobre o
 * ModelBipedMultiLayer do port, que carrega as pecas base (head/body/...)
 * como ModelPart. Os campos SRG do original (field_78116_c etc.) viram os
 * campos nomeados do holder.
 */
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

   public ModelPart getPart(ModelBipedMultiLayer model) {
      switch (this) {
         case HEAD:
            return model.head;
         case HEADWEAR:
            return model.hatLayer;
         case BODY:
            return model.body;
         case LEFT_ARM:
            return model.leftArm;
         case LEFT_LEG:
            return model.leftLeg;
         case RIGHT_ARM:
            return model.rightArm;
         case RIGHT_LEG:
            return model.rightLeg;
         default:
            return null;
      }
   }

   public ModelPart[] getPartL2(ModelBipedMultiLayer model) {
      switch (this) {
         case HEAD:
            return model.headL2;
         case HEADWEAR:
         default:
            return null;
         case BODY:
            return model.bodyL2;
         case LEFT_ARM:
            return model.leftArmL2;
         case LEFT_LEG:
            return model.leftLegL2;
         case RIGHT_ARM:
            return model.rightArmL2;
         case RIGHT_LEG:
            return model.rightLegL2;
      }
   }

   public ModelPart getPartL2(ModelBipedMultiLayer model, int pass) {
      ModelPart[] r = this.getPartL2(model);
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
