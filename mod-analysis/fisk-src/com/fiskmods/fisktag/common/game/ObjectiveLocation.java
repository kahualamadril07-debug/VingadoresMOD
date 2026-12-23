package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.schematic.Schematic;
import com.fiskmods.heroes.util.FiskServerUtils;
import java.util.Locale;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.StatCollector;

public class ObjectiveLocation {
   public final FTMap map;
   public final ObjectiveLocation.ObjectiveType type;
   public final int x;
   public final int y;
   public final int z;

   public ObjectiveLocation(FTMap map, ObjectiveLocation.ObjectiveType type, int x, int y, int z) {
      this.map = map;
      this.type = type;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public ObjectiveLocation(FTMap map, NBTTagCompound nbt) {
      this.type = ObjectiveLocation.ObjectiveType.fromOrdinal(nbt.func_74771_c("Type"));
      this.x = nbt.func_74762_e("x");
      this.y = nbt.func_74762_e("y");
      this.z = nbt.func_74762_e("z");
      this.map = map;
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74774_a("Type", (byte)this.type.ordinal());
      nbt.func_74768_a("x", this.x);
      nbt.func_74768_a("y", this.y);
      nbt.func_74768_a("z", this.z);
      return nbt;
   }

   public ControlPoint makeControlPoint(ChunkCoordinates coords, Schematic s, int index) {
      coords = new ChunkCoordinates(coords);
      coords.field_71574_a = coords.field_71574_a + (this.x - s.width / 2);
      coords.field_71572_b = coords.field_71572_b + this.y;
      coords.field_71573_c = coords.field_71573_c + (this.z - s.length / 2);
      return new ControlPoint(coords, this.type, this.map.getControlPointInfo(this.type), index);
   }

   public enum ObjectiveType {
      NEUTRAL(0),
      RED(14),
      BLUE(11);

      public final int metadata;
      public final String key;

      ObjectiveType(int metadata) {
         this.metadata = metadata;
         this.key = this.name().toLowerCase(Locale.ROOT);
      }

      public String getLocalizedName() {
         return StatCollector.func_74838_a("gui.ingame.controlPoint." + this.key);
      }

      public String getLocalizedIcon() {
         return StatCollector.func_74838_a("gui.ingame.controlPoint." + this.key + ".icon");
      }

      public ObjectiveLocation.ObjectiveType cycle() {
         return FiskServerUtils.get(values(), this.ordinal() + 1);
      }

      public static ObjectiveLocation.ObjectiveType fromKey(String key) {
         switch (key) {
            case "red":
               return RED;
            case "blue":
               return BLUE;
            case "neutral":
               return NEUTRAL;
            default:
               return null;
         }
      }

      public static ObjectiveLocation.ObjectiveType fromOrdinal(int ordinal) {
         return FiskServerUtils.get(values(), ordinal);
      }
   }
}
