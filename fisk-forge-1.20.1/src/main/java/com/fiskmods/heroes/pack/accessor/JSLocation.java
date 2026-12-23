package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.biome.Biome;

@Accessor
public class JSLocation {
   public static final JSLocation NULL = new JSLocation.Null();
   private final Level world;
   private final Biome biome;
   private final int x;
   private final int y;
   private final int z;

   private JSLocation(Level worldObj, Biome biomeGen, int xCoord, int yCoord, int zCoord) {
      this.world = worldObj;
      this.biome = biomeGen;
      this.x = xCoord;
      this.y = yCoord;
      this.z = zCoord;
   }

   public static JSLocation wrap(Level world, int x, int y, int z) {
      Biome biome;
      return world != null && (biome = world.getBiomeGenForCoords(x, z)) != null ? new JSLocation(world, biome, x, y, z) : NULL;
   }

   @Accessor.Desc("Gets the name of the biome in this location.")
   public String biome() {
      return this.biome.biomeName;
   }

   @Accessor.Desc("Checks if it can snow in the biome in this location.")
   public boolean canSnow() {
      return this.biome.getEnableSnow();
   }

   @Accessor.Desc("Checks if it can rain in the biome in this location.")
   public boolean canRain() {
      return this.biome.getEnableSnow() && this.biome.canSpawnLightningBolt();
   }

   @Accessor.Desc("Checks if the rainfall of the biome in this location is extremely high.")
   public boolean isHighHumidity() {
      return this.biome.isHighHumidity();
   }

   @Accessor.Desc(
      "Gets the temperature of the biome in this location, as represented by a (seemingly) arbitrary number. Higher number means higher temperature, but it doesn't correspond to any specific unit of measurement."
   )
   public float getTemperature() {
      return this.biome.getFloatTemperature(this.x, this.y, this.z);
   }

   @Accessor.Desc(
      "Gets the rainfall of the biome in this location, as represented by a (seemingly) arbitrary number. Higher number means higher rainfall, but it doesn't correspond to any specific unit of measurement."
   )
   public float getRainfall() {
      return this.biome.getIntRainfall() / 65536.0F;
   }

   @Accessor.Desc("Gets the id of the structure which exists in this location, if any. If none exists, \"null\" is returned.")
   public String getStructure() {
      StructureType type = SHMapData.get(this.world).getStructureAt(this.world, this.x, this.y, this.z);
      return type != null ? type.key : "null";
   }

   private static class Null extends JSLocation {
      public Null() {
         super(null, null, 0, 0, 0);
      }

      @Override
      public String biome() {
         return "null";
      }

      @Override
      public boolean canSnow() {
         return false;
      }

      @Override
      public boolean canRain() {
         return false;
      }

      @Override
      public boolean isHighHumidity() {
         return false;
      }

      @Override
      public float getTemperature() {
         return 0.0F;
      }

      @Override
      public float getRainfall() {
         return 0.0F;
      }

      @Override
      public String getStructure() {
         return "null";
      }
   }
}
