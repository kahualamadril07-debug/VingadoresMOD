// Port fiel do original 1.7.10 (Fase 6c) - recurso JS com tick por entidade/slot/fase.
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.common.hero.HeroIteration;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;

public abstract class TickableResource extends InitializableResource {
   public TickableResource() {
   }

   protected abstract void tick(LivingEntity var1, HeroIteration var2, int var3, Phase var4);

   @Override
   protected void load(ResourceManager manager) throws IOException {
   }
}
