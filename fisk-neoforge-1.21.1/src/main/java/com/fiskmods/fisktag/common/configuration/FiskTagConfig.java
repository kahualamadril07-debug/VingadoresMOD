package com.fiskmods.fisktag.common.configuration;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** Port fiel de FiskTagConfig (1.7.10).
 *  F9g: getMapWeight/isImported/getMaps(FTMapData) religados fieis (FTMap e o campo maps
 *  do FTMapData portados neste lote). */
public class FiskTagConfig implements IDispatchTarget<FiskTagConfig> {
   private final SoundDispatcher dispatcher;
   private final EnumMap<ScoreTeam, FTTeam> teams = new EnumMap<>(ScoreTeam.class);
   public final int controlPointColor;
   public final FiskTagConfig.CaptureTicks captureTicks;
   public final int roundLength;
   public final FiskTagConfig.MenuLayout layout;
   private final ImmutableList<FTClass> classes;
   private final ImmutableList<GamemodeEntry> gamemodes;
   private final ImmutableMap<String, FiskTagConfig.MapRepository> maps;
   private final List<String> weaponKeys;
   private ImmutableList<FiskTagWeapon> weapons;
   private String name;

   public FiskTagConfig(
      int roundLength,
      int controlPointColor,
      FiskTagConfig.CaptureTicks captureTicks,
      FiskTagConfig.MenuLayout layout,
      List<String> weaponKeys,
      List<FTClass> classes,
      List<GamemodeEntry> gamemodes,
      Map<String, FiskTagConfig.MapRepository> maps,
      SoundDispatcher dispatcher
   ) {
      this.roundLength = roundLength;
      this.controlPointColor = controlPointColor;
      this.captureTicks = captureTicks;
      this.layout = layout;
      this.weaponKeys = weaponKeys;
      this.classes = ImmutableList.copyOf(classes);
      this.gamemodes = ImmutableList.copyOf(gamemodes);
      this.maps = ImmutableMap.copyOf(maps);
      this.dispatcher = dispatcher;
   }

   void register(ResourceLocation id) {
      if (this.name == null) {
         this.name = id.toString();
         Builder<FiskTagWeapon> builder = ImmutableList.builder();
         HeroPackEngine.getNavigator().push(id.toString());

         for (String key : this.weaponKeys) {
            FiskTagWeapon weapon = FiskTagWeaponRegistry.get(key);
            if (weapon == null) {
               HeroPackEngine.warnWithPath("Unknown FiskTag Weapon '{}'", key);
            } else {
               builder.add(weapon);
            }
         }

         HeroPackEngine.getNavigator().back();
         this.weapons = builder.build();
      }
   }

   public String getName() {
      return this.name;
   }

   public ImmutableList<FiskTagWeapon> getWeapons() {
      return this.weapons;
   }

   public ImmutableList<FTClass> getClasses() {
      return this.classes;
   }

   public FTClass getClass(int index) {
      return index >= 0 && index < this.classes.size() ? (FTClass)this.classes.get(index) : FTClass.UNKNOWN;
   }

   public ImmutableList<GamemodeEntry> getGamemodes() {
      return this.gamemodes;
   }

   public ImmutableMap<String, FiskTagConfig.MapRepository> getMaps() {
      return this.maps;
   }

   public int getMapWeight(FTMap map) {
      return this.maps.values().stream().filter(t -> t.globalId.equals(map.identifier)).mapToInt(t -> t.weight).findFirst().orElse(1);
   }

   public boolean isImported(FTMapData data) {
      synchronized (data.maps) {
         return this.maps.values().stream().map(t -> t.globalId).allMatch(data.maps::containsKey);
      }
   }

   public List<FTMap> getMaps(FTMapData data) {
      synchronized (data.maps) {
         return this.maps.values().stream().map(t -> data.maps.get(t.globalId)).collect(Collectors.toList());
      }
   }

   public List<FTMap> getMaps(FTMapData data, Predicate<FTMap> pred) {
      synchronized (data.maps) {
         return this.maps.values().stream().map(t -> data.maps.get(t.globalId)).filter(pred).collect(Collectors.toList());
      }
   }

   public FTTeam getTeam(ScoreTeam team) {
      return this.teams.get(team);
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return this.dispatcher;
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.FISKTAG;
   }

   @Override
   public void dispatchToBytes(ByteBuf buf) {
      SaveHelper.writeUTF8String(buf, this.getName());
   }

   public static FiskTagConfig fromBytes(ByteBuf buf) {
      return FiskTagConfigRegistry.get(SaveHelper.readUTF8String(buf));
   }

   public static void ifPresent(Level world, Consumer<FiskTagConfig> consumer) {
      FTMapData.get(world).config().ifPresent(consumer);
   }

   public static void dispatchSound(Entity entity, SoundTrigger trigger) {
      ifPresent(entity.level(), t -> t.dispatchSoundAtEntity(entity, trigger));
   }

   public static void dispatchSound(Level world, double x, double y, double z, SoundTrigger trigger) {
      ifPresent(world, t -> t.dispatchSoundAt(world, x, y, z, trigger));
   }

   public static class Adapter extends JsonTypeDeserializer<FiskTagConfig> {
      public Adapter() {
      }

      public FiskTagConfig deserialize(JsonReader in) throws IOException {
         List<String> weapons = new ArrayList<>();
         List<FTClass> classes = new ArrayList<>();
         List<GamemodeEntry> gamemodes = new ArrayList<>();
         SoundDispatcher dispatcher = SoundDispatcher.EMPTY;
         Map<String, FiskTagConfig.MapRepository> maps = new HashMap<>();
         FiskTagConfig.MenuLayout layout = FiskTagConfig.MenuLayout.DEFAULT;
         FiskTagConfig.CaptureTicks captureTicks = FiskTagConfig.CaptureTicks.DEFAULT;
         FTTeam redTeam = null;
         FTTeam blueTeam = null;
         int controlPointColor = -1;
         int roundLength = 300;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("roundLength") && in.peek() == JsonToken.NUMBER) {
                  roundLength = (int)Math.round(in.nextDouble());
                  continue;
               }

               if (name.equals("teams") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (name.equals("red") ? (redTeam = FTTeam.read(in)) != null : name.equals("blue") && (blueTeam = FTTeam.read(in)) != null) {
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("controlPointColor")) {
                  controlPointColor = JsonHelper.readInt(in, -1);
                  continue;
               }

               if (name.equals("controlPointCaptureTime")) {
                  captureTicks = FiskTagConfig.CaptureTicks.read(in);
                  continue;
               }

               if (name.equals("menuLayout")) {
                  layout = FiskTagConfig.MenuLayout.read(in);
                  continue;
               }

               if (name.equals("weapons") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  weapons.addAll(JsonHelper.readStringList(in));
                  continue;
               }

               if (name.equals("classes") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  in.beginArray();

                  while (in.hasNext()) {
                     FTClass clazz = FTClass.read(in);
                     if (clazz != null) {
                        classes.add(clazz);
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endArray();
                  continue;
               }

               if (name.equals("gamemodes") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     GamemodeEntry gamemode = GamemodeEntry.read(in);
                     if (gamemode != null) {
                        gamemodes.add(gamemode);
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("maps") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        FiskTagConfig.MapRepository repo = FiskTagConfig.MapRepository.read(in, in.nextName());
                        if (repo != null) {
                           maps.put(repo.key, repo);
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("soundEvents")) {
                  dispatcher = SoundDispatcher.read(in);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (weapons.isEmpty()) {
            throw new IllegalStateException("FiskTag configurations must contain at least one weapon!");
         } else if (classes.isEmpty()) {
            throw new IllegalStateException("FiskTag configurations must contain at least one class!");
         } else if (gamemodes.isEmpty()) {
            throw new IllegalStateException("FiskTag configurations must contain at least one gamemode!");
         } else if (maps.isEmpty()) {
            throw new IllegalStateException("FiskTag configurations must contain at least one map!");
         } else if (redTeam != null && blueTeam != null) {
            FiskTagConfig config = new FiskTagConfig(roundLength, controlPointColor, captureTicks, layout, weapons, classes, gamemodes, maps, dispatcher);
            config.teams.put(ScoreTeam.RED, redTeam);
            config.teams.put(ScoreTeam.BLUE, blueTeam);
            return config;
         } else {
            throw new IllegalStateException("FiskTag configurations must define both the red and blue team!");
         }
      }
   }

   public static class CaptureTicks {
      public static final FiskTagConfig.CaptureTicks DEFAULT = new FiskTagConfig.CaptureTicks(200, 100);
      public final int controller;
      public final int koth;

      public CaptureTicks(int controller, int koth) {
         this.controller = controller;
         this.koth = koth;
      }

      public static FiskTagConfig.CaptureTicks read(JsonReader in) throws IOException {
         if (in.peek() != JsonToken.BEGIN_OBJECT) {
            return DEFAULT;
         }

         int controller = 200;
         int koth = 100;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("controller") && in.peek() == JsonToken.NUMBER) {
                  controller = Math.max((int)in.nextDouble(), 1);
                  continue;
               }

               if (name.equals("kingofthehill") && in.peek() == JsonToken.NUMBER) {
                  koth = Math.max((int)in.nextDouble(), 1);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new FiskTagConfig.CaptureTicks(controller, koth);
      }
   }

   public static class MapRepository {
      public final String key;
      public final String repository;
      public final String path;
      public final String url;
      public final String globalId;
      public final int weight;

      public MapRepository(String key, String repository, String path, int weight) {
         this.key = key;
         this.repository = repository;
         this.path = path;
         this.weight = Math.max(weight, 1);
         this.url = String.format("https://raw.githubusercontent.com/%s/master/%s", repository, path);
         this.globalId = repository + ":" + path;
      }

      public static FiskTagConfig.MapRepository read(JsonReader in, String id) throws IOException {
         if (in.peek() != JsonToken.BEGIN_OBJECT) {
            return null;
         }

         String repository = null;
         String path = null;
         int weight = 1;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("repository") && in.peek() == JsonToken.STRING) {
                  repository = in.nextString();
                  continue;
               }

               if (name.equals("path") && in.peek() == JsonToken.STRING) {
                  path = in.nextString();
                  continue;
               }

               if (name.equals("weight") && in.peek() == JsonToken.NUMBER) {
                  weight = (int)in.nextDouble();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (repository == null) {
            throw new IllegalStateException(String.format("FiskTag configuration map entry '%s' is missing required tag \"repository\"!", id));
         } else if (path == null) {
            throw new IllegalStateException(String.format("FiskTag configuration map entry '%s' is missing required tag \"path\"!", id));
         } else {
            return new FiskTagConfig.MapRepository(id, repository, path, weight);
         }
      }
   }

   public static class MenuLayout {
      public static final FiskTagConfig.MenuLayout DEFAULT = new FiskTagConfig.MenuLayout(6, 4);
      public final int classRowSize;
      public final int weaponRowSize;

      public MenuLayout(int classRowSize, int weaponRowSize) {
         this.classRowSize = classRowSize;
         this.weaponRowSize = weaponRowSize;
      }

      public static FiskTagConfig.MenuLayout read(JsonReader in) throws IOException {
         if (in.peek() != JsonToken.BEGIN_OBJECT) {
            return DEFAULT;
         }

         int classRowSize = 6;
         int weaponRowSize = 4;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("classRowSize") && in.peek() == JsonToken.NUMBER) {
                  classRowSize = Math.max((int)in.nextDouble(), 1);
                  continue;
               }

               if (name.equals("weaponRowSize") && in.peek() == JsonToken.NUMBER) {
                  weaponRowSize = Math.max((int)in.nextDouble(), 1);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new FiskTagConfig.MenuLayout(classRowSize, weaponRowSize);
      }
   }
}
