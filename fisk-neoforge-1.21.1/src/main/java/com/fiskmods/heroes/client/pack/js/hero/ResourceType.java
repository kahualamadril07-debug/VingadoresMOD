// Port fiel do original 1.7.10 (Fase 6c) - tipos de recurso dos renderizadores JS de heroi.
package com.fiskmods.heroes.client.pack.js.hero;

import java.util.function.Function;
import java.util.function.Supplier;

public enum ResourceType {
   ANIMATION(AnimationHolder::new),
   ANIMATION_EVENT(AnimationEventHolder::new),
   MODEL(ModelHolder::new),
   TRAIL(TrailHolder::new),
   PARTICLE_EMITTER(ParticleHolder::new),
   BEAM_RENDERER(BeamRendererHolder::new),
   BEAM_CONSTELLATION(BeamConstlnHolder::new),
   ICON(IconHolder::new),
   PARTICLE_CLOUD(CloudHolder::new),
   SHAPE(ShapeHolder::new),
   MESH(MeshHolder::new),
   CAPE_PHYSICS(CapePhysicsHolder::new);

   public final Function<String, InitializableResource> factory;

   ResourceType(Function<String, InitializableResource> func) {
      this.factory = func;
   }

   ResourceType(Supplier<InitializableResource> func) {
      this(s -> func.get());
   }
}
