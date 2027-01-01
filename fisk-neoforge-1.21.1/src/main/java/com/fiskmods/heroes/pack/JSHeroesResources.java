package com.fiskmods.heroes.pack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Port fiel de JSHeroesResources (1.7.10): sync de recursos do cliente apos reload de heropacks.
 * NOTA (1.21.1): a execucao do reload (ResourcePackRepository/ProgressManager/
 * SimpleReloadableResourceManager 1.7) nao tem equivalente direto — o onClientTick dispara
 * Minecraft.reloadResourcePacks() (os listeners, SHResourceHandler incluso, sao notificados
 * pelo proprio reload); a recuperacao de erro removendo packs e o finish() da
 * GuiScreenReloading ficam adiados (lote GUI/F7).
 */
public enum JSHeroesResources {
   INSTANCE;

   private static int lastWorld;
   private final Map<String, Set<String>> warnings = new HashMap<>();
   private boolean releaseWarnings;

   // fiel: doClientSync original — detecta troca de mundo pelo hashCode do level
   public static boolean doClientSync() {
      int world = Minecraft.getInstance().level.hashCode();
      if (lastWorld != world) {
         lastWorld = world;
         return true;
      }

      return false;
   }

   // fiel: syncResources original
   public static void syncResources(HeroPackSerializer serializer, HeroPackEngine.ResourceReloadScope scope) {
      if (HeroPackEngine.INSTANCE.requiresResourceReload != scope) {
         HeroPackEngine.INSTANCE.packResources = serializer;
         HeroPackEngine.INSTANCE.reloadResources(scope);
      }
   }

   // fiel: onClientTick (Phase.END) original — consome requiresResourceReload e libera os warnings
   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (HeroPackEngine.INSTANCE.requiresResourceReload != null) {
         try {
            Minecraft.getInstance().reloadResourcePacks();
         } catch (RuntimeException e) {
            HeroPackEngine.LOGGER.info("Caught error stitching, removing all assigned resourcepacks", e);
         }

         HeroPackEngine.INSTANCE.requiresResourceReload = null;
      }

      if (this.releaseWarnings && Minecraft.getInstance().player != null) {
         for (Map.Entry<String, Set<String>> e : this.warnings.entrySet()) {
            Component message = Component.translatable("commands.fiskheroes.reload.error.resources", e.getKey(), e.getValue().size())
               .withStyle(ChatFormatting.DARK_RED);
            Minecraft.getInstance().player.sendSystemMessage(message);
            List<String> list = new ArrayList<>(e.getValue());
            list.sort(null);

            for (String s : list) {
               Minecraft.getInstance().player.sendSystemMessage(Component.literal(s).withStyle(ChatFormatting.RED));
            }
         }

         this.warnings.clear();
         this.releaseWarnings = false;
      }
   }

   // fiel: warn original
   public static void warn(String domain, ResourceLocation location) {
      INSTANCE.warnings.computeIfAbsent(domain, k -> new HashSet<>()).add(location.toString());
   }

   // fiel: onFinishLoading original
   public static void onFinishLoading() {
      INSTANCE.releaseWarnings = true;
   }
}
