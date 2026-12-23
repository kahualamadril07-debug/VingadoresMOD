package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.gui.GuiScreenReloading;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.language.IResourcePack;
import net.minecraft.server.packs.resources.language.ResourcePackRepository;
import net.minecraft.server.packs.resources.language.SimpleReloadableResourceManager;
import net.minecraft.server.packs.resources.language.ResourcePackRepository.Entry;
import com.fiskmods.heroes.common.compat.ChatComponentText;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public enum JSHeroesResources {
   INSTANCE;

   private static Minecraft mc = Minecraft.getMinecraft();
   private static int lastWorld;
   private Map<String, Set<String>> warnings = new HashMap<>();
   private boolean releaseWarnings;

   JSHeroesResources() {
   }

   public static boolean doClientSync() {
      int world = mc.theWorld.hashCode();
      if (lastWorld != world) {
         lastWorld = world;
         return true;
      } else {
         return false;
      }
   }

   public static void syncResources(HeroPackSerializer serializer, HeroPackEngine.ResourceReloadScope scope) {
      if (HeroPackEngine.INSTANCE.requiresResourceReload != scope) {
         HeroPackEngine.INSTANCE.packResources = serializer;
         HeroPackEngine.INSTANCE.reloadResources(scope);
      }
   }

   private void reload(List<IResourcePack> packs, HeroPackEngine.ResourceReloadScope scope) {
      SimpleReloadableResourceManager manager = (SimpleReloadableResourceManager)mc.getResourceManager();
      ProgressBar bar = ProgressManager.push("Loading Resources", packs.size() + 1, true);
      Iterator<IResourcePack> iter = packs.iterator();
      this.warnings.clear();
      SHReflection.clearResources(manager);

      IResourcePack pack;
      while (iter.hasNext() && (pack = iter.next()) != null) {
         bar.step(pack.getPackName());
         manager.reloadResourcePack(pack);
      }

      bar.step("Reloading listeners");
      if (scope.resources) {
         SHResourceHandler.INSTANCE.onResourceManagerReload(manager, true);
      }

      if (scope.sounds) {
         mc.getSoundHandler().onResourceManagerReload(manager);
      }

      ProgressManager.pop(bar);
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         if (HeroPackEngine.INSTANCE.requiresResourceReload != null) {
            ResourcePackRepository repo = mc.getResourcePackRepository();
            List defPacks = SHReflection.defaultResourcePacksField.get(mc);
            Iterator<Entry> iter = repo.getRepositoryEntries().iterator();
            List<IResourcePack> packs = new ArrayList<>(defPacks);

            while (iter.hasNext()) {
               IResourcePack pack = iter.next().getResourcePack();
               packs.add(pack);
            }

            if (repo.getResourcePackInstance() != null) {
               packs.add(repo.getResourcePackInstance());
            }

            try {
               this.reload(packs, HeroPackEngine.INSTANCE.requiresResourceReload);
            } catch (RuntimeException e) {
               HeroPackEngine.LOGGER.info("Caught error stitching, removing all assigned resourcepacks", e);
               packs.clear();
               packs.addAll(defPacks);
               repo.func_148527_a(Collections.emptyList());
               this.reload(packs, HeroPackEngine.INSTANCE.requiresResourceReload);
               mc.gameSettings.resourcePacks.clear();
               mc.gameSettings.saveOptions();
            }

            HeroPackEngine.INSTANCE.requiresResourceReload = null;
            if (mc.currentScreen instanceof GuiScreenReloading) {
               ((GuiScreenReloading)mc.currentScreen).finish();
            }
         }

         if (this.releaseWarnings && mc.thePlayer != null) {
            for (java.util.Map.Entry<String, Set<String>> e : this.warnings.entrySet()) {
               IChatComponent message = new ChatComponentTranslation(
                  "commands.fiskheroes.reload.error.resources", new Object[]{e.getKey(), e.getValue().size()}
               );
               message.getChatStyle().setColor(EnumChatFormatting.DARK_RED);
               mc.thePlayer.addChatMessage(message);
               List<String> list = new ArrayList<>(e.getValue());
               list.sort(null);

               for (String s : list) {
                  IChatComponent var12 = new ChatComponentText(s);
                  var12.getChatStyle().setColor(EnumChatFormatting.RED);
                  mc.thePlayer.addChatMessage(var12);
               }
            }

            this.warnings.clear();
            this.releaseWarnings = false;
         }
      }
   }

   public static void warn(String domain, ResourceLocation location) {
      INSTANCE.warnings.computeIfAbsent(domain, k -> new HashSet<>()).add(location.toString());
   }

   public static void onFinishLoading() {
      INSTANCE.releaseWarnings = true;
   }
}
