// Port fiel do original 1.7.10 (Fase 6c) - holder de animacao bipede (condicao + dados + BodyAnimation).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

@Accessor("JS Renderer Resources")
public class AnimationHolder extends ResourceHolder<BodyAnimation> {
   Predicate<Entity> predicate;
   BiConsumer<Entity, DataLoader> data;
   int dependants;
   @Accessor.Desc(
      "Controls the order in which this animation plays in relation to others. Lower priority animations are applied first, while higher priorities apply last."
   )
   public float priority;

   public AnimationHolder(String key) {
      super(key);
   }

   @Accessor.ParamType("function(JSEntity): returns Boolean")
   @Accessor.ParamNames("func")
   @Accessor.Desc("Sets a condition which must be fulfilled for this animation to apply.")
   public AnimationHolder setCondition(Predicate<JSEntity> p) {
      this.predicate = t -> p.test(JSEntity.wrap(t));
      return this;
   }

   @Accessor.ParamType("function(JSEntity, DataLoader)")
   @Accessor.ParamNames("func")
   @Accessor.Desc(
      "Sets the data collecting function. To supply this animation with data inputs, invoke load(index, data) on the DataLoader in the provided function."
   )
   public AnimationHolder setData(BiConsumer<JSEntity, DataLoader> func) {
      this.data = (t, u) -> func.accept(JSEntity.wrap(t), u);
      return this;
   }

   float[] getData(Entity entity) {
      if (this.data == null) {
         return new float[0];
      }

      DataLoader loader = new DataLoader();
      this.data.accept(entity, loader);
      return loader.array.array();
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      // NOTA (1.21.1): no port o AnimationType.BIPED le sobre
      // ModelBipedMultiLayer (F6a) e o BodyAnimation (F5b) aplica sobre
      // HumanoidModel — cast unchecked ate o lote hero-render unificar os
      // dois tipos (nenhum chamador real antes do JSHeroRenderer)
      this.value = new BodyAnimation((com.fiskmods.heroes.client.animation.fsk.IAnimation) FskAnimation.read(manager, ResourceLocation.parse(this.key), AnimationType.BIPED));
   }
}
