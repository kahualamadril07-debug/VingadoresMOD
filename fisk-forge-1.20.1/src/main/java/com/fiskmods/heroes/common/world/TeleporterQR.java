package com.fiskmods.heroes.common.world;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.PortalForcer;
import net.minecraft.server.level.ServerLevel;

public class TeleporterQR extends Teleporter {
   public TeleporterQR(ServerLevel world) {
      super(world);
   }

   public void placeInPortal(Entity entity, double x, double y, double z, float f) {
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
