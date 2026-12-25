package com.fiskmods.heroes.client.render;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de LightningData (1.7.10): um raio da aura com posição e progresso. */
public class LightningData {
   public final Lightning lightning;
   public final Vec3 pos;
   public int progress;

   public LightningData(Lightning lightning, double x, double y, double z) {
      this.lightning = lightning;
      this.pos = new Vec3(x, y, z);
   }

   public boolean tick(LivingEntity entity) {
      this.lightning.onUpdate(entity.level());
      return ++this.progress > 4;
   }
}
