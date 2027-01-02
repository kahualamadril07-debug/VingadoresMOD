package com.fiskmods.fisktag;

import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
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
import com.fiskmods.heroes.util.FiskMath;
import com.google.common.collect.Iterables;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/** Port fiel (adaptado) de FTMapData (fisktag 1.7.10): estado fisktag por mundo
 *  (habilitado, chave de configuração, coordenadas do mapa, gamerules anteriores).
 *  NOTA (1.21.1): molde SHMapData do port — instância por Level em WeakHashMap (ambos
 *  os lados) em vez de WorldSavedData/MapStorage 1.7; persistência em disco (SavedData)
 *  adiada como no SHMapData. A chave de configuração fica em String até o lote de
 *  FiskTagConfig resolvida pela chave via registry (configRef/RegistryReference adiado).
 *  F9g: engine de partida religado fiel — campo maps, session (getSession/getActiveSession/
 *  setSession/update), envios MessageFTSession.Enable/MessageSetConfiguration,
 *  getMap/getRandomMap/getRandomGamemode, projectMap/removeMap e os blocos
 *  Maps/ProjectedMap/Session do NBT (Enabled/Configuration/MapCoords/PrevGameRules ja fieis).
 *  NOTA (1.21.1): markDirty (func_76185_a) omitido — o molde nao e SavedData; o recalculo de
 *  tracking em setEnabled segue adiado. F9h: updateScoreboard (CommonEventHandlerFT) religado. */
public class FTMapData {
   public final Map<String, FTMap> maps = Collections.synchronizedMap(new HashMap<>());
   private String configKey;
   private final Map<String, Boolean> prevGameRules = new HashMap<>();
   private FiskTagSession session;
   private FTMap projectedMap;
   public BlockPos mapCoords = BlockPos.ZERO;
   private boolean enabled;
   private Level world;

   // NOTA (1.21.1): armazenamento por mundo (molde SHMapData) em vez de WorldSavedData/MapStorage
   private static final Map<Level, FTMapData> INSTANCES = new WeakHashMap<>();

   public FTMapData() {
   }

   public static FTMapData get(Level world) {
      FTMapData instance = INSTANCES.computeIfAbsent(world, w -> new FTMapData());
      instance.world = world;
      return instance;
   }

   // fiel: config() original — resolucao pela chave (configRef adiado com a sessao)
   public java.util.Optional<com.fiskmods.fisktag.common.configuration.FiskTagConfig> config() {
      return this.configKey != null
         ? java.util.Optional.ofNullable(com.fiskmods.fisktag.common.configuration.FiskTagConfigRegistry.get(this.configKey))
         : java.util.Optional.empty();
   }

   public void update() {
      if (this.session != null) {
         this.session.update(this.world);
      }
   }

   public void onUnload() {
      // NOTA (1.21.1): configRef.markTransient adiado com o lote de FiskTagConfig
   }

   public void readFromNBT(CompoundTag nbt) {
      this.enabled = nbt.getBoolean("Enabled");
      if (nbt.contains("Maps", Tag.TAG_LIST)) {
         ListTag list = nbt.getList("Maps", Tag.TAG_COMPOUND);

         for (int i = 0; i < list.size(); i++) {
            FTMap map = new FTMap(list.getCompound(i));
            if (map.identifier != null && !map.identifier.isBlank()) {
               this.maps.put(map.identifier, map);
            }
         }

         this.projectedMap = this.maps.get(nbt.getString("ProjectedMap"));
      }

      if (nbt.contains("Configuration", Tag.TAG_STRING)) {
         this.configKey = nbt.getString("Configuration");
      }

      if (nbt.contains("MapCoords", Tag.TAG_COMPOUND)) {
         CompoundTag tag = nbt.getCompound("MapCoords");
         this.mapCoords = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
      }

      if (nbt.contains("PrevGameRules", Tag.TAG_COMPOUND)) {
         CompoundTag tag = nbt.getCompound("PrevGameRules");
         tag.getAllKeys().forEach(t -> this.prevGameRules.put(t, tag.getBoolean(t)));
      }

      if (nbt.contains("Session", Tag.TAG_COMPOUND)) {
         this.setSession(new FiskTagSession(this, nbt.getCompound("Session")));
      }
   }

   public void writeToNBT(CompoundTag nbt) {
      nbt.putBoolean("Enabled", this.enabled);
      synchronized (this.maps) {
         if (!this.maps.isEmpty()) {
            ListTag list = new ListTag();

            for (Map.Entry<String, FTMap> e : this.maps.entrySet()) {
               list.add(e.getValue().writeToNBT(new CompoundTag()));
            }

            nbt.put("Maps", list);
         }
      }

      if (this.projectedMap != null) {
         nbt.putString("ProjectedMap", this.projectedMap.identifier);
      }

      if (this.configKey != null) {
         nbt.putString("Configuration", this.configKey);
      }

      CompoundTag tag = new CompoundTag();
      tag.putInt("x", this.mapCoords.getX());
      tag.putInt("y", this.mapCoords.getY());
      tag.putInt("z", this.mapCoords.getZ());
      nbt.put("MapCoords", tag);

      if (!this.prevGameRules.isEmpty()) {
         CompoundTag rulesTag = new CompoundTag();
         this.prevGameRules.forEach((k, v) -> rulesTag.putBoolean(k, v));
         nbt.put("PrevGameRules", rulesTag);
      }

      if (this.session != null) {
         nbt.put("Session", this.session.writeToNBT(new CompoundTag()));
      }
   }

   private void storeGameRule(GameRules gr, GameRules.Key<GameRules.BooleanValue> rule, String name, boolean value) {
      this.prevGameRules.put(name, gr.getBoolean(rule));
      gr.getRule(rule).set(value, ((ServerLevel) this.world).getServer());
   }

   private void restoreGameRule(GameRules gr, GameRules.Key<GameRules.BooleanValue> rule, String name) {
      if (this.prevGameRules.containsKey(name)) {
         gr.getRule(rule).set(this.prevGameRules.get(name), ((ServerLevel) this.world).getServer());
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isActive() {
      // NOTA (1.21.1): id de dimensão 0 da 1.7 (provider) vira o overworld moderno
      return this.enabled && this.world != null && this.world.dimension() == Level.OVERWORLD;
   }

   public void setEnabled(boolean flag) {
      if (!this.world.isClientSide()) {
         if (this.enabled != flag) {
            GameRules gr = this.world.getGameRules();
            if (this.enabled) {
               this.restoreGameRule(gr, GameRules.RULE_DOFIRETICK, "doFireTick");
               this.restoreGameRule(gr, GameRules.RULE_MOBGRIEFING, "mobGriefing");
               this.restoreGameRule(gr, GameRules.RULE_KEEPINVENTORY, "keepInventory");
               this.restoreGameRule(gr, GameRules.RULE_DOMOBSPAWNING, "doMobSpawning");
               this.restoreGameRule(gr, GameRules.RULE_DOMOBLOOT, "doMobLoot");
               this.restoreGameRule(gr, GameRules.RULE_DOBLOCKDROPS, "doTileDrops");
               this.restoreGameRule(gr, GameRules.RULE_DAYLIGHT, "doDaylightCycle");
            } else {
               this.storeGameRule(gr, GameRules.RULE_DOFIRETICK, "doFireTick", false);
               this.storeGameRule(gr, GameRules.RULE_MOBGRIEFING, "mobGriefing", false);
               this.storeGameRule(gr, GameRules.RULE_KEEPINVENTORY, "keepInventory", true);
               this.storeGameRule(gr, GameRules.RULE_DOMOBSPAWNING, "doMobSpawning", false);
               this.storeGameRule(gr, GameRules.RULE_DOMOBLOOT, "doMobLoot", false);
               this.storeGameRule(gr, GameRules.RULE_DOBLOCKDROPS, "doTileDrops", false);
               this.storeGameRule(gr, GameRules.RULE_DAYLIGHT, "doDaylightCycle", false);
            }

            FTNetworkManager.wrapper.sendToAll(new MessageFTSession.Enable(flag));
         }

         if (flag) {
            CommonEventHandlerFT.updateScoreboard(this.world);
         }
      }

      this.enabled = flag;
      // NOTA (1.21.1): markDirty (sem SavedData) e recalc de tracking (EntityTracker) adiados com o engine de partida
   }

   public FiskTagConfig getConfig() {
      return this.config().orElse(null);
   }

   public String getConfigKey() {
      return this.configKey;
   }

   public void setConfig(String key) {
      if (!Objects.equals(this.configKey, key)) {
         this.configKey = key;
         if (!this.world.isClientSide()) {
            FTNetworkManager.wrapper.sendToAll(new MessageSetConfiguration(key));
         }
      }
   }

   public void setConfig(FiskTagConfig config) {
      this.setConfig(config.getName());
   }

   public FTMap getMap(FiskTagConfig config, String key) {
      FiskTagConfig.MapRepository repo = config.getMaps().get(key);
      return repo != null ? this.maps.get(repo.globalId) : null;
   }

   public FTMap getRandomMap(Gamemode gamemode, Random rand) {
      synchronized (this.maps) {
         FiskTagConfig config = this.getConfig();
         return config == null
            ? Iterables.get(this.maps.values(), rand.nextInt(this.maps.size()))
            : FiskMath.getWeighted(
               rand, gamemode.isTeamBased() ? config.getMaps(this) : config.getMaps(this, t -> !t.getSpawns(SpawnTeam.NEUTRAL).isEmpty()), config::getMapWeight
            );
      }
   }

   public Gamemode getRandomGamemode(Random rand, int players) {
      FiskTagConfig config = this.getConfig();
      return config == null
         ? Iterables.get(Gamemode.REGISTRY.values(), rand.nextInt(Gamemode.REGISTRY.size()))
         : FiskMath.getWeighted(rand, config.getGamemodes().stream().filter(t -> t.gamemode.getMinPlayerCount() <= players).collect(Collectors.toList()), t -> t.weight)
            .gamemode;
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
         }

         return true;
      } else {
         FTMap map = this.maps.get(id);
         if (map != null) {
            this.projectMap(null);
            ThrottledSchematicExecutor.create().execute(map.getSchematic().agent(this.world, this.mapCoords).centered(), SchematicOperation.PROJECT);
            this.projectedMap = map;
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean removeMap(String id) {
      return this.maps.remove(id) != null;
   }

   public FiskTagSession getSession() {
      return this.session;
   }

   public FiskTagSession getActiveSession() {
      return this.enabled && this.world != null && this.world.dimension() == Level.OVERWORLD ? this.session : null;
   }

   public void setSession(FiskTagSession session) {
      this.session = session;
   }
}
