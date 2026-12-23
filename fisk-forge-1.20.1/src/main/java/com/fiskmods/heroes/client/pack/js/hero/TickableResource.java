package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraftforge.event.TickEvent.Phase;
import java.io.IOException;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.world.level.entity.LivingEntity;

public abstract class TickableResource extends InitializableResource {
   public TickableResource() {
   }

   protected abstract void tick(LivingEntity var1, HeroIteration var2, int var3, Phase var4);

   @Override
   protected void load(IResourceManager manager) throws IOException {
   }
}
