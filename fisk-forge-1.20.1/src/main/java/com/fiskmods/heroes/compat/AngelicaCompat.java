package com.fiskmods.heroes.compat;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.compat.ModList;
import net.minecraft.client.renderer.LevelRenderer;

public class AngelicaCompat {
   private static boolean isLoaded;
   private static boolean isEnabled;
   private static SHReflection.GenericMethod<Object, Void> scheduleTerrainUpdate;

   public AngelicaCompat() {
   }

   public static void init() {
      if (!(isLoaded = Loader.isModLoaded("angelica"))) {
         isEnabled = false;
      } else {
         try {
            Class<?> IRenderGlobalExt = Class.forName("com.gtnewhorizons.angelica.mixins.interfaces.IRenderGlobalExt");
            scheduleTerrainUpdate = SHReflection.MethodBuilder.in(IRenderGlobalExt, void.class).find("scheduleTerrainUpdate");
            isEnabled = true;
         } catch (Exception e) {
            FiskHeroes.LOGGER.error("Angelica compatibility module failed:", e);
            isEnabled = false;
         }
      }
   }

   public static boolean isLoaded() {
      return isLoaded;
   }

   public static boolean isEnabled() {
      return isEnabled;
   }

   public static void scheduleTerrainUpdate(LevelRenderer renderGlobal) {
      scheduleTerrainUpdate.invoke(renderGlobal);
   }
}
