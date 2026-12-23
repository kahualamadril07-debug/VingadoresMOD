package com.fiskmods.heroes.common.world;

import net.minecraft.entity.Entity;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class TeleporterQR extends Teleporter {
   public TeleporterQR(WorldServer world) {
      super(world);
   }

   public void func_77185_a(Entity entity, double x, double y, double z, float f) {
   }

   public boolean func_77184_b(Entity entity, double x, double y, double z, float f) {
      return false;
   }

   public boolean func_85188_a(Entity entity) {
      return false;
   }

   public void func_85189_a(long l) {
   }
}
