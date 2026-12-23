package com.fiskmods.fisktag;

import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.configuration.FiskTagConfigRegistry;
import com.fiskmods.fisktag.common.event.CommonEventHandlerFT;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.SpawnTeam;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageFTSession;
import com.fiskmods.fisktag.common.network.MessageSetConfiguration;
import com.fiskmods.fisktag.schematic.SchematicOperation;
import com.fiskmods.fisktag.schematic.ThrottledSchematicExecutor;
import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.util.FiskMath;
import com.google.common.collect.Iterables;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.server.level.ServerChunkCache.ChunkTracker;
import net.minecraft.server.level.ServerChunkCache.ChunkTrackerEntry;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import org.apache.commons.lang3.StringUtils;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.WorldSavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.level.storage.MapStorage;

public class FTMapData extends WorldSavedData {
   public final Map<String, FTMap> maps = Collections.synchronizedMap(new HashMap<>());
   private final RegistryReference<FiskTagConfig> configRef = RegistryReference.of(FiskTagConfigRegistry::get);
   private final Map<String, Boolean> prevGameRules = new HashMap<>();
   private FiskTagSession session;
   private FTMap projectedMap;
   public ChunkCoordinates mapCoords = new ChunkCoordinates();
   private boolean enabled;
   private Level world;

   public FTMapData(String s) {
      super(s);
   }

   public static FTMapData get(Level world) {
      MapStorage storage = world.mapStorage;
      FTMapData instance = (FTMapData)storage.loadData(FTMapData.class, "fisktag");
      if (instance == null) {
         instance = new FTMapData("fisktag");
         instance.markDirty();
         storage.setData("fisktag", instance);
      }

      instance.world = world;
      return instance;
   }

   public void update() {
      if (this.session != null) {
         this.session.update(this.world);
      }
   }

   public void onUnload() {
      this.configRef.markTransient();
   }

   public void readFromNBT(CompoundTag nbt) {
      this.enabled = nbt.getBoolean("Enabled");
      if (nbt.hasKey("Maps", 9)) {
         ListTag list = nbt.getTagList("Maps", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            FTMap map = new FTMap(list.getCompoundTagAt(i));
            if (!StringUtils.isNullOrEmpty(map.identifier)) {
               this.maps.put(map.identifier, map);
            }
         }

         this.projectedMap = this.maps.get(nbt.getString("ProjectedMap"));
      }

      if (nbt.hasKey("Configuration", 8)) {
         this.configRef.set(nbt.getString("Configuration"));
      }

      if (nbt.hasKey("MapCoords", 10)) {
         CompoundTag tag = nbt.getCompoundTag("MapCoords");
         this.mapCoords = new ChunkCoordinates(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
      }

      if (nbt.hasKey("PrevGameRules", 10)) {
         CompoundTag tag = nbt.getCompoundTag("PrevGameRules");
         tag.getKeySet().forEach(t -> {
            Boolean var10000 = this.prevGameRules.put(t, tag.getBoolean(t));
         });
      }

      if (nbt.hasKey("Session", 10)) {
         this.setSession(new FiskTagSession(this, nbt.getCompoundTag("Session")));
      }
   }

   public void writeToNBT(CompoundTag nbt) {
      nbt.setBoolean("Enabled", this.enabled);
      synchronized (this.maps) {
         if (!this.maps.isEmpty()) {
            ListTag list = new ListTag();

            for (Entry<String, FTMap> e : this.maps.entrySet()) {
               list.appendTag(e.getValue().writeToNBT(new CompoundTag()));
            }

            nbt.setTag("Maps", list);
         }
      }

      if (!this.configRef.isEmpty()) {
         nbt.setString("Configuration", this.configRef.getKey());
      }

      if (this.projectedMap != null) {
         nbt.setString("ProjectedMap", this.projectedMap.identifier);
      }

      if (this.mapCoords != null) {
         CompoundTag tag = new CompoundTag();
         tag.setInteger("x", this.mapCoords.posX);
         tag.setInteger("y", this.mapCoords.posY);
         tag.setInteger("z", this.mapCoords.posZ);
         nbt.setTag("MapCoords", tag);
      }

      if (!this.prevGameRules.isEmpty()) {
         CompoundTag tag = new CompoundTag();
         this.prevGameRules.forEach(tag::setBoolean);
         nbt.setTag("PrevGameRules", tag);
      }

      if (this.session != null) {
         nbt.setTag("Session", this.session.writeToNBT(new CompoundTag()));
      }
   }

   private void storeGameRule(GameRules gr, String rule, boolean value) {
      this.prevGameRules.put(rule, gr.getGameRuleBooleanValue(rule));
      gr.setOrCreateGameRule(rule, String.valueOf(value));
   }

   private void restoreGameRule(GameRules gr, String rule) {
      if (this.prevGameRules.containsKey(rule)) {
         gr.setOrCreateGameRule(rule, String.valueOf(this.prevGameRules.get(rule)));
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isActive() {
      return this.enabled && this.world != null && this.world.provider.dimensionId == 0;
   }

   public void setEnabled(boolean flag) {
      boolean updateTracking = false;
      if (!this.world.isRemote) {
         if (this.enabled != flag) {
            GameRules gr = this.world.getGameRules();
            if (this.enabled) {
               this.restoreGameRule(gr, "doFireTick");
               this.restoreGameRule(gr, "mobGriefing");
               this.restoreGameRule(gr, "keepInventory");
               this.restoreGameRule(gr, "doMobSpawning");
               this.restoreGameRule(gr, "doMobLoot");
               this.restoreGameRule(gr, "doTileDrops");
               this.restoreGameRule(gr, "doDaylightCycle");
            } else {
               this.storeGameRule(gr, "doFireTick", false);
               this.storeGameRule(gr, "mobGriefing", false);
               this.storeGameRule(gr, "keepInventory", true);
               this.storeGameRule(gr, "doMobSpawning", false);
               this.storeGameRule(gr, "doMobLoot", false);
               this.storeGameRule(gr, "doTileDrops", false);
               this.storeGameRule(gr, "doDaylightCycle", false);
            }

            FTNetworkManager.wrapper.sendToAll(new MessageFTSession.Enable(flag));
            updateTracking = true;
         }

         if (flag) {
            CommonEventHandlerFT.updateScoreboard(this.world);
         }
      }

      this.enabled = flag;
      this.markDirty();
      if (!FiskTag.DEVENV) {
         if (!this.world.isRemote && updateTracking && !FiskTag.DEVENV) {
            EntityTracker tracker = ((ServerLevel)this.world).getEntityTracker();

            for (Player tracked : this.world.playerEntities) {
               EntityTrackerEntry e = (EntityTrackerEntry)tracker.trackedEntityHashTable.lookup(tracked.getEntityId());
               if (e != null) {
                  e.trackingDistanceThreshold = ASMHooks.getEntityTrackingRange(e.trackingDistanceThreshold, tracked, e.trackingDistanceThreshold);

                  for (ServerPlayer player : this.world.playerEntities) {
                     if (player != e.trackedEntity) {
                        e.updatePlayerEntity(player);
                     }
                  }
               }
            }

            tracker.updateTrackedEntities();
         }
      }
   }

   public FTMap getMap(FiskTagConfig config, String key) {
      FiskTagConfig.MapRepository repo = (FiskTagConfig.MapRepository)config.getMaps().get(key);
      return repo != null ? this.maps.get(repo.globalId) : null;
   }

   public FTMap getRandomMap(Gamemode gamemode, Random rand) {
      synchronized (this.maps) {
         FiskTagConfig config = this.configRef.get();
         return config == null
            ? (FTMap)Iterables.get(this.maps.values(), rand.nextInt(this.maps.size()))
            : FiskMath.getWeighted(
               rand, gamemode.isTeamBased() ? config.getMaps(this) : config.getMaps(this, t -> !t.getSpawns(SpawnTeam.NEUTRAL).isEmpty()), config::getMapWeight
            );
      }
   }

   public Gamemode getRandomGamemode(Random rand, int players) {
      FiskTagConfig config = this.configRef.get();
      return config == null
         ? (Gamemode)Iterables.get(Gamemode.REGISTRY.values(), rand.nextInt(Gamemode.REGISTRY.size()))
         : FiskMath.getWeighted(rand, Iterables.filter(config.getGamemodes(), t -> t.gamemode.getMinPlayerCount() <= players), t -> t.weight).gamemode;
   }

   public Optional<FiskTagConfig> config() {
      return this.configRef.optional();
   }

   public FiskTagConfig getConfig() {
      return this.configRef.get();
   }

   public String getConfigKey() {
      return this.configRef.getKey();
   }

   public void setConfig(String key) {
      if (!Objects.equals(this.configRef.getKey(), key)) {
         this.configRef.set(key);
         if (!this.world.isRemote) {
            FTNetworkManager.wrapper.sendToAll(new MessageSetConfiguration(key));
         }
      }
   }

   public void setConfig(FiskTagConfig config) {
      this.setConfig(config.getName());
   }

   public FTMap getProjectedMap() {
      return this.projectedMap;
   }

   public boolean projectMap(String id) {
      if (id == null) {
         if (this.projectedMap != null) {
            ThrottledSchematicExecutor.create()
               .execute(this.projectedMap.getSchematic().agent(this.world, this.mapCoords).centered(), SchematicOperation.CLEAR);
            this.projectedMap = null;
            this.markDirty();
         }

         return true;
      } else {
         FTMap map = this.maps.get(id);
         if (map != null) {
            this.projectMap(null);
            ThrottledSchematicExecutor.create().execute(map.getSchematic().agent(this.world, this.mapCoords).centered(), SchematicOperation.PROJECT);
            this.projectedMap = map;
            this.markDirty();
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean removeMap(String id) {
      if (this.maps.remove(id) != null) {
         this.markDirty();
         return true;
      } else {
         return false;
      }
   }

   public FiskTagSession getSession() {
      return this.session;
   }

   public FiskTagSession getActiveSession() {
      return this.enabled && this.world != null && this.world.provider.dimensionId == 0 ? this.session : null;
   }

   public void setSession(FiskTagSession session) {
      this.session = session;
      this.markDirty();
   }
}
