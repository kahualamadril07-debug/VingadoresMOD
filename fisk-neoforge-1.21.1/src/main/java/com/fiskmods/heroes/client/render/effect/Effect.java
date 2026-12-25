package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de Effect (1.7.10): efeito visual temporário ancorado numa entidade. */
public interface Effect {
   Minecraft MC = Minecraft.getInstance();

   // NOTA (1.21.1): o PoseStack explícito substitui o modelview global do GL imediato
   void doRender(Effect.Entry e, LivingEntity anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks, com.mojang.blaze3d.vertex.PoseStack poseStack);

   default void onUpdate(Effect.Entry e, LivingEntity anchor) {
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

      boolean tick(LivingEntity anchor) {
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
