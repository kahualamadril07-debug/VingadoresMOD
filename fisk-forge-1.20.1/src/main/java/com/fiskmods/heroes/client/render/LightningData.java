package com.fiskmods.heroes.client.render;

import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class LightningData {
   public final Lightning lightning;
   public final Vec3 pos;
   public int progress;

   public LightningData(Lightning lightning, double x, double y, double z) {
      this.lightning = lightning;
      this.pos = Vec3.createVectorHelper(x, y, z);
   }

   public boolean tick(LivingEntity entity) {
      this.lightning.onUpdate(entity.worldObj);
      return ++this.progress > 4;
   }
}
