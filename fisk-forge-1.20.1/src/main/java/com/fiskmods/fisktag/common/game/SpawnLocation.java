package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.schematic.Schematic;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.util.Mth;

public class SpawnLocation {
   private final FTMap map;
   public final SpawnTeam team;
   public final ChunkCoordinates spawnpoint;
   public final int direction;

   public SpawnLocation(FTMap map, SpawnTeam team, ChunkCoordinates spawnpoint, int direction) {
      this.map = map;
      this.team = team;
      this.spawnpoint = spawnpoint;
      this.direction = direction;
   }

   public SpawnLocation(FTMap map, CompoundTag nbt) {
      this.map = map;
      this.team = SpawnTeam.fromOrdinal(nbt.getByte("Team"));
      this.spawnpoint = new ChunkCoordinates(nbt.getInteger("x"), nbt.getInteger("y"), nbt.getInteger("z"));
      this.direction = nbt.getByte("dir") & 3;
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.setByte("Team", (byte)this.team.ordinal());
      nbt.setInteger("x", this.spawnpoint.posX);
      nbt.setInteger("y", this.spawnpoint.posY);
      nbt.setInteger("z", this.spawnpoint.posZ);
      nbt.setByte("dir", (byte)this.direction);
      return nbt;
   }

   public float getYaw() {
      return 180 + this.direction * 90;
   }

   public float distanceToSq(Entity entity) {
      FTMapData data = FTMapData.get(entity.worldObj);
      Schematic s = this.map.getSchematic();
      int x = this.spawnpoint.posX + data.mapCoords.posX - s.width / 2;
      int y = this.spawnpoint.posY + data.mapCoords.posY;
      int z = this.spawnpoint.posZ + data.mapCoords.posZ - s.length / 2;
      float dx = (float)(entity.posX - x - 0.5);
      float dy = (float)(entity.posY - y);
      float dz = (float)(entity.posZ - z - 0.5);
      return dx * dx + dy * dy + dz * dz;
   }

   public float distanceTo(Entity entity) {
      return Mth.sqrt_float(this.distanceToSq(entity));
   }

   public void setToLocation(ServerPlayer player) {
      FTMapData data = FTMapData.get(player.worldObj);
      Schematic s = this.map.getSchematic();
      int x = this.spawnpoint.posX + data.mapCoords.posX - s.width / 2;
      int y = this.spawnpoint.posY + data.mapCoords.posY;
      int z = this.spawnpoint.posZ + data.mapCoords.posZ - s.length / 2;
      player.playerNetServerHandler.setPlayerLocation(x + 0.5, y, z + 0.5, this.getYaw(), 0.0F);
   }
}
