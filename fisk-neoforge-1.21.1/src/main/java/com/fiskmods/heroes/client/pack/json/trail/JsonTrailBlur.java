package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.phys.Vec3;

/** Port fiel de JsonTrailBlur (1.7.10): desfoque do rastro — constantes originais. */
public class JsonTrailBlur extends JsonConstantContainer {
   private final JsonConstant<Integer> color = this.init("color", Integer.class, -1);
   private final JsonConstant<Float> opacity = this.init("opacity", Float.class, 0.5F);
   private Vec3 vecColor;

   public JsonTrailBlur() {
   }

   public Integer getColor() {
      return this.color.get();
   }

   public Vec3 getVecColor() {
      if (this.vecColor == null) {
         this.vecColor = SHRenderHelper.getColorFromHex(this.getColor());
      }

      return this.vecColor;
   }

   public Float getOpacity() {
      return this.opacity.get();
   }
}
