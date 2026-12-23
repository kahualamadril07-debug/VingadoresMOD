package com.fiskmods.heroes.common.world.structure;

import java.util.function.Function;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.config.Configuration;

public enum StructureType {
   NEXUS("eternity_nexus", StructureNexus::new, 48, 64, 8);

   public static final String[] NAMES = new String[values().length];
   public final String key;
   private final Function<Level, Structure> constructor;
   public final int defMinDistance;
   public final int defMaxDistance;
   public final int structureRadius;
   private int minDistance;
   private int maxDistance;

   StructureType(String s, Function<Level, Structure> func, int min, int max, int radius) {
      this.key = s;
      this.constructor = func;
      this.defMinDistance = min;
      this.defMaxDistance = max;
      this.structureRadius = radius;
   }

   public void init(Configuration config) {
      this.minDistance = config.getInt("Structure Min Distance - " + this.key, "World", this.defMinDistance, 0, 10000, "");
      this.maxDistance = config.getInt("Structure Max Distance - " + this.key, "World", this.defMaxDistance, 0, 10000, "");
   }

   public int getMinDistance() {
      return this.minDistance;
   }

   public int getMaxDistance() {
      return this.maxDistance;
   }

   public Structure construct(Level world) {
      return this.constructor.apply(world);
   }

   public static StructureType get(String key) {
      for (StructureType type : values()) {
         if (key.equals(type.key)) {
            return type;
         }
      }

      return null;
   }

   static {
      for (int i = 0; i < NAMES.length; i++) {
         NAMES[i] = values()[i].key;
      }
   }
}
