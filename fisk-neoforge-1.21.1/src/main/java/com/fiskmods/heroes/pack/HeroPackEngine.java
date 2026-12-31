package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.pack.exception.HeroPackVersionException;
import com.fiskmods.heroes.pack.exception.HeroPackMarketplaceException;

import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.common.Navigator;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.network.MessageHeroPacks;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import java.io.IOException;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.ChatFormatting;
import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;

/**
 * Port fiel de HeroPackEngine (1.7.10): engine de heropacks (init/reload/sons/sync/avisos) — lógica original integral.
 * Rede F7: onPlayerTick portado fiel (inertes ate os payloads alimentarem receive());
 * onServerConnectionFromClient adiado (sem evento equivalente no 1.21.1; sync via payloads F7);
 * onGuiOpen adiado (telas do marketplace ausentes, lote GUI); recursos do cliente
 * (JSHeroesResources.doClientSync/syncResources) stubs da fase 4-cliente.
 */
public enum HeroPackEngine {
   INSTANCE;

   public static final Logger LOGGER = LogUtils.getLogger();
   public static final String HEROPACKS_DIR = "fiskheroes/";
   private AbstractHeroPackSerializer lastPackData;
   IAssetSnooper packResources;
   private Map<String, SoundRepository> loadedSoundDomains = new HashMap<>();
   SoundIndexMap soundIndexMap;
   public boolean lastWorldIsServer;
   HeroPackEngine.ResourceReloadScope requiresResourceReload;
   private final List<HeroPackEngine.ReloadWarning> warnings = new ArrayList<>();
   private final Navigator navigator = new Navigator();
   private final List<HeroPackMarketplaceException.MissingInfo> missingMarketplacePacks = new ArrayList<>();
   private HeroPackInfo defaultPack;
   private File packDir;
   public String currentDomain;
   private final Object soundLock = new Object();
   private final Object SYNC_LOCK = new Object();
   private final List<UUID> syncing = new ArrayList<>();
   private List<ByteBuf> receivedSlices = new ArrayList<>();
   private boolean receivedAll;

   HeroPackEngine() {
   }

   public static String getCurrentDomain() {
      return INSTANCE.currentDomain != null ? INSTANCE.currentDomain : "fiskheroes";
   }

   public HeroPackInfo getDefaultPack() {
      return this.defaultPack;
   }

   public File getPackDir() {
      return this.packDir;
   }

   // fiel: init(side, server) — distribuição original FML → boolean; cliente na fase 4
   public void init(boolean isClient, File serverDir) {
      this.lastPackData = null;
      this.packResources = null;
      if (!isClient) {
         this.lastPackData = new HeroPackSerializer();
      } else {
         this.packResources = new HeroPackSnooper();
         this.lastPackData = (HeroPackSnooper)this.packResources;
      }

      try {
         if (isClient) {
            ClientEventHandler.INSTANCE.clearMessages();
         }

         HeroPackLoader.INSTANCE.reload(this.packDir = new File("fiskheroes/"), false, this.lastPackData);
         if (isClient) {
            this.indexSounds(false);
            if (!this.warnings.isEmpty()) {
               Component line1 = Component.translatable("commands.fiskheroes.reload.error.startup", this.warnings.size());
               Component line2 = Component.translatable("commands.fiskheroes.reload.error.debug");
               ClientEventHandler.INSTANCE.addMessage(line1);
               ClientEventHandler.INSTANCE.addMessage(line2);
            }
         }
      } catch (HeroPackVersionException e) {
         e.printStackTrace();
      } catch (HeroPackException e) {
         throw new RuntimeException(e);
      }
   }

   public int reloadClient(HeroPackEngine.ResourceReloadScope scope, boolean flushSoundCache) throws HeroPackException {
      this.packResources = new HeroPackSnooper();
      this.lastPackData = (HeroPackSnooper)this.packResources;
      this.warnings.clear();
      this.navigator.reset();
      ClientEventHandler.INSTANCE.clearMessages();
      int count = HeroPackLoader.INSTANCE.reload(this.packDir, false, this.lastPackData);
      Thread t = new Thread(() -> {
         this.indexSounds(flushSoundCache);
         INSTANCE.reloadResources(scope);
      }, "HeroPack Sound Indexer");
      t.setDaemon(true);
      t.start();
      return count;
   }

   public int reloadServer(HeroPackEngine.ResourceReloadScope scope, boolean flushSoundCache, File serverDir) throws HeroPackException {
      this.packResources = null;
      this.lastPackData = new HeroPackSerializer();
      this.warnings.clear();
      this.navigator.reset();
      this.missingMarketplacePacks.clear();
      int count = HeroPackLoader.INSTANCE.reload(new File(serverDir, "fiskheroes/"), true, this.lastPackData);
      if (this.lastPackData instanceof HeroPackSerializer) {
         MessageHeroPacks.sync((HeroPackSerializer)this.lastPackData, scope, flushSoundCache, t -> {
         });
      } else if (scope != null) {
         MessageHeroPacks.sync(null, scope, flushSoundCache, t -> {
         });
      }

      return count;
   }

   public void reloadResources(HeroPackEngine.ResourceReloadScope scope) {
      synchronized (this.soundLock) {
         LOGGER.info("Triggered HeroPack client resource reload: {}", scope);
         this.requiresResourceReload = scope;
      }
   }

   public void injectSounds(Map<String, PackSounds> sounds) {
      Map<String, SoundRepository> map = new HashMap<>();

      for (Entry<String, PackSounds> e : sounds.entrySet()) {
         if (e.getValue().repository != null) {
            map.put(e.getKey(), e.getValue().repository);
         }
      }

      this.loadedSoundDomains = map;
   }

   private void indexSounds(boolean flushCache) {
      try {
         synchronized (this.soundLock) {
            LOGGER.info("Attempting to download pack sounds...");
            if (flushCache) {
               LOGGER.info("Flushing heropack sound cache");
            }

            this.soundIndexMap = SoundIndexMap.downloadAndIndex(this.loadedSoundDomains, flushCache);
            LOGGER.info("Finished downloading pack sounds");
         }
      } catch (Exception e) {
         Component message = Component.translatable("commands.fiskheroes.reload.error.sounds");
         ClientEventHandler.INSTANCE.addMessage(message);
         LOGGER.error("Unable to index sounds:");
         e.printStackTrace();
      }
   }

   public boolean isSyncing(Entity entity) {
      return this.syncing.contains(entity.getUUID());
   }

   public void finishSyncing(Entity entity) {
      this.syncing.remove(entity.getUUID());
   }

   public void receive(ByteBuf slice, boolean done) {
      this.receivedSlices.add(slice);
      this.receivedAll = done;
   }

   // fiel: onPlayerTick original — aplica o sync de heropacks recebido (thread "Client HeroPack reloader")
   // NOTA (1.21.1): PlayerTickEvent.Post (END) no lugar do evento 1.7 sem fase; a tela de reload
   // (openReloadScreen) e o envio FinishSync sao stubs inertes ate GUI/F7 entrarem.
   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent.Post event) {
      if (event.getEntity().level().isClientSide() && this.receivedAll) {
         if (!this.receivedSlices.isEmpty()) {
            ByteBuf buf = ByteBufSlicer.merge(this.receivedSlices);
            int i = buf.readByte() & 255;
            HeroPackEngine.ResourceReloadScope scope = i == 0 ? null : HeroPackEngine.ResourceReloadScope.values()[(i & 3) - 1];
            boolean flushSoundCache = (i & 4) == 4;
            boolean fromServer = buf.readBoolean();
            if (scope != null || fromServer || JSHeroesResources.doClientSync()) {
               if (fromServer) {
                  HeroPackSerializer serializer = new HeroPackSerializer();
                  Runnable runnable = FiskHeroes.proxy.openReloadScreen();

                  try {
                     serializer.fromBytes(buf.slice());
                  } catch (IOException e) {
                     e.printStackTrace();
                  }

                  INSTANCE.lastWorldIsServer = true;
                  Thread t = new Thread(() -> {
                     boolean flag = true;

                     try {
                        ClientEventHandler.INSTANCE.clearMessages();
                        if (HeroPackLoader.INSTANCE.reloadFrom(serializer) > 0) {
                           this.indexSounds(flushSoundCache);
                           if (scope != null) {
                              JSHeroesResources.syncResources(serializer, scope);
                              flag = false;
                           }
                        }

                        SHNetworkManager.wrapper.sendToServer(new MessageHeroPacks.FinishSync());
                     } catch (Exception e) {
                        Component message = Component.translatable("commands.fiskheroes.reload.error.client").withStyle(ChatFormatting.RED);
                        ClientEventHandler.INSTANCE.addMessage(message);
                        LOGGER.error("Client HeroPack reloading failed:");
                        e.printStackTrace();
                     } finally {
                        if (flag) {
                           runnable.run();
                        }
                     }
                  }, "Client HeroPack reloader");
                  t.setDaemon(true);
                  t.start();
               } else if (scope != null) {
                  Thread t = new Thread(() -> {
                     this.indexSounds(flushSoundCache);
                     INSTANCE.reloadResources(scope);
                  }, "Client HeroPack reloader");
                  t.setDaemon(true);
                  t.start();
               }
            }

            this.receivedSlices.clear();
         }

         this.receivedAll = false;
      }
   }

   public static HeroPackEngine.ReloadWarning warn(String message, Object... args) {
      HeroPackEngine.ReloadWarning w = new HeroPackEngine.ReloadWarning(String.format(message.replace("{}", "%s"), args), "???");
      LOGGER.warn(message, args);
      INSTANCE.warnings.add(w);
      return w;
   }

   public static HeroPackEngine.ReloadWarning warnWithPath2(String path, String message, Object... args) {
      String s = message;
      if (path != null && !path.isEmpty()) {
         s = s + " (" + path + ")";
      }

      HeroPackEngine.ReloadWarning w = new HeroPackEngine.ReloadWarning(String.format(message.replace("{}", "%s"), args), path);
      LOGGER.warn(s, args);
      INSTANCE.warnings.add(w);
      return w;
   }

   public static HeroPackEngine.ReloadWarning warnWithPath(String message, Object... args) {
      return warnWithPath2(getNavigator().path(), message, args);
   }

   public static void logWarnings(Consumer<Component> logger, boolean debug, boolean shortWarning) {
      if (debug) {
         for (HeroPackEngine.ReloadWarning w : getWarnings()) {
            String[] astring = w.path.split(" > ");
            String s = "";

            for (int i = 0; i < astring.length; i++) {
               s = s + "\n" + (i == 0 ? astring[0] : "  ".repeat(Math.max(0, i)) + "▂" + astring[i]);
            }

            s = "In:" + s;
            if (w.details != null) {
               s = s + "\n\n" + w.details;
            }

            Component message = Component.literal(w.message);
            logger.accept(message);
         }
      } else {
         Component message = Component.translatable("commands.fiskheroes.reload.error.debug" + (shortWarning ? ".short" : ""));
         logger.accept(message);
      }
   }

   public static Navigator getNavigator() {
      return INSTANCE.navigator;
   }

   public static List<HeroPackEngine.ReloadWarning> getWarnings() {
      return INSTANCE.warnings;
   }

   public static List<HeroPackMarketplaceException.MissingInfo> getMissingMarketplacePacks() {
      return INSTANCE.missingMarketplacePacks;
   }

   public static class ReloadWarning {
      public final String message;
      public final String path;
      String details;

      public ReloadWarning(String message, String path) {
         this.message = message;
         this.path = path;
      }

      public void setDetails(String s) {
         this.details = s;
      }

      public void setDetails(String s, Object... args) {
         this.setDetails(String.format(s, args));
      }
   }

   public enum ResourceReloadScope {
      RESOURCES(true, false),
      SOUNDS(false, true),
      ALL(true, true);

      public final boolean resources;
      public final boolean sounds;

      ResourceReloadScope(boolean resources, boolean sounds) {
         this.resources = resources;
         this.sounds = sounds;
      }

      public static HeroPackEngine.ResourceReloadScope get(boolean resources, boolean sounds) {
         return resources && sounds ? ALL : (resources ? RESOURCES : (sounds ? SOUNDS : null));
      }
   }
}
