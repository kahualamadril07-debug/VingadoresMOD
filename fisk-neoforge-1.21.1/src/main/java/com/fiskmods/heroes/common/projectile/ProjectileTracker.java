package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.data.world.SHMapData;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;

/** Port fiel de ProjectileTracker (1.7.10): rastreador de projéteis do mundo — mapa por dimensão (SHMapData). */
public class ProjectileTracker {
   private final Map<Short, TrackingProjectile> projectiles = new HashMap<>();
   private final List<ProjectileTrail> trails = new ArrayList<>();

   public ProjectileTracker() {
   }

   public static ProjectileTracker get(Level world) {
      return SHMapData.get(world).getProjectileTrackers().computeIfAbsent(world.dimension().location(), k -> new ProjectileTracker());
   }

   public void tick(Level world) {
      long time = world.getGameTime();
      this.projectiles.values().forEach(t -> t.simulate(world, time));
      this.trails.removeIf(ProjectileTrail::tick);
   }

   public void add(TrackingProjectile projectile) {
      this.projectiles.put(projectile.id, projectile);
      NeoForge.EVENT_BUS.post(new ProjectileStartTrackingEvent(projectile, this));
   }

   public void add(ProjectileTrail trail) {
      this.trails.add(trail);
   }

   public void discard(short id) {
      this.projectiles.remove(id);
   }

   public Collection<TrackingProjectile> getProjectiles() {
      return Collections.unmodifiableCollection(this.projectiles.values());
   }

   public Collection<ProjectileTrail> getTrails() {
      return Collections.unmodifiableCollection(this.trails);
   }
}
