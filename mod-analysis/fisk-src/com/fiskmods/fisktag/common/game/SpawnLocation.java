package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.schematic.Schematic;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;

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

   public SpawnLocation(FTMap map, NBTTagCompound nbt) {
      this.map = map;
      this.team = SpawnTeam.fromOrdinal(nbt.func_74771_c("Team"));
      this.spawnpoint = new ChunkCoordinates(nbt.func_74762_e("x"), nbt.func_74762_e("y"), nbt.func_74762_e("z"));
      this.direction = nbt.func_74771_c("dir") & 3;
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74774_a("Team", (byte)this.team.ordinal());
      nbt.func_74768_a("x", this.spawnpoint.field_71574_a);
      nbt.func_74768_a("y", this.spawnpoint.field_71572_b);
      nbt.func_74768_a("z", this.spawnpoint.field_71573_c);
      nbt.func_74774_a("dir", (byte)this.direction);
      return nbt;
   }

   public float getYaw() {
      return 180 + this.direction * 90;
   }

   public float distanceToSq(Entity entity) {
      FTMapData data = FTMapData.get(entity.field_70170_p);
      Schematic s = this.map.getSchematic();
      int x = this.spawnpoint.field_71574_a + data.mapCoords.field_71574_a - s.width / 2;
      int y = this.spawnpoint.field_71572_b + data.mapCoords.field_71572_b;
      int z = this.spawnpoint.field_71573_c + data.mapCoords.field_71573_c - s.length / 2;
      float dx = (float)(entity.field_70165_t - x - 0.5);
      float dy = (float)(entity.field_70163_u - y);
      float dz = (float)(entity.field_70161_v - z - 0.5);
      return dx * dx + dy * dy + dz * dz;
   }

   public float distanceTo(Entity entity) {
      return MathHelper.func_76129_c(this.distanceToSq(entity));
   }

   public void setToLocation(EntityPlayerMP player) {
      FTMapData data = FTMapData.get(player.field_70170_p);
      Schematic s = this.map.getSchematic();
      int x = this.spawnpoint.field_71574_a + data.mapCoords.field_71574_a - s.width / 2;
      int y = this.spawnpoint.field_71572_b + data.mapCoords.field_71572_b;
      int z = this.spawnpoint.field_71573_c + data.mapCoords.field_71573_c - s.length / 2;
      player.field_71135_a.func_147364_a(x + 0.5, y, z + 0.5, this.getYaw(), 0.0F);
   }
}
