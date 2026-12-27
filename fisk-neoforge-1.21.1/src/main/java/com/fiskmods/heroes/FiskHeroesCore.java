package com.fiskmods.heroes;

import com.fiskmods.heroes.common.config.RuleHandler;
import java.io.File;

/**
 * Port (parcial) de FiskHeroesCore (1.7.10): apenas o diretorio de salvamento usado por
 * RuleHandler/BookHandler — o bootstrap do mod no 1.21.1 vive em FiskHeroes.
 */
public class FiskHeroesCore {
   private static File saveDir;

   public FiskHeroesCore() {
   }

   // fiel: preInit original — saveDir = <config>/fiskutils + RuleHandler.INSTANCE.load(saveDir)
   // (BookHandler.INSTANCE.load(saveDir) adiado — sem uso no port ate aqui)
   public static void initSaveDir(File configDir) {
      saveDir = new File(configDir, "fiskutils");
      RuleHandler.INSTANCE.load(saveDir);
   }

   public static File getSaveDir() {
      return saveDir;
   }
}
