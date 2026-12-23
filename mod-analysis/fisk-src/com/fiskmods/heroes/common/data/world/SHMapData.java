package com.fiskmods.heroes.common.data.world;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.ProjectileTracker;
import com.fiskmods.heroes.common.world.structure.StructureLocation;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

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

   public static SHMapData get(World world) {
      MapStorage storage = world.field_72988_C;
      SHMapData instance = (SHMapData)storage.func_75742_a(SHMapData.class, "fiskheroes_data");
      if (instance == null) {
         instance = new SHMapData("fiskheroes_data");
         instance.func_76185_a();
         storage.func_75745_a("fiskheroes_data", instance);
      }

      return instance;
   }

   public void onUpdate(World world) {
      if (!this.power.isEmpty()) {
         this.power.entrySet().removeIf(e -> {
            if (e.getKey().dimension == world.field_73011_w.field_76574_g && e.setValue(e.getValue() - 1) <= 0) {
               int x = e.getKey().field_71574_a;
               int y = e.getKey().field_71572_b;
               int z = e.getKey().field_71573_c;
               if (world.func_72863_F().func_73149_a(x >> 4, z >> 4)) {
                  Block block = world.func_147439_a(x, y, z);
                  world.func_147460_e(x, y, z, block);
                  world.markAndNotifyBlock(x, y, z, null, block, block, 3);
                  return true;
               }
            }

            return false;
         });
      }

      if (!this.gravity.isEmpty() && this.gravity.containsKey(world.field_73011_w.field_76574_g)) {
         this.gravity.get(world.field_73011_w.field_76574_g).entrySet().removeIf(e -> --e.getValue().ticks < 0);
      }

      if (world.field_72995_K) {
         this.doClientTick(world);
      } else if (!this.projectileSimulators.isEmpty() && this.projectileSimulators.containsKey(world.field_73011_w.field_76574_g)) {
         this.projectileSimulators.get(world.field_73011_w.field_76574_g).tick(world);
      }
   }

   @SideOnly(Side.CLIENT)
   public void doClientTick(World world) {
      if (!this.getProjectileTrackers().isEmpty() && this.projectileTrackers.containsKey(world.field_73011_w.field_76574_g)) {
         this.projectileTrackers.get(world.field_73011_w.field_76574_g).tick(world);
      }
   }

   @SideOnly(Side.CLIENT)
   public Map<Integer, ProjectileTracker> getProjectileTrackers() {
      if (this.projectileTrackers == null) {
         this.projectileTrackers = new HashMap<>();
      }

      return this.projectileTrackers;
   }

   public void func_76184_a(NBTTagCompound nbt) {
      if (nbt.func_150297_b("Structures", 9)) {
         NBTTagList list = nbt.func_150295_c("Structures", 10);

         for (int i = 0; i < list.func_74745_c(); i++) {
            NBTTagCompound tag = list.func_150305_b(i);
            StructureType type = StructureType.get(tag.func_74779_i("Type"));
            if (type != null) {
               this.putStructureAt(new DimensionalCoords(tag), type);
            }
         }
      }

      if (nbt.func_150297_b("Power", 11)) {
         int[] aint = nbt.func_74759_k("Power");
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

   public void func_76187_b(NBTTagCompound nbt) {
      if (!this.structures.isEmpty()) {
         NBTTagList list = new NBTTagList();

         for (StructureLocation location : this.structures.values()) {
            NBTTagCompound tag = location.coords.writeToNBT();
            tag.func_74778_a("Type", location.type.key);
            list.func_74742_a(tag);
         }

         nbt.func_74782_a("Structures", list);
      }

      if (!this.power.isEmpty()) {
         int[] aint = new int[this.power.size() * 5];
         int i = -1;

         for (Entry<DimensionalCoords, Integer> e : this.power.entrySet()) {
            aint[++i] = e.getKey().field_71574_a;
            aint[++i] = e.getKey().field_71572_b;
            aint[++i] = e.getKey().field_71573_c;
            aint[++i] = e.getKey().dimension;
            aint[++i] = e.getValue();
         }

         nbt.func_74783_a("Power", aint);
      }
   }

   public void power(World world, int x, int y, int z, int direction) {
      this.power.put(new DimensionalCoords(x, y, z, world.field_73011_w.field_76574_g), 10);
   }

   public int getPower(World world, int x, int y, int z) {
      return this.power.isEmpty() ? 0 : (this.power.getOrDefault(new DimensionalCoords(x, y, z, world.field_73011_w.field_76574_g), 0) > 0 ? 15 : 0);
   }

   public void setGravity(Entity entity, float amount) {
      this.gravity.computeIfAbsent(entity.field_71093_bK, k -> new HashMap<>()).put(entity.func_110124_au(), new SHMapData.GravityEntry(amount, 16));
   }

   public float getGravity(Entity entity) {
      SHMapData.GravityEntry g = this.gravity.computeIfAbsent(entity.field_71093_bK, k -> new HashMap<>()).get(entity.func_110124_au());
      return g != null ? g.factor : 1.0F;
   }

   public void putStructureAt(DimensionalCoords coords, StructureType type) {
      StructureLocation location = new StructureLocation(type, coords);
      int minX = coords.field_71574_a - type.structureRadius >> 4;
      int maxX = coords.field_71574_a + type.structureRadius >> 4;
      int minZ = coords.field_71573_c - type.structureRadius >> 4;
      int maxZ = coords.field_71573_c + type.structureRadius >> 4;

      for (int x = minX; x <= maxX; x++) {
         for (int z = minZ; z <= maxZ; z++) {
            this.structures.put((long)(x | z << 32), location);
         }
      }

      this.func_76185_a();
   }

   public void putStructureAt(World world, int x, int y, int z, StructureType type) {
      this.putStructureAt(new DimensionalCoords(x, y, z, world.field_73011_w.field_76574_g), type);
   }

   public StructureType getStructureAtStrictly(World world, int chunkX, int chunkZ) {
      for (StructureLocation location : this.structures.get((long)(chunkX | chunkZ << 32))) {
         if (location.coords.dimension == world.field_73011_w.field_76574_g) {
            return location.type;
         }
      }

      return null;
   }

   public StructureType getStructureAt(World world, int x, int y, int z) {
      for (StructureLocation location : this.structures.get((long)(x >> 4 | z >> 4 << 32))) {
         if (location.isInRangeTo(x, y, z, world.field_73011_w.field_76574_g)) {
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
