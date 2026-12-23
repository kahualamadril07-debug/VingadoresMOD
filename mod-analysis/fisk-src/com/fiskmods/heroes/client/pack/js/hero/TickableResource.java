package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.common.hero.HeroIteration;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.io.IOException;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.EntityLivingBase;

public abstract class TickableResource extends InitializableResource {
   public TickableResource() {
   }

   protected abstract void tick(EntityLivingBase var1, HeroIteration var2, int var3, Phase var4);

   @Override
   protected void load(IResourceManager manager) throws IOException {
   }
}
