package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.client.render.hero.HeroRendererJson;
import com.fiskmods.heroes.client.render.hero.HeroRendererMartianManhunter;
import com.fiskmods.heroes.client.render.hero.HeroRendererMartianManhunterJson;
import com.fiskmods.heroes.client.render.hero.JSHeroRenderer;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Map.Entry;
import javax.script.ScriptException;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

public class HeroRendererLoader {
   public HeroRendererLoader() {
   }

   public static void load(IResourceManager manager) {
      HeroRenderer.REGISTRY.clear();
      ProgressBar bar = ProgressManager.push("Loading Hero models", HeroIteration.getKeys().size() + 1, true);
      bar.step("Default Model");
      UnmodifiableIterator var2 = HeroIteration.getValues().iterator();

      while (var2.hasNext()) {
         HeroIteration iter = (HeroIteration)var2.next();
         ResourceLocation location = iter.getRegistryName();
         String name = iter.getName();
         Thread loader = new Thread(() -> loadHeroRenderer(manager, iter.getDomain(), name, location), "Hero Model Loader");
         loader.setDaemon(true);
         bar.step(name);
         loader.start();

         try {
            loader.join(SHClientConfig.heroRendererTimeout);
         } catch (InterruptedException var8) {
         }

         if (loader.isAlive()) {
            HeroPackEngine.warn("Hero model loader thread '{}' took too long to respond - infinite loop?", location);
            loader.interrupt();
         }

         if (!HeroRenderer.REGISTRY.containsKey(name)) {
            HeroPackEngine.LOGGER.warn("Using fallback Hero model for {}", new Object[]{location});
            HeroRenderer.register(name, HeroRenderer.DEFAULT);
         }
      }

      ProgressManager.pop(bar);
   }

   public static void loadTextures(IResourceManager manager) {
      ProgressBar bar = ProgressManager.push("Loading Hero textures", HeroRenderer.REGISTRY.size(), true);

      for (Entry<String, HeroRenderer> e : HeroRenderer.REGISTRY.entrySet()) {
         SHResourceHandler.INSTANCE.currentDomain = e.getValue().domain;
         bar.step(e.getKey());

         try {
            e.getValue().loadTextures(manager);
         } catch (Exception e1) {
            HeroPackEngine.LOGGER.warn("Using fallback Hero model for {}", new Object[]{e.getKey()});
            e.setValue(HeroRenderer.DEFAULT);
            e1.printStackTrace();
         }
      }

      ProgressManager.pop(bar);
   }

   public static boolean loadHeroRenderer(IResourceManager manager, String domain, String name, ResourceLocation location) {
      SHResourceHandler.INSTANCE.currentDomain = domain;

      try {
         SHResourceHandler.INSTANCE.logWarnings = false;
         JSHeroRenderer js = JSHeroRenderer.READER.read(manager, location, name);
         SHResourceHandler.INSTANCE.logWarnings = true;
         if (!name.equals("fiskheroes:martian_manhunter") && !name.equals("fiskheroes:martian_manhunter_comics")) {
            HeroRenderer.register(name, new HeroRendererJS(domain, js));
         } else {
            HeroRenderer.register(name, new HeroRendererMartianManhunter(domain, js));
         }

         return true;
      } catch (FileNotFoundException e) {
         SHResourceHandler.INSTANCE.logWarnings = true;

         try {
            JsonHeroRenderer json = JsonHeroRenderer.READER.read(manager, location);
            if (!name.equals("fiskheroes:martian_manhunter") && !name.equals("fiskheroes:martian_manhunter_comics")) {
               HeroRenderer.register(name, new HeroRendererJson(domain, json));
            } else {
               HeroRenderer.register(name, new HeroRendererMartianManhunterJson(domain, json));
            }

            HeroPackEngine.LOGGER.debug("Using old hero model format for {}", new Object[]{location});
            return true;
         } catch (IOException e1) {
            e1.printStackTrace();
         }
      } catch (NoSuchMethodException | IOException | ScriptException e) {
         e.printStackTrace();
      }

      return false;
   }
}
