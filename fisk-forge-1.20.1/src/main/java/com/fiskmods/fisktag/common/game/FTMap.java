package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.common.block.BlockTeamSpawnMarker;
import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.schematic.Schematic;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.level.biome.BiomeGenBase;

public class FTMap {
   private final EnumMap<SpawnTeam, List<SpawnLocation>> teamSpawns = new EnumMap<>(SpawnTeam.class);
   private final EnumMap<ObjectiveLocation.ObjectiveType, ControlPointInfo> controlPoints = new EnumMap<>(ObjectiveLocation.ObjectiveType.class);
   private final List<ObjectiveLocation> objectives = new ArrayList<>();
   private Schematic schematic;
   private String name = "Unknown";
   private String author = "Unknown";
   private Biome biome = Biome.ocean;
   private int time = 6000;
   private float roundLength = 1.0F;
   private boolean deadlyWater;
   private Integer roofHeight;
   public final String identifier;

   public FTMap(String id) {
      this.identifier = id;
      this.schematic = new Schematic(new CompoundTag());
   }

   public FTMap(CompoundTag nbt) {
      this.identifier = nbt.getString("Id");
      this.schematic = new Schematic(nbt.getCompoundTag("Schematic"));
      this.name = nbt.getString("Name");
      this.author = nbt.getString("Author");
      this.biome = Biome.getBiome(nbt.getByte("Biome") & 255);
      this.time = nbt.getInteger("Time");
      this.roundLength = nbt.getFloat("RoundLength");
      this.deadlyWater = nbt.getBoolean("DeadlyWater");
      if (nbt.hasKey("Spawns", 9)) {
         ListTag list = nbt.getTagList("Spawns", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            SpawnLocation spawn = new SpawnLocation(this, list.getCompoundTagAt(i));
            this.getSpawns(spawn.team).add(spawn);
         }
      }

      if (nbt.hasKey("Objectives", 9)) {
         ListTag list = nbt.getTagList("Objectives", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            this.objectives.add(new ObjectiveLocation(this, list.getCompoundTagAt(i)));
         }
      }

      if (nbt.hasKey("ControlPoints", 10)) {
         CompoundTag tag = nbt.getCompoundTag("ControlPoints");

         for (ObjectiveLocation.ObjectiveType type : ObjectiveLocation.ObjectiveType.values()) {
            if (tag.hasKey(type.key, 10)) {
               this.controlPoints.put(type, new ControlPointInfo(tag.getCompoundTag(type.key)));
            }
         }
      }
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.setString("Id", this.identifier);
      nbt.setTag("Schematic", this.schematic.writeToNBT());
      nbt.setString("Name", this.name);
      nbt.setString("Author", this.author);
      nbt.setByte("Biome", (byte)this.biome.biomeID);
      nbt.setInteger("Time", this.time);
      nbt.setFloat("RoundLength", this.roundLength);
      nbt.setBoolean("DeadlyWater", this.deadlyWater);
      if (!this.teamSpawns.isEmpty()) {
         ListTag list = new ListTag();
         this.teamSpawns.values().stream().flatMap(Collection::stream).map(t -> t.writeToNBT(new CompoundTag())).forEach(list::appendTag);
         nbt.setTag("Spawns", list);
      }

      if (!this.objectives.isEmpty()) {
         ListTag list = new ListTag();
         this.objectives.forEach(t -> list.appendTag(t.writeToNBT(new CompoundTag())));
         nbt.setTag("Objectives", list);
      }

      if (!this.controlPoints.isEmpty()) {
         CompoundTag tag = new CompoundTag();
         this.controlPoints.forEach((k, v) -> tag.setTag(k.key, v.writeToNBT(new CompoundTag())));
         nbt.setTag("ControlPoints", tag);
      }

      return nbt;
   }

   public void loadSchematic(Schematic schematic) {
      this.schematic = schematic;

      for (int x = 0; x < schematic.width; x++) {
         for (int z = 0; z < schematic.length; z++) {
            for (int y = 0; y < schematic.height; y++) {
               int i = schematic.indexOf(x, y, z);
               Block block = schematic.get(schematic.blockAt(i));
               if (block == FTBlocks.teamSpawnMarker) {
                  int metadata = schematic.metadataAt(i);
                  SpawnTeam team = BlockTeamSpawnMarker.getTeam(metadata);
                  if (team != null) {
                     int dir = HorizontalDirectionalBlock.getDirection(metadata);
                     this.getSpawns(team).add(new SpawnLocation(this, team, new ChunkPosition(x, y, z), dir));
                  }
               } else if (block == FTBlocks.objectiveMarker) {
                  int metadata = schematic.metadataAt(i);
                  ObjectiveLocation.ObjectiveType type = ObjectiveLocation.ObjectiveType.fromOrdinal(metadata);
                  this.objectives.add(new ObjectiveLocation(this, type, x, y, z));
               }
            }
         }
      }
   }

   public String getName() {
      return this.name;
   }

   public String getAuthor() {
      return this.author;
   }

   public Schematic getSchematic() {
      return this.schematic;
   }

   public List<SpawnLocation> getSpawns(SpawnTeam team) {
      return this.teamSpawns.computeIfAbsent(team, t -> new ArrayList<>());
   }

   public List<SpawnLocation> getSpawns(ScoreTeam team) {
      return this.getSpawns(SpawnTeam.from(team));
   }

   public SpawnLocation getRandomSpawn(SpawnTeam team, Random rand) {
      List<SpawnLocation> list = this.getSpawns(team);
      return list.get(rand.nextInt(list.size()));
   }

   public SpawnLocation getRandomSpawn(ScoreTeam team, Random rand) {
      return this.getRandomSpawn(SpawnTeam.from(team), rand);
   }

   public List<ObjectiveLocation> getObjectives() {
      return this.objectives;
   }

   public ControlPointInfo getControlPointInfo(ObjectiveLocation.ObjectiveType type) {
      return this.controlPoints.getOrDefault(type, ControlPointInfo.EMPTY);
   }

   public Biome getBiome() {
      return this.biome;
   }

   public int getTime() {
      return this.time;
   }

   public float getRoundLength() {
      return this.roundLength;
   }

   public boolean isWaterDeadly() {
      return this.deadlyWater;
   }

   public int getRoofHeight() {
      return this.roofHeight != null ? this.roofHeight : this.schematic.height;
   }

   public AABB getBounds() {
      return AABB.getBoundingBox(
         -this.schematic.width / 2.0F, 0.0, -this.schematic.length / 2.0F, this.schematic.width / 2.0F, this.schematic.height, this.schematic.length / 2.0F
      );
   }

   public static FTMap read(String id, Reader reader) throws IOException {
      JsonReader in = new JsonReader(reader);
      Throwable var3 = null;

      try {
         FTMap map = new FTMap(id);
         in.beginObject();

         label194:
         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("name") && in.peek() == JsonToken.STRING) {
                  map.name = in.nextString();
                  continue;
               }

               if (name.equals("author") && in.peek() == JsonToken.STRING) {
                  map.author = in.nextString();
                  continue;
               }

               if (name.equals("biome") && in.peek() == JsonToken.STRING) {
                  String s = in.nextString();

                  for (Biome biome : Biome.getBiomeGenArray()) {
                     if (biome != null && s.equals(biome.biomeName)) {
                        map.biome = biome;
                        continue label194;
                     }
                  }
                  continue;
               }

               if (name.equals("time") && in.peek() == JsonToken.NUMBER) {
                  map.time = Math.abs((int)in.nextDouble() % 24000);
                  continue;
               }

               if (name.equals("roundLengthMultiplier") && in.peek() == JsonToken.NUMBER) {
                  map.roundLength = (float)in.nextDouble();
                  continue;
               }

               if (name.equals("isWaterDeadly") && in.peek() == JsonToken.BOOLEAN) {
                  map.deadlyWater = in.nextBoolean();
                  continue;
               }

               if (name.equals("roofHeight") && in.peek() == JsonToken.NUMBER) {
                  map.roofHeight = in.nextInt();
                  continue;
               }

               if (name.equals("controlPoints") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        ObjectiveLocation.ObjectiveType type = ObjectiveLocation.ObjectiveType.fromKey(in.nextName());
                        if (type != null) {
                           ControlPointInfo info = ControlPointInfo.read(in);
                           if (info != null) {
                              map.controlPoints.put(type, info);
                           }
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return map;
      } catch (Throwable var18) {
         var3 = var18;
         throw var18;
      } finally {
         if (in != null) {
            if (var3 != null) {
               try {
                  in.close();
               } catch (Throwable var17) {
                  var3.addSuppressed(var17);
               }
            } else {
               in.close();
            }
         }
      }
   }
}
