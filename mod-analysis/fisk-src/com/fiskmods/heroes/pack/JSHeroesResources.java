package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.gui.GuiScreenReloading;
import cpw.mods.fml.common.ProgressManager;
import cpw.mods.fml.common.ProgressManager.ProgressBar;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.client.resources.ResourcePackRepository.Entry;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public enum JSHeroesResources {
   INSTANCE;

   private static Minecraft mc = Minecraft.func_71410_x();
   private static int lastWorld;
   private Map<String, Set<String>> warnings = new HashMap<>();
   private boolean releaseWarnings;

   JSHeroesResources() {
   }

   public static boolean doClientSync() {
      int world = mc.field_71441_e.hashCode();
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
      SimpleReloadableResourceManager manager = (SimpleReloadableResourceManager)mc.func_110442_L();
      ProgressBar bar = ProgressManager.push("Loading Resources", packs.size() + 1, true);
      Iterator<IResourcePack> iter = packs.iterator();
      this.warnings.clear();
      SHReflection.clearResources(manager);

      IResourcePack pack;
      while (iter.hasNext() && (pack = iter.next()) != null) {
         bar.step(pack.func_130077_b());
         manager.func_110545_a(pack);
      }

      bar.step("Reloading listeners");
      if (scope.resources) {
         SHResourceHandler.INSTANCE.onResourceManagerReload(manager, true);
      }

      if (scope.sounds) {
         mc.func_147118_V().func_110549_a(manager);
      }

      ProgressManager.pop(bar);
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         if (HeroPackEngine.INSTANCE.requiresResourceReload != null) {
            ResourcePackRepository repo = mc.func_110438_M();
            List defPacks = SHReflection.defaultResourcePacksField.get(mc);
            Iterator<Entry> iter = repo.func_110613_c().iterator();
            List<IResourcePack> packs = new ArrayList<>(defPacks);

            while (iter.hasNext()) {
               IResourcePack pack = iter.next().func_110514_c();
               packs.add(pack);
            }

            if (repo.func_148530_e() != null) {
               packs.add(repo.func_148530_e());
            }

            try {
               this.reload(packs, HeroPackEngine.INSTANCE.requiresResourceReload);
            } catch (RuntimeException e) {
               HeroPackEngine.LOGGER.info("Caught error stitching, removing all assigned resourcepacks", e);
               packs.clear();
               packs.addAll(defPacks);
               repo.func_148527_a(Collections.emptyList());
               this.reload(packs, HeroPackEngine.INSTANCE.requiresResourceReload);
               mc.field_71474_y.field_151453_l.clear();
               mc.field_71474_y.func_74303_b();
            }

            HeroPackEngine.INSTANCE.requiresResourceReload = null;
            if (mc.field_71462_r instanceof GuiScreenReloading) {
               ((GuiScreenReloading)mc.field_71462_r).finish();
            }
         }

         if (this.releaseWarnings && mc.field_71439_g != null) {
            for (java.util.Map.Entry<String, Set<String>> e : this.warnings.entrySet()) {
               IChatComponent message = new ChatComponentTranslation(
                  "commands.fiskheroes.reload.error.resources", new Object[]{e.getKey(), e.getValue().size()}
               );
               message.func_150256_b().func_150238_a(EnumChatFormatting.DARK_RED);
               mc.field_71439_g.func_145747_a(message);
               List<String> list = new ArrayList<>(e.getValue());
               list.sort(null);

               for (String s : list) {
                  IChatComponent var12 = new ChatComponentText(s);
                  var12.func_150256_b().func_150238_a(EnumChatFormatting.RED);
                  mc.field_71439_g.func_145747_a(var12);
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
