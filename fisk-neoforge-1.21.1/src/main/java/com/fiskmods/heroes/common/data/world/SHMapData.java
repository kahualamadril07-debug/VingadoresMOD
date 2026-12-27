package com.fiskmods.heroes.common.data.world;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.ProjectileTracker;
import com.fiskmods.heroes.common.world.structure.StructureLocation;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// fiel: SHMapData original (1.7.10) integral — dados do mundo: estruturas registradas por chunk, energia (power) com contagem regressiva que notifica o bloco ao zerar, gravidade temporaria por entidade, simuladores de projetil (server) e trackers (client)
// NOTA (1.21.1): WorldSavedData/MapStorage substituidos pelo Manager por Level (WeakHashMap, ambos os lados) como no stub anterior — o hook de disco SavedData entra na F7 com a rede; readFromNBT/writeToNBT fiéis já implementados aqui. O dimensionId inteiro da 1.7 (field_76574_g) vira o hashCode do ResourceKey da dimensão (separador funcional equivalente). func_76185_a (markDirty) sem equivalente sem SavedData.
public class SHMapData {
   public static final String KEY = "fiskheroes_data";
   private final Multimap<Long, StructureLocation> structures = HashMultimap.create();
   private final Map<DimensionalCoords, Integer> power = new HashMap<>();
   private final Map<Integer, Map<UUID, SHMapData.GravityEntry>> gravity = new HashMap<>();
   public Map<Integer, ProjectileSimulator> projectileSimulators = new HashMap<>();
   private Map<Integer, ProjectileTracker> projectileTrackers;

   public SHMapData() {
   }

   public static SHMapData get(Level world) {
      return SHMapData.Manager.getInstance(world);
   }

   // fiel: dimensionId inteiro (1.7) — no 1.21.1 as dimensoes sao ResourceKeys; o hashCode separa por dimensao
   private static int dimId(Level world) {
      return world.dimension().identifier().hashCode();
   }

   public void onUpdate(Level world) {
      if (!this.power.isEmpty()) {
         this.power.entrySet().removeIf(e -> {
            if (e.getKey().dimension == dimId(world) && e.setValue(e.getValue() - 1) <= 0) {
               BlockPos pos = new BlockPos(e.getKey().x, e.getKey().y, e.getKey().z);
               if (world.hasChunkAt(pos)) {
                  BlockState state = world.getBlockState(pos);
                  world.updateNeighborsAt(pos, state.getBlock());
                  world.sendBlockUpdated(pos, state, state, 3);
                  return true;
               }
            }

            return false;
         });
      }

      if (!this.gravity.isEmpty() && this.gravity.containsKey(dimId(world))) {
         this.gravity.get(dimId(world)).entrySet().removeIf(e -> --e.getValue().ticks < 0);
      }

      if (world.isClientSide()) {
         this.doClientTick(world);
      } else if (!this.projectileSimulators.isEmpty() && this.projectileSimulators.containsKey(dimId(world))) {
         this.projectileSimulators.get(dimId(world)).tick(world);
      }
   }

   public void doClientTick(Level world) {
      if (!this.getProjectileTrackers().isEmpty() && this.projectileTrackers.containsKey(dimId(world))) {
         this.projectileTrackers.get(dimId(world)).tick(world);
      }
   }

   public Map<Integer, ProjectileTracker> getProjectileTrackers() {
      if (this.projectileTrackers == null) {
         this.projectileTrackers = new HashMap<>();
      }

      return this.projectileTrackers;
   }

   // fiel: func_76184_a (readFromNBT) original — estruturas + power (int[] em quintuplos x,y,z,dim,tempo)
   public void readFromNBT(CompoundTag nbt) {
      if (nbt.contains("Structures", 9)) {
         ListTag list = nbt.getList("Structures", 10);

         for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            StructureType type = StructureType.get(tag.getString("Type"));
            if (type != null) {
               this.putStructureAt(new DimensionalCoords(tag), type);
            }
         }
      }

      if (nbt.contains("Power", 11)) {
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

   // fiel: func_76187_b (writeToNBT) original
   public void writeToNBT(CompoundTag nbt) {
      if (!this.structures.isEmpty()) {
         ListTag list = new ListTag();

         for (StructureLocation location : this.structures.values()) {
            CompoundTag tag = location.coords.writeToNBT();
            tag.putString("Type", location.type.key);
            list.add(tag);
         }

         nbt.put("Structures", list);
      }

      if (!this.power.isEmpty()) {
         int[] aint = new int[this.power.size() * 5];
         int i = -1;

         for (Entry<DimensionalCoords, Integer> e : this.power.entrySet()) {
            aint[++i] = e.getKey().x;
            aint[++i] = e.getKey().y;
            aint[++i] = e.getKey().z;
            aint[++i] = e.getKey().dimension;
            aint[++i] = e.getValue();
         }

         nbt.putIntArray("Power", aint);
      }
   }

   // fiel: power() original (direcao ignorada, como no original)
   public void power(Level world, int x, int y, int z, int direction) {
      this.power.put(new DimensionalCoords(x, y, z, dimId(world)), 10);
   }

   public int getPower(Level world, int x, int y, int z) {
      return this.power.isEmpty() ? 0 : (this.power.getOrDefault(new DimensionalCoords(x, y, z, dimId(world)), 0) > 0 ? 15 : 0);
   }

   public void setGravity(Entity entity, float amount) {
      this.gravity.computeIfAbsent(dimId(entity.level()), k -> new HashMap<>()).put(entity.getUUID(), new SHMapData.GravityEntry(amount, 16));
   }

   public float getGravity(Entity entity) {
      SHMapData.GravityEntry g = this.gravity.computeIfAbsent(dimId(entity.level()), k -> new HashMap<>()).get(entity.getUUID());
      return g != null ? g.factor : 1.0F;
   }

   // fiel: putStructureAt original — registra a estrutura em todos os chunks do raio
   public void putStructureAt(DimensionalCoords coords, StructureType type) {
      StructureLocation location = new StructureLocation(type, coords);
      int minX = coords.x - type.structureRadius >> 4;
      int maxX = coords.x + type.structureRadius >> 4;
      int minZ = coords.z - type.structureRadius >> 4;
      int maxZ = coords.z + type.structureRadius >> 4;

      for (int x = minX; x <= maxX; x++) {
         for (int z = minZ; z <= maxZ; z++) {
            this.structures.put((long)(x | z << 32), location);
         }
      }
   }

   public void putStructureAt(Level world, int x, int y, int z, StructureType type) {
      this.putStructureAt(new DimensionalCoords(x, y, z, dimId(world)), type);
   }

   public StructureType getStructureAtStrictly(Level world, int chunkX, int chunkZ) {
      for (StructureLocation location : this.structures.get((long)(chunkX | chunkZ << 32))) {
         if (location.coords.dimension == dimId(world)) {
            return location.type;
         }
      }

      return null;
   }

   public StructureType getStructureAt(Level world, int x, int y, int z) {
      for (StructureLocation location : this.structures.get((long)(x >> 4 | z >> 4 << 32))) {
         if (location.isInRangeTo(x, y, z, dimId(world))) {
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

   // fiel-adaptado: WorldSavedData → instância por mundo (persistência SavedData na fase 7)
   public static class Manager {
      private static final Map<Level, SHMapData> INSTANCES = new java.util.WeakHashMap<>();

      public static SHMapData getInstance(Level world) {
         return INSTANCES.computeIfAbsent(world, k -> new SHMapData());
      }
   }
}
