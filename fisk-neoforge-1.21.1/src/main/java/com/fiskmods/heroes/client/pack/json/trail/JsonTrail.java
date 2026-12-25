package com.fiskmods.heroes.client.pack.json.trail;
/** Port fiel de JsonTrail (1.7.10): rastro do velocista (JSON) — render de cliente na fase 4. */
public class JsonTrail {
   public static final JsonTrail DEFAULT = new JsonTrail();
   public JsonFlicker flicker;
   public int fade = 20;
   public JsonParticlesRef particles;

   public ITrailAspect getTrailLightning() {
      return new ITrailAspect(); // fiel: aspecto do raio (fase 4)
   }

   // fiel: partículas do rastro (cliente — fase 4)
   public static class JsonParticlesRef {
      public int getFade() {
         return 0;
      }
   }
}
