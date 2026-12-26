// Port fiel do original 1.7.10 (Fase 6c) - holder de animacao de asas (WingPair).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.WingAnimation;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

@Accessor("JS Renderer Resources")
public class WingAnimationHolder extends ResourceHolder<WingAnimation> {
   BiConsumer<Entity, DataLoader> data;

   public WingAnimationHolder(String key) {
      super(key);
   }

   @Accessor.ParamType("function(JSEntity, DataLoader)")
   @Accessor.ParamNames("func")
   @Accessor.Desc(
      "Sets the data collecting function. To supply this animation with data inputs, invoke load(index, data) on the DataLoader in the provided function."
   )
   public WingAnimationHolder setData(BiConsumer<JSEntity, DataLoader> func) {
      this.data = (t, u) -> func.accept(JSEntity.wrap(t), u);
      return this;
   }

   WingAnimationHolder prime(Entity entity) {
      DataLoader loader = new DataLoader();
      this.data.accept(entity, loader);
      this.value.prime(entity, loader.array.array());
      return this;
   }

   WingAnimationHolder apply(WingPair pair) {
      this.value.apply(pair);
      return this;
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      this.value = new WingAnimation(FskAnimation.read(manager, ResourceLocation.parse(this.key), AnimationType.WING));
   }
}
