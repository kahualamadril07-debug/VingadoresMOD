package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.schematic.Schematic;
import com.fiskmods.heroes.util.FiskServerUtils;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/** Port fiel de ObjectiveLocation (fisktag 1.7.10): marcador de objetivo (control point) do mapa. */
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

   public ObjectiveLocation(FTMap map, CompoundTag nbt) {
      this.type = ObjectiveLocation.ObjectiveType.fromOrdinal(nbt.getByte("Type"));
      this.x = nbt.getInt("x");
      this.y = nbt.getInt("y");
      this.z = nbt.getInt("z");
      this.map = map;
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.putByte("Type", (byte)this.type.ordinal());
      nbt.putInt("x", this.x);
      nbt.putInt("y", this.y);
      nbt.putInt("z", this.z);
      return nbt;
   }

   public ControlPoint makeControlPoint(BlockPos coords, Schematic s, int index) {
      BlockPos adjusted = coords.offset(this.x - s.width / 2, this.y, this.z - s.length / 2);
      return new ControlPoint(adjusted, this.type, this.map.getControlPointInfo(this.type), index);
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
         return Component.translatable("gui.ingame.controlPoint." + this.key).getString();
      }

      public String getLocalizedIcon() {
         return Component.translatable("gui.ingame.controlPoint." + this.key + ".icon").getString();
      }

      public ObjectiveType cycle() {
         return FiskServerUtils.get(values(), this.ordinal() + 1);
      }

      public static ObjectiveType fromKey(String key) {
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

      public static ObjectiveType fromOrdinal(int ordinal) {
         return FiskServerUtils.get(values(), ordinal);
      }
   }
}
