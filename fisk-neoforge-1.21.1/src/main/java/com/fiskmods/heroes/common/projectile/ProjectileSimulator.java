package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.util.Vectors;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/**
 * Port fiel de ProjectileSimulator (1.7.10): simulador de projéteis server-side — tick/add/execute
 * originais integrais. Dispatch de rede (MessageProjectile Cast/Execute/Discard) na fase 7.
 */
public class ProjectileSimulator {
   private final Map<Short, SimulatedProjectile> projectiles = new HashMap<>();
   private WeakReference<Level> worldObj;
   private short idCounter = -1;
   private final List<Runnable> queue = new ArrayList<>();
   private boolean enqueueProjectiles;

   public ProjectileSimulator() {
   }

   public static ProjectileSimulator get(Level world) {
      ProjectileSimulator simulator = SHMapData.get(world)
         .projectileSimulators
         .computeIfAbsent(world.dimension().hashCode(), k -> new ProjectileSimulator());
      simulator.worldObj = new WeakReference<>(world);
      return simulator;
   }

   public void tick(Level world) {
      long time = world.getGameTime();
      this.enqueueProjectiles = true;
      Collection<SimulatedProjectile> discarded = this.projectiles
         .values()
         .stream()
         .filter(p -> p.simulate(world, time) == Projectile.Result.DISCARD)
         .collect(Collectors.toSet());
      this.enqueueProjectiles = false;

      for (SimulatedProjectile projectile : discarded) {
         this.projectiles.remove(projectile.id);
         // fiel: dispatch MessageProjectile.Discard — fase 7 (rede)
      }

      this.queue.forEach(Runnable::run);
      this.queue.clear();
   }

   public void add(ProjectileRay ray, ProjectileBehavior behavior, ProjectileRenderType renderType, byte[] data) {
      SimulatedProjectile projectile = new SimulatedProjectile(this.nextId(), ray, behavior, renderType);
      projectile.addTrackingPlayers(this.collectTrackingPlayers(ray));
      if (this.enqueueProjectiles) {
         this.queue.add(() -> this.addProjectile(projectile, data));
      } else {
         this.addProjectile(projectile, data);
      }
   }

   private void addProjectile(SimulatedProjectile projectile, byte[] data) {
      this.projectiles.put(projectile.id, projectile);
      // fiel: dispatch MessageProjectile.Cast(id, ray, renderType, data) — fase 7 (rede)
   }

   public void add(ProjectileRay ray, ProjectileBehavior behavior, ProjectileRenderType renderType) {
      this.add(ray, behavior, renderType, new byte[0]);
   }

   public void execute(ProjectileRay ray, ProjectileBehavior behavior) {
      SimulatedProjectile projectile = new SimulatedProjectile((short)-1, ray, behavior, null);
      projectile.execute(this.worldObj.get());

      for (ServerPlayer player : this.collectTrackingPlayers(ray)) {
         // fiel: dispatch MessageProjectile.Execute(shooter, origin, target) — fase 7 (rede)
      }
   }

   // fiel: coleta os jogadores que rastreiam o projétil (alcance original)
   private Collection<ServerPlayer> collectTrackingPlayers(ProjectileRay ray) {
      Collection<ServerPlayer> trackingPlayers = new HashSet<>();
      Vec3 mid = Vectors.multiply(Vectors.add(ray.getOrigin(), ray.getTarget().toVec3()), 0.5);
      double range = ray.getOrigin().distanceTo(ray.getTarget().toVec3()) + 256.0;
      Level world = this.worldObj.get();

      for (ServerPlayer player : world.players().stream().filter(t -> t instanceof ServerPlayer).map(t -> (ServerPlayer)t).toList()) {
         if (player.level().dimension() == world.dimension()) {
            double d4 = mid.x - player.getX();
            double d5 = mid.y - player.getY();
            double d6 = mid.z - player.getZ();
            if (d4 * d4 + d5 * d5 + d6 * d6 < range * range) {
               trackingPlayers.add(player);
            }
         }
      }

      return trackingPlayers;
   }

   private short nextId() {
      return ++this.idCounter;
   }

   public Collection<SimulatedProjectile> getProjectiles() {
      return Collections.unmodifiableCollection(this.projectiles.values());
   }
}
