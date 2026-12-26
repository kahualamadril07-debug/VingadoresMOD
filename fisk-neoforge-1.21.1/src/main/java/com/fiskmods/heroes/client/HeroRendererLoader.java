// Port fiel do original 1.7.10 (Fase 6f/lote hero-render) - carrega os
// HeroRenderers de todos os herois (thread por heroi com timeout + fallback).
// NOTA (1.21.1): ProgressManager (1.7) nao existe — passos viram log debug;
// SHResourceHandler.currentDomain/logWarnings (resolucao por dominio de pack
// do 1.7) nao existem no handler do port — o JsonHeroRenderer.READER le do
// ResourceManager diretamente; engine JS (JSHeroRenderer/HeroRendererJS/
// MartianManhunter) ainda nao portada — caminho JS adiado p/ o lote da
// engine JS, ate la so o caminho JSON (fallback DEFAULT se o JSON falhar).
package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJson;
import com.fiskmods.heroes.client.render.hero.HeroRendererMartianManhunterJson;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackEngine;
import java.io.IOException;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

// O hook de reload do cliente (onResourceManagerReload do 1.7 disparava
// load+loadTextures) entra com o lote de reload: no NeoForge 1.21.1 o
// RegisterClientReloadListenersEvent nao expoe addListener (confirmado no
// CI F6f) — metodo real do evento a mapear antes de ligar. Ate la, load/
// loadTextures ficam prontos p/ o chamador do lote de reload.
public class HeroRendererLoader {

   public HeroRendererLoader() {
   }

   public static void load(ResourceManager manager) {
      HeroRenderer.REGISTRY.clear();
      HeroRenderer.DEFAULT.bakeModel();
      HeroPackEngine.LOGGER.debug("Loading Hero models: Default Model");

      for (HeroIteration iter : HeroIteration.getValues()) {
         ResourceLocation location = iter.getRegistryName();
         String name = iter.getName();
         Thread loader = new Thread(() -> loadHeroRenderer(manager, iter.getDomain(), name, location), "Hero Model Loader");
         loader.setDaemon(true);
         HeroPackEngine.LOGGER.debug("Loading Hero model: {}", name);
         loader.start();

         try {
            loader.join(SHClientConfig.heroRendererTimeout);
         } catch (InterruptedException ignored) {
         }

         if (loader.isAlive()) {
            HeroPackEngine.LOGGER.warn("Hero model loader thread '{}' took too long to respond - infinite loop?", location);
            loader.interrupt();
         }

         if (!HeroRenderer.REGISTRY.containsKey(name)) {
            HeroPackEngine.LOGGER.warn("Using fallback Hero model for {}", location);
            HeroRenderer.register(name, HeroRenderer.DEFAULT);
         }
      }
   }

   public static void loadTextures(ResourceManager manager) {
      for (Entry<String, HeroRenderer> e : HeroRenderer.REGISTRY.entrySet()) {
         HeroPackEngine.LOGGER.debug("Loading Hero textures: {}", e.getKey());

         try {
            e.getValue().loadTextures(manager);
         } catch (Exception e1) {
            HeroPackEngine.LOGGER.warn("Using fallback Hero model for {}", e.getKey());
            e.setValue(HeroRenderer.DEFAULT);
            e1.printStackTrace();
         }
      }
   }

   // NOTA (1.21.1): caminho JS PRIMEIRO do original adiado (engine JS nao
   // portada — JSHeroRenderer/HeroRendererJS/MartianManhunter); o fallback
   // JSON abaixo e o caminho fiel do original p/ heroes sem .js. O bake do
   // modelo (ctor inline no 1.7) e tardio via HeroRenderer.bakeModel().
   public static boolean loadHeroRenderer(ResourceManager manager, String domain, String name, ResourceLocation location) {
      try {
         JsonHeroRenderer json = JsonHeroRenderer.READER.read(manager, location);
         // fiel: variante Martian para os dois heróis Caçador de Marte (JS adiada — ver NOTA acima)
         HeroRenderer renderer = name.equals("fiskheroes:martian_manhunter") || name.equals("fiskheroes:martian_manhunter_comics")
            ? new HeroRendererMartianManhunterJson(domain, json)
            : new HeroRendererJson(domain, json);
         renderer.bakeModel();
         HeroRenderer.register(name, renderer);
         HeroPackEngine.LOGGER.debug("Using old hero model format for {}", location);
         return true;
      } catch (IOException e1) {
         e1.printStackTrace();
      }

      return false;
   }
}
