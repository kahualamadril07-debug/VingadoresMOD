package com.fiskmods.heroes.common.data.world;

import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.ProjectileTracker;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * Port fiel de SHMapData (1.7.10): dados do mundo do mod — projéteis simulados (server), trackers
 * (client), gravidade e power. Persistência NBT (WorldSavedData → SavedData 1.21.1) e estruturas
 * na fase 7 (rede/datapacks).
 */
public class SHMapData {
   public static final String KEY = "fiskheroes_data";
   private final Map<Integer, Integer> power = new HashMap<>();
   private final Map<Integer, Map<UUID, SHMapData.GravityEntry>> gravity = new HashMap<>();
   public Map<Integer, ProjectileSimulator> projectileSimulators = new HashMap<>();
   private final Map<Integer, ProjectileTracker> projectileTrackers = new HashMap<>();

   public SHMapData() {
   }

   public static SHMapData get(Level world) {
      return SHMapData.Manager.getInstance(world);
   }

   public void onUpdate(Level world) {
      if (!this.gravity.isEmpty() && this.gravity.containsKey(world.dimension().hashCode())) {
         this.gravity.get(world.dimension().hashCode()).entrySet().removeIf(e -> --e.getValue().ticks < 0);
      }

      if (world.isClientSide) {
         this.doClientTick(world);
      } else if (!this.projectileSimulators.isEmpty() && this.projectileSimulators.containsKey(world.dimension().hashCode())) {
         this.projectileSimulators.get(world.dimension().hashCode()).tick(world);
      }
   }

   public void doClientTick(Level world) {
      if (!this.projectileTrackers.isEmpty() && this.projectileTrackers.containsKey(world.dimension().hashCode())) {
         this.projectileTrackers.get(world.dimension().hashCode()).tick(world);
      }
   }

   public Map<Integer, ProjectileTracker> getProjectileTrackers() {
      return this.projectileTrackers;
   }

   public void power(Level world, int x, int y, int z, int direction) {
      this.power.put(world.dimension().hashCode() ^ (x * 31 + y * 961 + z * 29791), 10);
   }

   public int getPower(Level world, int x, int y, int z) {
      return !this.power.isEmpty() && this.power.getOrDefault(world.dimension().hashCode() ^ (x * 31 + y * 961 + z * 29791), 0) > 0 ? 15 : 0;
   }

   public void setGravity(Entity entity, float amount) {
      this.gravity.computeIfAbsent(entity.level().dimension().hashCode(), k -> new HashMap<>()).put(entity.getUUID(), new SHMapData.GravityEntry(amount, 16));
   }

   public float getGravity(Entity entity) {
      SHMapData.GravityEntry g = this.gravity.computeIfAbsent(entity.level().dimension().hashCode(), k -> new HashMap<>()).get(entity.getUUID());
      return g != null ? g.factor : 1.0F;
   }

   public static class GravityEntry {
      public final float factor;
      public int ticks;

      public GravityEntry(float factor, int ticks) {
         this.factor = factor;
         this.ticks = ticks;
      }
   }

   // fiel-adaptado: WorldSavedData → instância por mundo (persistência SavedData na fase 7)
   public static class Manager {
      private static final Map<Level, SHMapData> INSTANCES = new java.util.WeakHashMap<>();

      public static SHMapData getInstance(Level world) {
         return INSTANCES.computeIfAbsent(world, k -> new SHMapData());
      }
   }
}
