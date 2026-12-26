// Port fiel do original 1.7.10 (Fase 6c) - evento que sorteia animacoes por peso relativo.
// NOTA (1.21.1): o Random vem de entity.level().random (o world.rand do 1.7).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

@Accessor("JS Renderer Resources")
public class AnimationEventHolder extends InitializableResource {
   final Map<AnimationHolder, Float> animations = new HashMap<>();
   @Accessor.Desc(
      "Controls the order in which this animation plays in relation to others. Lower priority animations are applied first, while higher priorities apply last."
   )
   public float priority;

   public AnimationEventHolder() {
   }

   @Accessor.ParamNames({"animation", "weight"})
   @Accessor.ParamDescs({"The animation to bind", "The relative weight with which it will be selected from the pool"})
   @Accessor.Desc(
      "Binds the specified animation to this event with the specified relative weight. When this animation event is executed, one of these animations will be randomly selected to play, based on their relative weights.\n\nCan only be invoked during the init() phase."
   )
   public AnimationHolder bindAnimation(AnimationHolder anim, float weight) {
      this.assertInit("bindAnimation");
      this.animations.put(anim, weight);
      anim.dependants++;
      return anim;
   }

   AnimationHolder getRandom(Entity entity) {
      @SuppressWarnings("unchecked")
      Entry<AnimationHolder, Float>[] set = this.animations.entrySet().stream().filter(t -> HolderAccess.isActive(t.getKey(), entity)).toArray(Entry[]::new);
      RandomSource rand = entity.level().random;
      float totalWeight = 0.0F;

      for (Entry<AnimationHolder, Float> e : set) {
         totalWeight += e.getValue();
      }

      float random = rand.nextFloat() * totalWeight;

      for (Entry<AnimationHolder, Float> e : set) {
         random -= e.getValue();
         if (random <= 0.0F) {
            return e.getKey();
         }
      }

      return null;
   }

   void unbind(Consumer<InitializableResource> unbind) {
      unbind.accept(this);
      this.animations.keySet().forEach(t -> {
         if (--t.dependants <= 0) {
            unbind.accept(t);
         }
      });
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      this.animations.keySet().forEach(t -> t.priority = this.priority);
   }
}
