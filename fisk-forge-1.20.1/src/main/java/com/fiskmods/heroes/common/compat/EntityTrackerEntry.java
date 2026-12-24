package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.entity.EntityTrackerEntry (1.7.10). */
import net.minecraft.server.level.ServerEntity;

public class EntityTrackerEntry {
   public final ServerEntity serverEntity;
   public int updateCounter;
   public int ticksSinceLastForcedTeleport;

   public EntityTrackerEntry(ServerEntity serverEntity) {
      this.serverEntity = serverEntity;
   }

   public void updatePlayerEntities(java.util.List<?> players) { }
   public void removeFromTrackedPlayers(java.util.List<?> players) { }
}
