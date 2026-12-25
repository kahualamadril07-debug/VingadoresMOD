package com.fiskmods.fisktag;

import com.fiskmods.fisktag.common.command.CommandFiskTag;
import com.fiskmods.fisktag.common.config.FTConfig;
import com.fiskmods.fisktag.common.proxy.CommonProxyFT;
import com.fiskmods.heroes.common.compat.Mod;
import com.fiskmods.heroes.common.compat.SidedProxy;
import com.fiskmods.heroes.common.compat.Mod.EventHandler;
import com.fiskmods.heroes.common.compat.Mod.Instance;
import com.fiskmods.heroes.common.compat.FMLInitializationEvent;
import com.fiskmods.heroes.common.compat.FMLMissingMappingsEvent;
import com.fiskmods.heroes.common.compat.FMLPreInitializationEvent;
import com.fiskmods.heroes.common.compat.FMLServerStartingEvent;
import com.fiskmods.heroes.common.compat.FMLMissingMappingsEvent.MissingMapping;

@Mod(modid = "fisktag", name = "FiskTag", version = "3.0", dependencies = "required-after:fiskheroes;required-after:Forge@[10.13.4.1558,)")
public class FiskTag {
   public static final String MODID = "fisktag";
   public static final String NAME = "FiskTag";
   public static final boolean DEVENV = "2.4.0".equals("${version}");
   public static final float CAPTURE_RANGE = 1.0F;
   public static final float CAPTURE_HEIGHT = 2.0F;
   public static final int CONTROL_POINT_EDGES = 24;
   public static final int TICKS_CAPTURE_ANIMATION = 6;
   public static final int WEAPON_SPRINT_SHOOT_DELAY = 8;
   public static final int WEAPON_SPRINT_RELAX_DELAY = 10;
   public static final float WEAPON_SCOPE_SLOWDOWN = 0.6F;
   public static final int CAPTURE_TICKS = 200;
   public static final int CAPTURE_TICKS_KOTH = 100;
   public static final int JOHNWICK_LIVES = 10;
   public static final int MAX_HEALTH = 3;
   public static final int SPAWN_PROTECTION = 80;
   public static final int KOTH_CONTROL_TICKS = 3600;
   public static final int KOTH_CONTROL_SEGMENTS = 6;
   public static final int ROUND_DURATION_S = 300;
   public static final int M_RED = 14;
   public static final int M_BLUE = 11;
   @Instance("fisktag")
   public static FiskTag instance;
   @SidedProxy(serverSide = "com.fiskmods.fisktag.common.proxy.CommonProxyFT", clientSide = "com.fiskmods.fisktag.common.proxy.ClientProxyFT")
   public static CommonProxyFT proxy;

   public FiskTag() {
   }

   @EventHandler
   public void preInit(FMLPreInitializationEvent event) {
      FTConfig.register(event.getSuggestedConfigurationFile(), event.getSide());
      proxy.preInit();
   }

   @EventHandler
   public void init(FMLInitializationEvent event) {
      proxy.init();
   }

   @EventHandler
   public void serverStart(FMLServerStartingEvent event) {
      event.registerServerCommand(new CommandFiskTag());
   }

   @EventHandler
   public void missingMappings(FMLMissingMappingsEvent event) {
      for (MissingMapping mapping : event.get()) {
         this.discard(mapping, "burst");
         this.discard(mapping, "shotgun");
         this.discard(mapping, "sniper");
         this.discard(mapping, "tesla");
         this.discard(mapping, "railgun");
         this.discard(mapping, "automatic");
         this.discard(mapping, "rapid");
      }
   }

   private void discard(MissingMapping mapping, String name) {
      if (mapping.name.equals("fisktag:" + name)) {
         mapping.ignore();
      }
   }
}
