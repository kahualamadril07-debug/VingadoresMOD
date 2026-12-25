package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.gui.marketplace.GuiMarketplacePackMissing;
import com.fiskmods.heroes.common.Navigator;
import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.common.network.MessageHeroPacks;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.pack.exception.HeroPackMarketplaceException;
import com.fiskmods.heroes.pack.exception.HeroPackVersionException;
import com.fiskmods.heroes.common.compat.ModList;
import com.fiskmods.heroes.common.compat.ModContainer;
import com.fiskmods.heroes.common.compat.EventPriority;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.PlayerTickEvent;
import com.fiskmods.heroes.common.network.FMLNetworkEvent.ServerConnectionFromClientEvent;
import com.fiskmods.heroes.common.network.handshake.NetworkDispatcher;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import com.fiskmods.heroes.client.compat.GuiScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.Action;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.MinecraftServer;
import com.fiskmods.heroes.common.compat.ChatComponentText;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import com.fiskmods.heroes.client.compat.event.GuiOpenEvent;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public enum HeroPackEngine {
   INSTANCE;

   public static final Logger LOGGER = LogManager.getLogger("HeroPackEngine");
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
   @SideOnly(Side.CLIENT)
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

   public void init(Side side, MinecraftServer server) {
      this.lastPackData = null;
      this.packResources = null;
      if (side.isServer()) {
         if (!server.isDedicatedServer()) {
            return;
         }

         this.lastPackData = new HeroPackSerializer();
      } else if (side.isClient()) {
         this.packResources = new HeroPackSnooper();
         this.lastPackData = (HeroPackSnooper)this.packResources;
      }

      try {
         if (side.isClient()) {
            ClientEventHandler.INSTANCE.clearMessages();
         }

         HeroPackLoader.INSTANCE.reload(this.packDir = new File("fiskheroes/"), false, this.lastPackData);
         if (side.isClient()) {
            this.indexSounds(false);
            if (!this.warnings.isEmpty()) {
               IChatComponent line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error.startup", new Object[]{this.warnings.size()});
               IChatComponent line2 = new ChatComponentTranslation("commands.fiskheroes.reload.error.debug", new Object[0]);
               line2.getChatStyle().setColor(EnumChatFormatting.YELLOW);
               ClientEventHandler.INSTANCE.addMessage(line1);
               ClientEventHandler.INSTANCE.addMessage(line2);
            }

            ModContainer container = (ModContainer)Loader.instance().getIndexedModList().get("fiskheroes");
            if (container != null) {
               this.defaultPack = new HeroPackInfo(container.getSource(), true);

               try {
                  this.defaultPack.discover(new ReloadContainer());
               } catch (Exception e) {
                  LOGGER.warn("Failed to load default heropack!", e);
               }
            }
         }
      } catch (HeroPackVersionException e) {
         if (side.isClient()) {
            e.logError(ClientEventHandler.INSTANCE::addMessage);
         }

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

   public int reloadServer(HeroPackEngine.ResourceReloadScope scope, boolean flushSoundCache) throws HeroPackException {
      this.packResources = null;
      if (MinecraftServer.getServer().isDedicatedServer()) {
         this.lastPackData = new HeroPackSerializer();
      } else {
         this.packResources = new HeroPackSnooper();
         this.lastPackData = (HeroPackSnooper)this.packResources;
      }

      this.warnings.clear();
      this.navigator.reset();
      this.missingMarketplacePacks.clear();
      int count = HeroPackLoader.INSTANCE.reload(MinecraftServer.getServer().getFile("fiskheroes/"), true, this.lastPackData);
      if (this.lastPackData instanceof HeroPackSerializer) {
         MessageHeroPacks.sync((HeroPackSerializer)this.lastPackData, scope, flushSoundCache, SHNetworkManager.wrapper::sendToAll);
      } else if (scope != null) {
         MessageHeroPacks.sync(null, scope, flushSoundCache, SHNetworkManager.wrapper::sendToAll);
      }

      return count;
   }

   public void reloadResources(HeroPackEngine.ResourceReloadScope scope) {
      synchronized (this.soundLock) {
         LOGGER.info("Triggered HeroPack client resource reload: {}", new Object[]{scope});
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
         IChatComponent message = new ChatComponentTranslation("commands.fiskheroes.reload.error.sounds", new Object[0]);
         message.getChatStyle().setColor(EnumChatFormatting.RED);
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

   @SubscribeEvent
   public void onServerConnectionFromClient(ServerConnectionFromClientEvent event) {
      if (this.lastPackData instanceof HeroPackSerializer) {
         this.syncing.add(((ServerGamePacketListenerImpl)event.handler).playerEntity.getUUID());
         NetworkDispatcher dispatcher = NetworkDispatcher.get(event.manager);
         MessageHeroPacks.sync(
            (HeroPackSerializer)this.lastPackData, HeroPackEngine.ResourceReloadScope.ALL, false, t -> SHNetworkManager.wrapper.sendTo(t, dispatcher)
         );
      } else if (this.lastWorldIsServer) {
         LOGGER.info("Reloading singleplayer HeroPacks...");
         this.lastWorldIsServer = false;
         this.init(Side.CLIENT, null);
         this.reloadResources(HeroPackEngine.ResourceReloadScope.ALL);
      }
   }

   public void receive(ByteBuf slice, boolean done) {
      this.receivedSlices.add(slice);
      this.receivedAll = done;
   }

   @SubscribeEvent
   @SideOnly(Side.CLIENT)
   public void onPlayerTick(PlayerTickEvent event) {
      if (event.player.level.isClientSide && this.receivedAll) {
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
                        IChatComponent message = new ChatComponentTranslation("commands.fiskheroes.reload.error.client", new Object[0]);
                        message.getChatStyle().setColor(EnumChatFormatting.RED);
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

   @SideOnly(Side.CLIENT)
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onGuiOpen(GuiOpenEvent event) {
      if (!this.missingMarketplacePacks.isEmpty() && event.gui instanceof GuiMainMenu) {
         event.gui = new GuiMarketplacePackMissing(event.gui, new ArrayList<>(this.missingMarketplacePacks));
         this.missingMarketplacePacks.clear();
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
      if (!path.isEmpty()) {
         s = s + " (" + path + ")";
      }

      HeroPackEngine.ReloadWarning w = new HeroPackEngine.ReloadWarning(String.format(message.replace("{}", "%s"), args), path);
      LOGGER.warn(s, args);
      INSTANCE.warnings.add(w);
      return w;
   }

   public static HeroPackEngine.ReloadWarning warnWithPath(String message, Object... args) {
      return warnWithPath2(getNavigation().path(), message, args);
   }

   public static void logWarnings(Consumer<IChatComponent> logger, boolean debug, boolean shortWarning) {
      if (debug) {
         for (HeroPackEngine.ReloadWarning w : getWarnings()) {
            String[] astring = w.path.split(" > ");
            String s = "";

            for (int i = 0; i < astring.length; i++) {
               s = s
                  + "\n"
                  + (i == 0 ? astring[0] : StringUtil.repeat(' ', i * 2 - 2) + EnumChatFormatting.YELLOW + "\ufe42" + EnumChatFormatting.RESET + astring[i]);
            }

            s = "In:" + s;
            if (w.details != null) {
               s = s + "\n\n" + w.details;
            }

            IChatComponent hoverText = new ChatComponentText(s);
            IChatComponent message = new ChatComponentText(w.message);
            hoverText.getChatStyle().setColor(EnumChatFormatting.UNDERLINE);
            message.getChatStyle().setChatHoverEvent(new HoverEvent(Action.SHOW_TEXT, hoverText));
            message.getChatStyle().setColor(EnumChatFormatting.RED);
            logger.accept(message);
         }
      } else {
         IChatComponent message = new ChatComponentTranslation("commands.fiskheroes.reload.error.debug" + (shortWarning ? ".short" : ""), new Object[0]);
         message.getChatStyle().setColor(EnumChatFormatting.YELLOW);
         logger.accept(message);
      }
   }

   public static Navigator getNavigation() {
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
      private String details;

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
