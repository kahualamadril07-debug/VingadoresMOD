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
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.StringUtils;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;

public class FTMapData extends WorldSavedData {
   public final Map<String, FTMap> maps = Collections.synchronizedMap(new HashMap<>());
   private final RegistryReference<FiskTagConfig> configRef = RegistryReference.of(FiskTagConfigRegistry::get);
   private final Map<String, Boolean> prevGameRules = new HashMap<>();
   private FiskTagSession session;
   private FTMap projectedMap;
   public ChunkCoordinates mapCoords = new ChunkCoordinates();
   private boolean enabled;
   private World world;

   public FTMapData(String s) {
      super(s);
   }

   public static FTMapData get(World world) {
      MapStorage storage = world.field_72988_C;
      FTMapData instance = (FTMapData)storage.func_75742_a(FTMapData.class, "fisktag");
      if (instance == null) {
         instance = new FTMapData("fisktag");
         instance.func_76185_a();
         storage.func_75745_a("fisktag", instance);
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

   public void func_76184_a(NBTTagCompound nbt) {
      this.enabled = nbt.func_74767_n("Enabled");
      if (nbt.func_150297_b("Maps", 9)) {
         NBTTagList list = nbt.func_150295_c("Maps", 10);

         for (int i = 0; i < list.func_74745_c(); i++) {
            FTMap map = new FTMap(list.func_150305_b(i));
            if (!StringUtils.func_151246_b(map.identifier)) {
               this.maps.put(map.identifier, map);
            }
         }

         this.projectedMap = this.maps.get(nbt.func_74779_i("ProjectedMap"));
      }

      if (nbt.func_150297_b("Configuration", 8)) {
         this.configRef.set(nbt.func_74779_i("Configuration"));
      }

      if (nbt.func_150297_b("MapCoords", 10)) {
         NBTTagCompound tag = nbt.func_74775_l("MapCoords");
         this.mapCoords = new ChunkCoordinates(tag.func_74762_e("x"), tag.func_74762_e("y"), tag.func_74762_e("z"));
      }

      if (nbt.func_150297_b("PrevGameRules", 10)) {
         NBTTagCompound tag = nbt.func_74775_l("PrevGameRules");
         tag.func_150296_c().forEach(t -> {
            Boolean var10000 = this.prevGameRules.put(t, tag.func_74767_n(t));
         });
      }

      if (nbt.func_150297_b("Session", 10)) {
         this.setSession(new FiskTagSession(this, nbt.func_74775_l("Session")));
      }
   }

   public void func_76187_b(NBTTagCompound nbt) {
      nbt.func_74757_a("Enabled", this.enabled);
      synchronized (this.maps) {
         if (!this.maps.isEmpty()) {
            NBTTagList list = new NBTTagList();

            for (Entry<String, FTMap> e : this.maps.entrySet()) {
               list.func_74742_a(e.getValue().writeToNBT(new NBTTagCompound()));
            }

            nbt.func_74782_a("Maps", list);
         }
      }

      if (!this.configRef.isEmpty()) {
         nbt.func_74778_a("Configuration", this.configRef.getKey());
      }

      if (this.projectedMap != null) {
         nbt.func_74778_a("ProjectedMap", this.projectedMap.identifier);
      }

      if (this.mapCoords != null) {
         NBTTagCompound tag = new NBTTagCompound();
         tag.func_74768_a("x", this.mapCoords.field_71574_a);
         tag.func_74768_a("y", this.mapCoords.field_71572_b);
         tag.func_74768_a("z", this.mapCoords.field_71573_c);
         nbt.func_74782_a("MapCoords", tag);
      }

      if (!this.prevGameRules.isEmpty()) {
         NBTTagCompound tag = new NBTTagCompound();
         this.prevGameRules.forEach(tag::func_74757_a);
         nbt.func_74782_a("PrevGameRules", tag);
      }

      if (this.session != null) {
         nbt.func_74782_a("Session", this.session.writeToNBT(new NBTTagCompound()));
      }
   }

   private void storeGameRule(GameRules gr, String rule, boolean value) {
      this.prevGameRules.put(rule, gr.func_82766_b(rule));
      gr.func_82764_b(rule, String.valueOf(value));
   }

   private void restoreGameRule(GameRules gr, String rule) {
      if (this.prevGameRules.containsKey(rule)) {
         gr.func_82764_b(rule, String.valueOf(this.prevGameRules.get(rule)));
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isActive() {
      return this.enabled && this.world != null && this.world.field_73011_w.field_76574_g == 0;
   }

   public void setEnabled(boolean flag) {
      boolean updateTracking = false;
      if (!this.world.field_72995_K) {
         if (this.enabled != flag) {
            GameRules gr = this.world.func_82736_K();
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
      this.func_76185_a();
      if (!FiskTag.DEVENV) {
         if (!this.world.field_72995_K && updateTracking && !FiskTag.DEVENV) {
            EntityTracker tracker = ((WorldServer)this.world).func_73039_n();

            for (EntityPlayer tracked : this.world.field_73010_i) {
               EntityTrackerEntry e = (EntityTrackerEntry)tracker.field_72794_c.func_76041_a(tracked.func_145782_y());
               if (e != null) {
                  e.field_73130_b = ASMHooks.getEntityTrackingRange(e.field_73130_b, tracked, e.field_73130_b);

                  for (EntityPlayerMP player : this.world.field_73010_i) {
                     if (player != e.field_73132_a) {
                        e.func_73117_b(player);
                     }
                  }
               }
            }

            tracker.func_72788_a();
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
         if (!this.world.field_72995_K) {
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
            this.func_76185_a();
         }

         return true;
      } else {
         FTMap map = this.maps.get(id);
         if (map != null) {
            this.projectMap(null);
            ThrottledSchematicExecutor.create().execute(map.getSchematic().agent(this.world, this.mapCoords).centered(), SchematicOperation.PROJECT);
            this.projectedMap = map;
            this.func_76185_a();
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean removeMap(String id) {
      if (this.maps.remove(id) != null) {
         this.func_76185_a();
         return true;
      } else {
         return false;
      }
   }

   public FiskTagSession getSession() {
      return this.session;
   }

   public FiskTagSession getActiveSession() {
      return this.enabled && this.world != null && this.world.field_73011_w.field_76574_g == 0 ? this.session : null;
   }

   public void setSession(FiskTagSession session) {
      this.session = session;
      this.func_76185_a();
   }
}
