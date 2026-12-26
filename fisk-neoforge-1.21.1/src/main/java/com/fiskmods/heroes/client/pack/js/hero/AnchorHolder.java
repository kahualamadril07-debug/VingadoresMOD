// Port fiel do original 1.7.10 (Fase 6c) - ancora de render (parte do corpo + offset de cubo opcional).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.mapper.Accessor;

@Accessor.HasDefaultValue
@Accessor("JS Renderer Resources")
public class AnchorHolder {
   private BodyPart defaultPart;
   BodyPart bodyPart;
   CubeOffset offset;
   private boolean ignore;

   public AnchorHolder(BodyPart part) {
      this.bodyPart = part;
      this.defaultPart = part;
   }

   public AnchorHolder(AnchorHolder anchor) {
      this.defaultPart = anchor.defaultPart;
      this.bodyPart = anchor.bodyPart;
      this.offset = anchor.offset;
      this.ignore = anchor.ignore;
   }

   void postRender(boolean mirror, float scale, GLProxy gl) {
      if (this.offset != null && !this.ignore) {
         this.offset.postRender(mirror, this.hasMirror(), scale, gl);
      }
   }

   @Accessor.Hide
   public boolean is(BodyPart part) {
      return this.bodyPart == part || this.ignore;
   }

   @Accessor.Hide
   public boolean shouldIgnoreAnchor() {
      return this.ignore;
   }

   @Accessor.Desc("Checks if the body part that this anchor is set to has a symmetrical counterpart. (Such as a left/right)")
   public boolean hasMirror() {
      return this.bodyPart != this.bodyPart.opposite();
   }

   @Accessor.ParamNames("ignore")
   @Accessor.Desc("Sets whether or not this anchor should ignore anchoring altogether.")
   public AnchorHolder ignoreAnchor(boolean flag) {
      this.ignore = flag;
      return this;
   }

   @Accessor.ParamNames("bodyPart")
   @Accessor.ParamDescs("The body part")
   @Accessor.Desc("Sets this anchor to the given body part.")
   public AnchorHolder set(String s) {
      this.bodyPart = BodyPart.getOrDefault(s, this.defaultPart);
      return this;
   }

   @Accessor.ParamNames({"bodyPart", "offset"})
   @Accessor.ParamDescs({"The body part", "The cube offset(s) to apply on top of the anchor's body part offset"})
   @Accessor.Desc("Sets this anchor to the given body part, with an additional offset from a cube / cube pair.")
   public AnchorHolder set(String s, CubeOffset obj) {
      this.offset = obj;
      return this.set(s);
   }

   @Override
   public String toString() {
      return String.format("Anchor[%s]", this.bodyPart);
   }
}
