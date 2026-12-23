package com.fiskmods.heroes;

import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import com.fiskmods.heroes.common.proxy.ServerProxy;
import java.io.File;
import java.util.Calendar;
import java.util.Date;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Port fiel do FiskHeroes 2.4.0 (1.7.10) para Forge 1.20.1.
 * Mod original por FiskFille. Sem mudancas de conteudo.
 */
@Mod("fiskheroes")
public class FiskHeroes {
   public static final String MODID = "fiskheroes";
   public static final String VERSION = "2.4.0";
   public static final String NAME = "Fisk's Superheroes";
   public static final Logger LOGGER = LogManager.getLogger("Fisk's Superheroes");
   // PORT-PENDENTE(fase 5): TAB_SUITS, TAB_ITEMS, TAB_BLOCKS, TAB_EQUIPMENT,
   // TAB_ARCHERY, TAB_FIREARMS, TAB_DISPLAY — entram com ModItems/ModBlocks.
   public static CommonProxy proxy;
   public static boolean isBattlegearLoaded;
   public static boolean isAprilFirst;

   public FiskHeroes() {
      // Equivalente moderno do @SidedProxy do 1.7.10
      proxy = DistExecutor.unsafeRunForDist(() -> ClientProxy::new, () -> ServerProxy::new);

      // construction() 1.7.10: PORT-PENDENTE(fase 5): Hero.REGISTRY.construct + SHPotions.construct

      IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
      modBus.addListener(this::commonSetup);
      modBus.addListener(this::loadComplete);
      MinecraftForge.EVENT_BUS.addListener(this::registerCommands);

      // preInit equivalente: config (mesmo arquivo fiskheroes.cfg do original)
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(new Date());
      isAprilFirst = calendar.get(Calendar.MONTH) == 3 && calendar.get(Calendar.DAY_OF_MONTH) == 1;
      SHConfig.register(new File("config", "fiskheroes.cfg"), net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient());
      isBattlegearLoaded = ModList.get().isLoaded("battlegear2");
      proxy.preInit();
      SHNetworkManager.registerPackets();

      // PORT-PENDENTE(fase 7): WebHelper.installCertificates();
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      proxy.init();
   }

   private void loadComplete(FMLLoadCompleteEvent event) {
      proxy.postInit();
   }

   private void registerCommands(RegisterCommandsEvent event) {
      // PORT-PENDENTE(fase 5): CommandSpeedXP, CommandSeeMartians, CommandSuit,
      // CommandStatEffect, CommandFiskHeroes, CommandForceSlow, CommandHeroPacks
      // PORT-PENDENTE(fase 7): HeroPackEngine.INSTANCE.init(Side.SERVER, event.getServer())
   }

   // PORT-PENDENTE(fase 5): missingMappings (LegacyHeroManager + remaps de itens)

   public static String namespace(String key) {
      return key != null && key.indexOf(58) == -1 ? "fiskheroes:" + key : key;
   }
}
