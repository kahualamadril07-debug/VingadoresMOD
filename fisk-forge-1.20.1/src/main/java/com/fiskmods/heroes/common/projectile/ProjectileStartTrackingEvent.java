package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.compat.Event;

public class ProjectileStartTrackingEvent extends Event {
   public final TrackingProjectile projectile;
   public final ProjectileTracker tracker;

   public ProjectileStartTrackingEvent(TrackingProjectile projectile, ProjectileTracker tracker) {
      this.projectile = projectile;
      this.tracker = tracker;
   }
}
