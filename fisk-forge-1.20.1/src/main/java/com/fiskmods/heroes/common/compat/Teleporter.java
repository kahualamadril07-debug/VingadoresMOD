package com.fiskmods.heroes.common.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;

/** Classe abstrata fiel de net.minecraft.world.Teleporter (1.7.10) — removida no 1.20.1. */
public abstract class Teleporter {
   protected ServerLevel worldServer;

   public Teleporter(ServerLevel world) {
      this.worldServer = world;
   }

   public void placeInPortal(Entity entity, float rotationYaw) { }
   public boolean placeInExistingPortal(Entity entity, float rotationYaw) { return false; }
   public boolean makePortal(Entity entity) { return false; }
   public void removeStalePortalEntries(long worldTime) { }
}
