package com.fiskmods.fisktag;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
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
 *  ADIADOS com NOTA (lote engine de partida/schematics): campo maps (FTMap) e
 *  projectMap/getMap/getRandomMap/getRandomGamemode/removeMap, campo session
 *  (FiskTagSession: getSession/getActiveSession/setSession/update), envios
 *  MessageFTSession.Enable/MessageSetConfiguration e o recálculo de tracking em
 *  setEnabled, updateScoreboard do CommonEventHandlerFT, e os blocos
 *  Maps/ProjectedMap/Session do NBT (Enabled/Configuration/MapCoords/PrevGameRules fiéis). */
public class FTMapData {
   // NOTA (1.21.1): campo maps (Map<String, FTMap>) adiado com o engine de partida/schematics
   private String configKey;
   private final Map<String, Boolean> prevGameRules = new HashMap<>();
   // NOTA (1.21.1): campos session (FiskTagSession) e projectedMap (FTMap) adiados com o engine de partida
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
      // NOTA (1.21.1): sessao (FiskTagSession) adiada com o engine de partida
   }

   public void onUnload() {
      // NOTA (1.21.1): configRef.markTransient adiado com o lote de FiskTagConfig
   }

   public void readFromNBT(CompoundTag nbt) {
      this.enabled = nbt.getBoolean("Enabled");
      // NOTA (1.21.1): bloco Maps/ProjectedMap (FTMap) adiado com o engine de partida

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

      // NOTA (1.21.1): bloco Session (FiskTagSession) adiado com o engine de partida
   }

   public void writeToNBT(CompoundTag nbt) {
      nbt.putBoolean("Enabled", this.enabled);
      // NOTA (1.21.1): bloco Maps/ProjectedMap (FTMap) adiado com o engine de partida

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

      // NOTA (1.21.1): bloco Session (FiskTagSession) adiado com o engine de partida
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

            // NOTA (1.21.1): envio de MessageFTSession.Enable (rede FT) adiado com o engine de partida
         }

         if (flag) {
            // NOTA (1.21.1): CommonEventHandlerFT.updateScoreboard adiado com o engine de partida
         }
      }

      this.enabled = flag;
      // NOTA (1.21.1): markDirty (sem SavedData) e recalc de tracking (EntityTracker) adiados com o engine de partida
   }

   // NOTA (1.21.1): config()/getConfig() (FiskTagConfig) adiados com o lote de configuração

   public String getConfigKey() {
      return this.configKey;
   }

   public void setConfig(String key) {
      if (!Objects.equals(this.configKey, key)) {
         this.configKey = key;
         // NOTA (1.21.1): envio de MessageSetConfiguration (rede FT) adiado com o engine de partida
      }
   }

   // NOTA (1.21.1): setConfig(FiskTagConfig), getMap/getRandomMap/getRandomGamemode, projectMap,
   // removeMap e getSession/getActiveSession/setSession adiados com o engine de partida/configuracao
}
