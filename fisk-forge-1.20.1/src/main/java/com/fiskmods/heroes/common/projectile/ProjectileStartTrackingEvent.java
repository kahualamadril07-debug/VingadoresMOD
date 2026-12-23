package com.fiskmods.heroes.common.projectile;

import net.minecraftforge.fml.common.eventhandler.Event;

public class ProjectileStartTrackingEvent extends Event {
   public final TrackingProjectile projectile;
   public final ProjectileTracker tracker;

   public ProjectileStartTrackingEvent(TrackingProjectile projectile, ProjectileTracker tracker) {
      this.projectile = projectile;
      this.tracker = tracker;
   }
}
