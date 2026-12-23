package com.fiskmods.fisktag.common.config;

import com.fiskmods.fisktag.client.gui.HudElementTutorial;
import com.fiskmods.heroes.common.network.Side;
import java.io.File;
import com.fiskmods.heroes.common.config.Configuration;
import com.fiskmods.heroes.common.config.Property;

public class FTConfig {
   public static final String CATEGORY_INTERNAL = "Internal";
   public static Property tutorialCompletion;
   public static Configuration configFile;

   public FTConfig() {
   }

   public static void register(File file, Side side) {
      Configuration config = new Configuration(file);
      config.load();
      load(config, side);
      if (config.hasChanged()) {
         config.save();
      }
   }

   public static void load(Configuration config, Side side) {
      configFile = config;
      if (side.isClient()) {
         loadClient(config, side);
      }
   }

   private static void loadClient(Configuration config, Side side) {
      tutorialCompletion = config.get("Internal", "completed_tutorial_steps", new String[0]);
      HudElementTutorial.get().load(tutorialCompletion.getStringList());
   }
}
