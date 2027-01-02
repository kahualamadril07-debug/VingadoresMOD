package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.schematic.Schematic;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Port fiel de SpawnLocation (fisktag 1.7.10): ponto de spawn de um time no mapa. */
public class SpawnLocation {
   private final FTMap map;
   public final SpawnTeam team;
   public final BlockPos spawnpoint;
   public final int direction;

   public SpawnLocation(FTMap map, SpawnTeam team, BlockPos spawnpoint, int direction) {
      this.map = map;
      this.team = team;
      this.spawnpoint = spawnpoint;
      this.direction = direction;
   }

   public SpawnLocation(FTMap map, CompoundTag nbt) {
      this.map = map;
      this.team = SpawnTeam.fromOrdinal(nbt.getByte("Team"));
      this.spawnpoint = new BlockPos(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"));
      this.direction = nbt.getByte("dir") & 3;
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.putByte("Team", (byte)this.team.ordinal());
      nbt.putInt("x", this.spawnpoint.getX());
      nbt.putInt("y", this.spawnpoint.getY());
      nbt.putInt("z", this.spawnpoint.getZ());
      nbt.putByte("dir", (byte)this.direction);
      return nbt;
   }

   public float getYaw() {
      return 180 + this.direction * 90;
   }

   public float distanceToSq(Entity entity) {
      FTMapData data = FTMapData.get(entity.level());
      Schematic s = this.map.getSchematic();
      int x = this.spawnpoint.getX() + data.mapCoords.getX() - s.width / 2;
      int y = this.spawnpoint.getY() + data.mapCoords.getY();
      int z = this.spawnpoint.getZ() + data.mapCoords.getZ() - s.length / 2;
      float dx = (float)(entity.getX() - x - 0.5);
      float dy = (float)(entity.getY() - y);
      float dz = (float)(entity.getZ() - z - 0.5);
      return dx * dx + dy * dy + dz * dz;
   }

   public float distanceTo(Entity entity) {
      return Mth.sqrt(this.distanceToSq(entity));
   }

   public void setToLocation(ServerPlayer player) {
      FTMapData data = FTMapData.get(player.level());
      Schematic s = this.map.getSchematic();
      int x = this.spawnpoint.getX() + data.mapCoords.getX() - s.width / 2;
      int y = this.spawnpoint.getY() + data.mapCoords.getY();
      int z = this.spawnpoint.getZ() + data.mapCoords.getZ() - s.length / 2;
      player.teleportTo((ServerLevel)player.level(), x + 0.5, y, z + 0.5, this.getYaw(), 0.0F);
   }
}
