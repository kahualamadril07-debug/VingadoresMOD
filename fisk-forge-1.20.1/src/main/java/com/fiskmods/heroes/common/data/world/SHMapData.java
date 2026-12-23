package com.fiskmods.heroes.common.data.world;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.ProjectileTracker;
import com.fiskmods.heroes.common.world.structure.StructureLocation;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.WorldSavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class SHMapData extends WorldSavedData {
   public static final String KEY = "fiskheroes_data";
   private Multimap<Long, StructureLocation> structures = HashMultimap.create();
   private Map<DimensionalCoords, Integer> power = new HashMap<>();
   private Map<Integer, Map<UUID, SHMapData.GravityEntry>> gravity = new HashMap<>();
   public Map<Integer, ProjectileSimulator> projectileSimulators = new HashMap<>();
   @SideOnly(Side.CLIENT)
   private Map<Integer, ProjectileTracker> projectileTrackers;

   public SHMapData(String s) {
      super(s);
   }

   public static SHMapData get(Level world) {
      MapStorage storage = world.mapStorage;
      SHMapData instance = (SHMapData)storage.loadData(SHMapData.class, "fiskheroes_data");
      if (instance == null) {
         instance = new SHMapData("fiskheroes_data");
         instance.markDirty();
         storage.setData("fiskheroes_data", instance);
      }

      return instance;
   }

   public void onUpdate(Level world) {
      if (!this.power.isEmpty()) {
         this.power.entrySet().removeIf(e -> {
            if (e.getKey().dimension == world.provider.dimensionId && e.setValue(e.getValue() - 1) <= 0) {
               int x = e.getKey().posX;
               int y = e.getKey().posY;
               int z = e.getKey().posZ;
               if (world.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
                  Block block = world.getBlock(x, y, z);
                  world.notifyBlockOfNeighborChange(x, y, z, block);
                  world.markAndNotifyBlock(x, y, z, null, block, block, 3);
                  return true;
               }
            }

            return false;
         });
      }

      if (!this.gravity.isEmpty() && this.gravity.containsKey(world.provider.dimensionId)) {
         this.gravity.get(world.provider.dimensionId).entrySet().removeIf(e -> --e.getValue().ticks < 0);
      }

      if (world.isRemote) {
         this.doClientTick(world);
      } else if (!this.projectileSimulators.isEmpty() && this.projectileSimulators.containsKey(world.provider.dimensionId)) {
         this.projectileSimulators.get(world.provider.dimensionId).tick(world);
      }
   }

   @SideOnly(Side.CLIENT)
   public void doClientTick(Level world) {
      if (!this.getProjectileTrackers().isEmpty() && this.projectileTrackers.containsKey(world.provider.dimensionId)) {
         this.projectileTrackers.get(world.provider.dimensionId).tick(world);
      }
   }

   @SideOnly(Side.CLIENT)
   public Map<Integer, ProjectileTracker> getProjectileTrackers() {
      if (this.projectileTrackers == null) {
         this.projectileTrackers = new HashMap<>();
      }

      return this.projectileTrackers;
   }

   public void readFromNBT(CompoundTag nbt) {
      if (nbt.hasKey("Structures", 9)) {
         ListTag list = nbt.getTagList("Structures", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            CompoundTag tag = list.getCompoundTagAt(i);
            StructureType type = StructureType.get(tag.getString("Type"));
            if (type != null) {
               this.putStructureAt(new DimensionalCoords(tag), type);
            }
         }
      }

      if (nbt.hasKey("Power", 11)) {
         int[] aint = nbt.getIntArray("Power");
         if (aint.length > 0) {
            int i = 0;

            for (int j = 0; j < aint.length; j++) {
               if (++i > 5) {
                  this.power.put(new DimensionalCoords(aint[j - 4], aint[j - 3], aint[j - 2], aint[j - 1]), aint[j]);
                  i = 0;
               }
            }
         }
      }
   }

   public void writeToNBT(CompoundTag nbt) {
      if (!this.structures.isEmpty()) {
         ListTag list = new ListTag();

         for (StructureLocation location : this.structures.values()) {
            CompoundTag tag = location.coords.writeToNBT();
            tag.setString("Type", location.type.key);
            list.appendTag(tag);
         }

         nbt.setTag("Structures", list);
      }

      if (!this.power.isEmpty()) {
         int[] aint = new int[this.power.size() * 5];
         int i = -1;

         for (Entry<DimensionalCoords, Integer> e : this.power.entrySet()) {
            aint[++i] = e.getKey().posX;
            aint[++i] = e.getKey().posY;
            aint[++i] = e.getKey().posZ;
            aint[++i] = e.getKey().dimension;
            aint[++i] = e.getValue();
         }

         nbt.setIntArray("Power", aint);
      }
   }

   public void power(Level world, int x, int y, int z, int direction) {
      this.power.put(new DimensionalCoords(x, y, z, world.provider.dimensionId), 10);
   }

   public int getPower(Level world, int x, int y, int z) {
      return this.power.isEmpty() ? 0 : (this.power.getOrDefault(new DimensionalCoords(x, y, z, world.provider.dimensionId), 0) > 0 ? 15 : 0);
   }

   public void setGravity(Entity entity, float amount) {
      this.gravity.computeIfAbsent(entity.dimension, k -> new HashMap<>()).put(entity.getUniqueID(), new SHMapData.GravityEntry(amount, 16));
   }

   public float getGravity(Entity entity) {
      SHMapData.GravityEntry g = this.gravity.computeIfAbsent(entity.dimension, k -> new HashMap<>()).get(entity.getUniqueID());
      return g != null ? g.factor : 1.0F;
   }

   public void putStructureAt(DimensionalCoords coords, StructureType type) {
      StructureLocation location = new StructureLocation(type, coords);
      int minX = coords.posX - type.structureRadius >> 4;
      int maxX = coords.posX + type.structureRadius >> 4;
      int minZ = coords.posZ - type.structureRadius >> 4;
      int maxZ = coords.posZ + type.structureRadius >> 4;

      for (int x = minX; x <= maxX; x++) {
         for (int z = minZ; z <= maxZ; z++) {
            this.structures.put((long)(x | z << 32), location);
         }
      }

      this.markDirty();
   }

   public void putStructureAt(Level world, int x, int y, int z, StructureType type) {
      this.putStructureAt(new DimensionalCoords(x, y, z, world.provider.dimensionId), type);
   }

   public StructureType getStructureAtStrictly(Level world, int chunkX, int chunkZ) {
      for (StructureLocation location : this.structures.get((long)(chunkX | chunkZ << 32))) {
         if (location.coords.dimension == world.provider.dimensionId) {
            return location.type;
         }
      }

      return null;
   }

   public StructureType getStructureAt(Level world, int x, int y, int z) {
      for (StructureLocation location : this.structures.get((long)(x >> 4 | z >> 4 << 32))) {
         if (location.isInRangeTo(x, y, z, world.provider.dimensionId)) {
            return location.type;
         }
      }

      return null;
   }

   public static class GravityEntry {
      public final float factor;
      public int ticks;

      public GravityEntry(float factor, int ticks) {
         this.factor = factor;
         this.ticks = ticks;
      }
   }
}
