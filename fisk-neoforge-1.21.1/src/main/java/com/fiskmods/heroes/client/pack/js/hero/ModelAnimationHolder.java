// Port fiel do original 1.7.10 (Fase 6c) - holder de animacao de modelo tbl (dados -> ModelAnimation).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.ModelAnimation;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

@Accessor("JS Renderer Resources")
public class ModelAnimationHolder extends ResourceHolder<ModelAnimation> {
   BiConsumer<Entity, DataLoader> data;

   public ModelAnimationHolder(String key) {
      super(key);
   }

   @Accessor.ParamType("function(JSEntity, DataLoader)")
   @Accessor.ParamNames("func")
   @Accessor.Desc(
      "Sets the data collecting function. To supply this animation with data inputs, invoke load(index, data) on the DataLoader in the provided function."
   )
   public ModelAnimationHolder setData(BiConsumer<JSEntity, DataLoader> func) {
      this.data = (t, u) -> func.accept(JSEntity.wrap(t), u);
      return this;
   }

   void setup(TblModelBase m) {
      this.value.setup(m);
   }

   ModelAnimationHolder prime(Entity entity) {
      DataLoader loader = new DataLoader();
      this.data.accept(entity, loader);
      this.value.prime(entity, loader.array.array());
      return this;
   }

   ModelAnimationHolder apply(TblModelBase m) {
      this.value.apply(m);
      return this;
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      this.value = new ModelAnimation(FskAnimation.read(manager, ResourceLocation.parse(this.key), AnimationType.TBL));
   }
}
