package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/** Port fiel de JSLocation (1.7.10): accessor JS de dados de uma posicao (bioma/estrutura).
 *  NOTA (1.21.1): biome() retorna o nome do registro (1.7: biomeName de exibicao); temperatura
 *  base sem ajuste de altura (1.7 usava a temperatura modulada por altura); rainfall = downfall
 *  moderno (1.7: rainfall/65536). */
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
      return world != null ? new JSLocation(world, world.getBiome(new BlockPos(x, y, z)).value(), x, y, z) : NULL;
   }

   @Accessor.Desc("Gets the name of the biome in this location.")
   public String biome() {
      return BuiltInRegistries.BIOME.getKey(this.biome).toString();
   }

   @Accessor.Desc("Checks if it can snow in the biome in this location.")
   public boolean canSnow() {
      return this.biome.getPrecipitation() == Biome.Precipitation.SNOW;
   }

   @Accessor.Desc("Checks if it can rain in the biome in this location.")
   public boolean canRain() {
      // fiel: original = getEnableSnow() && canRain() (composicao herdada, comportamento preservado)
      return this.biome.getPrecipitation() == Biome.Precipitation.SNOW && this.biome.getDownfall() > 0.0F;
   }

   @Accessor.Desc("Checks if the rainfall of the biome in this location is extremely high.")
   public boolean isHighHumidity() {
      return this.biome.getDownfall() > 0.85F;
   }

   @Accessor.Desc(
      "Gets the temperature of the biome in this location, as represented by a (seemingly) arbitrary number. Higher number means higher temperature, but it doesn't correspond to any specific unit of measurement."
   )
   public float getTemperature() {
      return (float) this.biome.getBaseTemperature();
   }

   @Accessor.Desc(
      "Gets the rainfall of the biome in this location, as represented by a (seemingly) arbitrary number. Higher number means higher rainfall, but it doesn't correspond to any specific unit of measurement."
   )
   public float getRainfall() {
      return this.biome.getDownfall();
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
