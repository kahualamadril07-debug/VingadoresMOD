package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson;
import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraftforge.event.TickEvent.Phase;
import java.io.IOException;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;

public abstract class AbstractHeroEffectProp<T extends HeroRenderProp> extends HeroEffectJson {
   protected final T prop = this.instantiate();

   public AbstractHeroEffectProp() {
   }

   private T instantiate() {
      HeroRenderProp prop = this.create();
      prop.predicate = this.conditionals::evaluate;
      return (T)prop;
   }

   public abstract HeroRenderProp create();

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return false;
   }

   @Override
   public void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      this.prop.onClientTick(entity, iter, slot, phase);
   }

   @Override
   public void load(JsonHeroRenderer json, IResourceManager manager, TextureManager textureManager) throws IOException {
      this.prop.load(manager);
   }
}
