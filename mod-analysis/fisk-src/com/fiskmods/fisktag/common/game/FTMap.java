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
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.biome.BiomeGenBase;

public class FTMap {
   private final EnumMap<SpawnTeam, List<SpawnLocation>> teamSpawns = new EnumMap<>(SpawnTeam.class);
   private final EnumMap<ObjectiveLocation.ObjectiveType, ControlPointInfo> controlPoints = new EnumMap<>(ObjectiveLocation.ObjectiveType.class);
   private final List<ObjectiveLocation> objectives = new ArrayList<>();
   private Schematic schematic;
   private String name = "Unknown";
   private String author = "Unknown";
   private BiomeGenBase biome = BiomeGenBase.field_76771_b;
   private int time = 6000;
   private float roundLength = 1.0F;
   private boolean deadlyWater;
   private Integer roofHeight;
   public final String identifier;

   public FTMap(String id) {
      this.identifier = id;
      this.schematic = new Schematic(new NBTTagCompound());
   }

   public FTMap(NBTTagCompound nbt) {
      this.identifier = nbt.func_74779_i("Id");
      this.schematic = new Schematic(nbt.func_74775_l("Schematic"));
      this.name = nbt.func_74779_i("Name");
      this.author = nbt.func_74779_i("Author");
      this.biome = BiomeGenBase.func_150568_d(nbt.func_74771_c("Biome") & 255);
      this.time = nbt.func_74762_e("Time");
      this.roundLength = nbt.func_74760_g("RoundLength");
      this.deadlyWater = nbt.func_74767_n("DeadlyWater");
      if (nbt.func_150297_b("Spawns", 9)) {
         NBTTagList list = nbt.func_150295_c("Spawns", 10);

         for (int i = 0; i < list.func_74745_c(); i++) {
            SpawnLocation spawn = new SpawnLocation(this, list.func_150305_b(i));
            this.getSpawns(spawn.team).add(spawn);
         }
      }

      if (nbt.func_150297_b("Objectives", 9)) {
         NBTTagList list = nbt.func_150295_c("Objectives", 10);

         for (int i = 0; i < list.func_74745_c(); i++) {
            this.objectives.add(new ObjectiveLocation(this, list.func_150305_b(i)));
         }
      }

      if (nbt.func_150297_b("ControlPoints", 10)) {
         NBTTagCompound tag = nbt.func_74775_l("ControlPoints");

         for (ObjectiveLocation.ObjectiveType type : ObjectiveLocation.ObjectiveType.values()) {
            if (tag.func_150297_b(type.key, 10)) {
               this.controlPoints.put(type, new ControlPointInfo(tag.func_74775_l(type.key)));
            }
         }
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74778_a("Id", this.identifier);
      nbt.func_74782_a("Schematic", this.schematic.writeToNBT());
      nbt.func_74778_a("Name", this.name);
      nbt.func_74778_a("Author", this.author);
      nbt.func_74774_a("Biome", (byte)this.biome.field_76756_M);
      nbt.func_74768_a("Time", this.time);
      nbt.func_74776_a("RoundLength", this.roundLength);
      nbt.func_74757_a("DeadlyWater", this.deadlyWater);
      if (!this.teamSpawns.isEmpty()) {
         NBTTagList list = new NBTTagList();
         this.teamSpawns.values().stream().flatMap(Collection::stream).map(t -> t.writeToNBT(new NBTTagCompound())).forEach(list::func_74742_a);
         nbt.func_74782_a("Spawns", list);
      }

      if (!this.objectives.isEmpty()) {
         NBTTagList list = new NBTTagList();
         this.objectives.forEach(t -> list.func_74742_a(t.writeToNBT(new NBTTagCompound())));
         nbt.func_74782_a("Objectives", list);
      }

      if (!this.controlPoints.isEmpty()) {
         NBTTagCompound tag = new NBTTagCompound();
         this.controlPoints.forEach((k, v) -> tag.func_74782_a(k.key, v.writeToNBT(new NBTTagCompound())));
         nbt.func_74782_a("ControlPoints", tag);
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
                     int dir = BlockDirectional.func_149895_l(metadata);
                     this.getSpawns(team).add(new SpawnLocation(this, team, new ChunkCoordinates(x, y, z), dir));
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

   public BiomeGenBase getBiome() {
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

   public AxisAlignedBB getBounds() {
      return AxisAlignedBB.func_72330_a(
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

                  for (BiomeGenBase biome : BiomeGenBase.func_150565_n()) {
                     if (biome != null && s.equals(biome.field_76791_y)) {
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
