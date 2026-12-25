package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.client.SHResourceHandler;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Port fiel de JsonTrailRGB (1.7.10): rastro RGB arco-íris do Velocidade 9 — estrutura fiel (hueShift/inherit);
 * cores animadas (RGBWrapper/Minecraft.getInstance) são de cliente — fase 4.
 */
public class JsonTrailRGB extends JsonTrail {
   public final float hueShift;

   public JsonTrailRGB(ResourceManager manager, int step) throws IOException {
      this.hueShift = step / 360.0F;
      this.parent = "fiskheroes:velocity_nine";
      this.inherit(SHResourceHandler.getV9Trail());
      this.init(manager);
      this.postInit(manager);
   }

   @Override
   public void inherit(JsonTrail parent) throws IOException {
      if (parent != null) {
         if (parent.lightning != null) {
            this.lightning = new ITrailAspect.V9Wrapper<>(new JsonTrailLightning());
         }

         if (parent.flicker != null) {
            this.flicker = new ITrailAspect.V9Wrapper<>(new JsonTrailFlicker());
         }
      }

      super.inherit(parent);
   }
}
