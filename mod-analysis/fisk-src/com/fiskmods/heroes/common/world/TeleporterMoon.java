package com.fiskmods.heroes.common.world;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class TeleporterMoon extends Teleporter {
   private final WorldServer worldServer;

   public TeleporterMoon(WorldServer world) {
      super(world);
      this.worldServer = world;
   }

   public void func_77185_a(Entity entity, double x, double y, double z, float f) {
      if (this.worldServer.field_73011_w.field_76574_g != 0) {
         Random rand = new Random();
         int x1 = MathHelper.func_76136_a(rand, -1000, 1000);
         int z1 = MathHelper.func_76136_a(rand, -1000, 1000);
         int y1 = 256;

         while (y1 > 0) {
            if (!this.worldServer.func_147437_c(x1, --y1, z1)) {
               break;
            }
         }

         entity.func_70012_b(x1 + 0.5, y1 + 1, z1 + 0.5, entity.field_70177_z, 0.0F);
         entity.field_70159_w = entity.field_70181_x = entity.field_70179_y = 0.0;
      }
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
