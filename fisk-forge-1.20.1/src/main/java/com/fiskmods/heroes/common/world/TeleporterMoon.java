package com.fiskmods.heroes.common.world;

import java.util.Random;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.level.portal.PortalForcer;
import net.minecraft.server.level.ServerLevel;

public class TeleporterMoon extends Teleporter {
   private final ServerLevel worldServer;

   public TeleporterMoon(ServerLevel world) {
      super(world);
      this.worldServer = world;
   }

   public void placeInPortal(Entity entity, double x, double y, double z, float f) {
      if (this.worldServer.provider.dimensionId != 0) {
         Random rand = new Random();
         int x1 = Mth.getRandomIntegerInRange(rand, -1000, 1000);
         int z1 = Mth.getRandomIntegerInRange(rand, -1000, 1000);
         int y1 = 256;

         while (y1 > 0) {
            if (!this.worldServer.isAirBlock(x1, --y1, z1)) {
               break;
            }
         }

         entity.setLocationAndAngles(x1 + 0.5, y1 + 1, z1 + 0.5, entity.rotationYaw, 0.0F);
         entity.motionX = entity.motionY = entity.motionZ = 0.0;
      }
   }

   public boolean placeInExistingPortal(Entity entity, double x, double y, double z, float f) {
      return false;
   }

   public boolean makePortal(Entity entity) {
      return false;
   }

   public void removeStalePortalLocations(long l) {
   }
}
