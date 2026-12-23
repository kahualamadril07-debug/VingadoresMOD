package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;

public interface Effect {
   Minecraft MC = Minecraft.func_71410_x();

   void doRender(Effect.Entry var1, EntityLivingBase var2, boolean var3, boolean var4, float var5);

   default void onUpdate(Effect.Entry e, EntityLivingBase anchor) {
   }

   class Entry {
      public final Effect effect;
      public final int maxTime;
      public int time;
      private boolean delete;

      public Entry(int ticks, Effect e) {
         this.maxTime = ticks;
         this.effect = e;
      }

      boolean tick(EntityLivingBase anchor) {
         this.effect.onUpdate(this, anchor);
         return this.delete || ++this.time > this.maxTime && !this.isIndefinite();
      }

      public void markForDeletion() {
         this.delete = true;
      }

      public float progress() {
         return this.isIndefinite() ? 1.0F : (this.time + FiskHeroes.proxy.getRenderTick()) / this.maxTime;
      }

      public boolean isIndefinite() {
         return this.maxTime < 0;
      }
   }
}
