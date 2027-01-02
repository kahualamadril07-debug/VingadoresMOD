package com.fiskmods.fisktag.client;

import com.fiskmods.fisktag.client.render.weapon.JSWeaponRenderer;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.pack.HeroPackEngine;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map.Entry;
import javax.script.ScriptException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Port fiel de WeaponRendererLoader (fisktag 1.7.10): carrega os renderers JS das armas.
 *  NOTA (1.21.1): ProgressManager do FML nao existe — barras de progresso omitidas
 *  (molde dos loaders do SHResourceHandler do port); IResourceManager vira ResourceManager. */
public class WeaponRendererLoader {
   public WeaponRendererLoader() {
   }

   public static void load(ResourceManager manager) {
      WeaponRenderer.REGISTRY.clear();

      for (FiskTagWeapon weapon : FiskTagWeaponRegistry.weapons()) {
         String name = weapon.getName();
         ResourceLocation location = parseLocation(name);
         Thread loader = new Thread(
            () -> loadWeaponRenderer(manager, location.getNamespace(), name), "FiskTag Weapon Model Loader"
         );
         loader.setDaemon(true);
         loader.start();

         try {
            loader.join(SHClientConfig.heroRendererTimeout);
         } catch (InterruptedException var7) {
         }

         if (loader.isAlive()) {
            HeroPackEngine.LOGGER.warn("FiskTag weapon model loader thread '{}' took too long to respond - infinite loop?", name);
            loader.interrupt();
         }

         if (!WeaponRenderer.REGISTRY.containsKey(name)) {
            HeroPackEngine.LOGGER.warn("Could not load FiskTag weapon model for {}", name);
         }
      }
   }

   public static void loadTextures(ResourceManager manager) {
      for (Entry<String, WeaponRenderer> e : new HashSet<>(WeaponRenderer.REGISTRY.entrySet())) {
         SHResourceHandler.INSTANCE.currentDomain = e.getValue().domain;

         try {
            e.getValue().loadTextures(manager);
         } catch (Exception e1) {
            WeaponRenderer.REGISTRY.remove(e.getKey());
            e1.printStackTrace();
         }
      }
   }

   // NOTA (1.21.1): new ResourceLocation(name) de 1.7 aceitava path sem namespace (default minecraft)
   private static ResourceLocation parseLocation(String name) {
      return ResourceLocation.parse(name.contains(":") ? name : "minecraft:" + name);
   }

   public static boolean loadWeaponRenderer(ResourceManager manager, String domain, String name) {
      try {
         JSWeaponRenderer js = JSWeaponRenderer.READER.read(manager, parseLocation(name), name);
         WeaponRenderer.register(name, new WeaponRenderer(domain, js));
         return true;
      } catch (NoSuchMethodException | IOException | ScriptException e) {
         e.printStackTrace();
         return false;
      }
   }
}
