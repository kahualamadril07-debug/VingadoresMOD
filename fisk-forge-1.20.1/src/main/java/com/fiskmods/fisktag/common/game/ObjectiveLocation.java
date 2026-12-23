package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.schematic.Schematic;
import com.fiskmods.heroes.util.FiskServerUtils;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.client.resources.language.I18n;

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
      this.x = nbt.getInteger("x");
      this.y = nbt.getInteger("y");
      this.z = nbt.getInteger("z");
      this.map = map;
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.setByte("Type", (byte)this.type.ordinal());
      nbt.setInteger("x", this.x);
      nbt.setInteger("y", this.y);
      nbt.setInteger("z", this.z);
      return nbt;
   }

   public ControlPoint makeControlPoint(ChunkPosition coords, Schematic s, int index) {
      coords = new ChunkPosition(coords);
      coords.posX = coords.posX + (this.x - s.width / 2);
      coords.posY = coords.posY + this.y;
      coords.posZ = coords.posZ + (this.z - s.length / 2);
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
         return Language.translateToLocal("gui.ingame.controlPoint." + this.key);
      }

      public String getLocalizedIcon() {
         return Language.translateToLocal("gui.ingame.controlPoint." + this.key + ".icon");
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
