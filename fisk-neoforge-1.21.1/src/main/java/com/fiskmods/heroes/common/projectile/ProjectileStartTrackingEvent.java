package com.fiskmods.heroes.common.projectile;

import net.neoforged.bus.api.Event;

/** Port fiel de ProjectileStartTrackingEvent (1.7.10): evento de início de rastreio — NeoForge bus. */
public class ProjectileStartTrackingEvent extends Event {
   public final TrackingProjectile projectile;
   public final ProjectileTracker tracker;

   public ProjectileStartTrackingEvent(TrackingProjectile projectile, ProjectileTracker tracker) {
      this.projectile = projectile;
      this.tracker = tracker;
   }
}
