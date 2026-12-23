package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.network.MessageProjectile;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.IMessage;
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
import net.minecraft.world.level.level.Level;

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
         .computeIfAbsent(world.provider.dimensionId, k -> new ProjectileSimulator());
      simulator.worldObj = new WeakReference<>(world);
      return simulator;
   }

   public void tick(Level world) {
      long time = world.getTotalWorldTime();
      this.enqueueProjectiles = true;
      Collection<SimulatedProjectile> discarded = this.projectiles
         .values()
         .stream()
         .filter(p -> p.simulate(world, time) == Projectile.Result.DISCARD)
         .collect(Collectors.toSet());
      this.enqueueProjectiles = false;

      for (SimulatedProjectile projectile : discarded) {
         this.projectiles.remove(projectile.id);
         this.dispatchTracking(projectile, new MessageProjectile.Discard(projectile.id));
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
      this.dispatchTracking(projectile, new MessageProjectile.Cast(projectile.id, projectile.ray, projectile.renderType, data));
   }

   public void add(ProjectileRay ray, ProjectileBehavior behavior, ProjectileRenderType renderType) {
      this.add(ray, behavior, renderType, new byte[0]);
   }

   public void execute(ProjectileRay ray, ProjectileBehavior behavior) {
      SimulatedProjectile projectile = new SimulatedProjectile((short)-1, ray, behavior, null);
      projectile.execute(this.worldObj.get());

      for (ServerPlayer player : this.collectTrackingPlayers(ray)) {
         SHNetworkManager.wrapper.sendTo(new MessageProjectile.Execute(ray.getShooter(), ray.getOrigin(), ray.getTarget()), player);
      }
   }

   private void dispatchTracking(SimulatedProjectile projectile, IMessage message) {
      for (ServerPlayer player : projectile.getTrackingPlayers()) {
         SHNetworkManager.wrapper.sendTo(message, player);
      }
   }

   private Collection<ServerPlayer> collectTrackingPlayers(ProjectileRay ray) {
      Collection<ServerPlayer> trackingPlayers = new HashSet<>();
      Vec3 mid = Vectors.multiply(Vectors.add(ray.getOrigin(), ray.getTarget()), 0.5);
      double range = ray.getOrigin().distanceTo(ray.getTarget()) + 256.0;
      Level world = this.worldObj.get();

      for (ServerPlayer player : world.playerEntities) {
         if (player.dimension == world.provider.dimensionId) {
            double d4 = mid.xCoord - player.posX;
            double d5 = mid.yCoord - player.posY;
            double d6 = mid.zCoord - player.posZ;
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
