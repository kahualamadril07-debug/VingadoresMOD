package com.fiskmods.heroes;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.command.CommandFiskHeroes;
import com.fiskmods.heroes.common.command.CommandForceSlow;
import com.fiskmods.heroes.common.command.CommandHeroPacks;
import com.fiskmods.heroes.common.command.CommandSeeMartians;
import com.fiskmods.heroes.common.command.CommandSpeedXP;
import com.fiskmods.heroes.common.command.CommandStatEffect;
import com.fiskmods.heroes.common.command.CommandSuit;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.LegacyHeroManager;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.util.connection.WebHelper;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent.MissingMapping;
import cpw.mods.fml.relauncher.Side;
import java.util.Calendar;
import java.util.Date;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
   modid = "fiskheroes",
   name = "Fisk's Superheroes",
   version = "2.4.0",
   guiFactory = "com.fiskmods.heroes.client.gui.SHGuiFactory",
   dependencies = "required-after:Forge@[10.13.4.1614,)"
)
public class FiskHeroes {
   public static final String MODID = "fiskheroes";
   public static final String VERSION = "2.4.0";
   public static final String NAME = "Fisk's Superheroes";
   public static final Logger LOGGER = LogManager.getLogger("Fisk's Superheroes");
   public static final CreativeTabs TAB_SUITS = new CreativeTabFiskHeroes();
   public static final CreativeTabs TAB_ITEMS = new CreativeTabs("fiskheroes.items") {
      public Item func_78016_d() {
         return ModItems.tutridiumGem;
      }
   };
   public static final CreativeTabs TAB_BLOCKS = new CreativeTabs("fiskheroes.blocks") {
      public Item func_78016_d() {
         return Item.func_150898_a(ModBlocks.tutridiumBlock);
      }
   };
   public static final CreativeTabs TAB_EQUIPMENT = new CreativeTabs("fiskheroes.equipment") {
      public Item func_78016_d() {
         return ModItems.captainAmericasShield;
      }
   };
   public static final CreativeTabs TAB_ARCHERY = new CreativeTabs("fiskheroes.archery") {
      public Item func_78016_d() {
         return ModItems.compoundBow;
      }
   };
   public static final CreativeTabs TAB_FIREARMS = new CreativeTabFirearms();
   public static final CreativeTabs TAB_DISPLAY = new CreativeTabs("fiskheroes.display") {
      public Item func_78016_d() {
         return Item.func_150898_a(ModBlocks.displayStand);
      }
   };
   @SidedProxy(clientSide = "com.fiskmods.heroes.common.proxy.ClientProxy", serverSide = "com.fiskmods.heroes.common.proxy.ServerProxy")
   public static CommonProxy proxy;
   public static boolean isBattlegearLoaded;
   public static boolean isAprilFirst;

   public FiskHeroes() {
   }

   @EventHandler
   public void construction(FMLConstructionEvent event) {
      try {
         Hero.REGISTRY.construct(event);
      } catch (Exception e) {
         e.printStackTrace();
      }

      SHPotions.construct();
   }

   @EventHandler
   public void preInit(FMLPreInitializationEvent event) {
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(new Date());
      isAprilFirst = calendar.get(2) == 3 && calendar.get(5) == 1;
      SHConfig.register(event.getSuggestedConfigurationFile(), event.getSide());
      isBattlegearLoaded = Loader.isModLoaded("battlegear2");
      proxy.preInit();
   }

   @EventHandler
   public void init(FMLInitializationEvent event) {
      proxy.init();
   }

   @EventHandler
   public void postInit(FMLPostInitializationEvent event) {
      proxy.postInit();
   }

   @EventHandler
   public void serverStart(FMLServerStartingEvent event) {
      event.registerServerCommand(new CommandSpeedXP());
      event.registerServerCommand(new CommandSeeMartians());
      event.registerServerCommand(new CommandSuit());
      event.registerServerCommand(new CommandStatEffect());
      event.registerServerCommand(new CommandFiskHeroes());
      event.registerServerCommand(new CommandForceSlow());
      if (event.getServer().func_71262_S()) {
         event.registerServerCommand(new CommandHeroPacks());
      }

      HeroPackEngine.INSTANCE.init(Side.SERVER, event.getServer());
   }

   @EventHandler
   public void missingMappings(FMLMissingMappingsEvent event) {
      LegacyHeroManager.INSTANCE.missingMappings(event);

      for (MissingMapping mapping : event.get()) {
         this.remap(mapping, "the_flash_ring", ModItems.flashRing);
         this.discard(mapping, "reverse_flash_emblem");
         this.discard(mapping, "the_flash_emblem");
         this.discard(mapping, "flash_emblem");
         this.remap(mapping, "vibranium_plate", ModItems.vibraniumIngot);
         this.discard(mapping, "subatomic_particle_core");
         this.discard(mapping, "tachyonic_particle_core");
         this.discard(mapping, "subatomic_particle_shell");
         this.discard(mapping, "tachyonic_particle_shell");
         this.remap(mapping, "mini_atom_suit", ModItems.miniSuit);
         this.remap(mapping, "deadpools_swords", ModItems.katana);
         this.remap(mapping, "prometheus_sword", ModItems.chokuto);
         this.remap(mapping, "black_canarys_tonfas", ModItems.tacticalTonfa);
         this.remap(mapping, "katana_blade", ModItems.swordBlade);
      }
   }

   private void remap(MissingMapping mapping, String name, Object obj) {
      if (mapping.name.equals("fiskheroes:" + name)) {
         if (obj instanceof Block) {
            mapping.remap((Block)obj);
         } else {
            mapping.remap((Item)obj);
         }
      }
   }

   private void discard(MissingMapping mapping, String name) {
      if (mapping.name.equals("fiskheroes:" + name)) {
         mapping.ignore();
      }
   }

   public static String namespace(String key) {
      return key != null && key.indexOf(58) == -1 ? "fiskheroes:" + key : key;
   }

   static {
      WebHelper.installCertificates();
   }
}
