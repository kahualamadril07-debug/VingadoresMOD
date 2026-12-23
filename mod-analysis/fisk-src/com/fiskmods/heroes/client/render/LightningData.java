package com.fiskmods.heroes.client.render;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

public class LightningData {
   public final Lightning lightning;
   public final Vec3 pos;
   public int progress;

   public LightningData(Lightning lightning, double x, double y, double z) {
      this.lightning = lightning;
      this.pos = Vec3.func_72443_a(x, y, z);
   }

   public boolean tick(EntityLivingBase entity) {
      this.lightning.onUpdate(entity.field_70170_p);
      return ++this.progress > 4;
   }
}
