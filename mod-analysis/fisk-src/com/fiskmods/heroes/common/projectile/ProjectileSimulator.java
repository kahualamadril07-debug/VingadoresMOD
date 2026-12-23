package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.network.MessageProjectile;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ProjectileSimulator {
   private final Map<Short, SimulatedProjectile> projectiles = new HashMap<>();
   private WeakReference<World> worldObj;
   private short idCounter = -1;
   private final List<Runnable> queue = new ArrayList<>();
   private boolean enqueueProjectiles;

   public ProjectileSimulator() {
   }

   public static ProjectileSimulator get(World world) {
      ProjectileSimulator simulator = SHMapData.get(world)
         .projectileSimulators
         .computeIfAbsent(world.field_73011_w.field_76574_g, k -> new ProjectileSimulator());
      simulator.worldObj = new WeakReference<>(world);
      return simulator;
   }

   public void tick(World world) {
      long time = world.func_82737_E();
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

      for (EntityPlayerMP player : this.collectTrackingPlayers(ray)) {
         SHNetworkManager.wrapper.sendTo(new MessageProjectile.Execute(ray.getShooter(), ray.getOrigin(), ray.getTarget()), player);
      }
   }

   private void dispatchTracking(SimulatedProjectile projectile, IMessage message) {
      for (EntityPlayerMP player : projectile.getTrackingPlayers()) {
         SHNetworkManager.wrapper.sendTo(message, player);
      }
   }

   private Collection<EntityPlayerMP> collectTrackingPlayers(ProjectileRay ray) {
      Collection<EntityPlayerMP> trackingPlayers = new HashSet<>();
      Vec3 mid = Vectors.multiply(Vectors.add(ray.getOrigin(), ray.getTarget()), 0.5);
      double range = ray.getOrigin().func_72438_d(ray.getTarget()) + 256.0;
      World world = this.worldObj.get();

      for (EntityPlayerMP player : world.field_73010_i) {
         if (player.field_71093_bK == world.field_73011_w.field_76574_g) {
            double d4 = mid.field_72450_a - player.field_70165_t;
            double d5 = mid.field_72448_b - player.field_70163_u;
            double d6 = mid.field_72449_c - player.field_70161_v;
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
