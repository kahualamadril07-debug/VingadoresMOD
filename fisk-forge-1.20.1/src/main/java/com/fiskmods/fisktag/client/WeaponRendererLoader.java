package com.fiskmods.fisktag.client;

import com.fiskmods.fisktag.client.render.weapon.JSWeaponRenderer;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.pack.HeroPackEngine;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map.Entry;
import javax.script.ScriptException;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

public class WeaponRendererLoader {
   public WeaponRendererLoader() {
   }

   public static void load(IResourceManager manager) {
      WeaponRenderer.REGISTRY.clear();
      ProgressBar bar = ProgressManager.push("Loading FiskTag Weapon models", FiskTagWeaponRegistry.size() + 1, true);
      bar.step("Default Model");

      for (FiskTagWeapon weapon : FiskTagWeaponRegistry.weapons()) {
         String name = weapon.getName();
         Thread loader = new Thread(() -> loadWeaponRenderer(manager, new ResourceLocation(name).getResourceDomain(), name), "FiskTag Weapon Model Loader");
         loader.setDaemon(true);
         bar.step(name);
         loader.start();

         try {
            loader.join(SHClientConfig.heroRendererTimeout);
         } catch (InterruptedException var7) {
         }

         if (loader.isAlive()) {
            HeroPackEngine.warn("FiskTag weapon model loader thread '{}' took too long to respond - infinite loop?", name);
            loader.interrupt();
         }

         if (!WeaponRenderer.REGISTRY.containsKey(name)) {
            HeroPackEngine.LOGGER.warn("Could not load FiskTag weapon model for {}", new Object[]{name});
         }
      }

      ProgressManager.pop(bar);
   }

   public static void loadTextures(IResourceManager manager) {
      ProgressBar bar = ProgressManager.push("Loading FiskTag Weapon textures", WeaponRenderer.REGISTRY.size(), true);

      for (Entry<String, WeaponRenderer> e : new HashSet<>(WeaponRenderer.REGISTRY.entrySet())) {
         SHResourceHandler.INSTANCE.currentDomain = e.getValue().domain;
         bar.step(e.getKey());

         try {
            e.getValue().loadTextures(manager);
         } catch (Exception e1) {
            WeaponRenderer.REGISTRY.remove(e.getKey());
            e1.printStackTrace();
         }
      }

      ProgressManager.pop(bar);
   }

   public static boolean loadWeaponRenderer(IResourceManager manager, String domain, String name) {
      try {
         JSWeaponRenderer js = JSWeaponRenderer.READER.read(manager, new ResourceLocation(name), name);
         WeaponRenderer.register(name, new WeaponRenderer(domain, js));
         return true;
      } catch (NoSuchMethodException | IOException | ScriptException e) {
         e.printStackTrace();
         return false;
      }
   }
}
