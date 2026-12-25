package com.fiskmods.heroes;

import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import com.fiskmods.heroes.common.proxy.ServerProxy;
import java.util.Calendar;
import java.util.Date;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Port fiel de FiskHeroes 2.4.0 (1.7.10) para NeoForge 1.21.1.
 * Sem mudar nada do mod, sem adicionar nada: somente um port.
 */
@Mod("fiskheroes")
public class FiskHeroes {
   public static final String MODID = "fiskheroes";
   public static final String VERSION = "2.4.0";
   public static final String NAME = "Fisk's Superheroes";
   public static final Logger LOGGER = LogManager.getLogger("Fisk's Superheroes");

   // Abas criativas fiéis do mod original (nomes preservados).
   // Icones reais entram na fase 2 junto com ModItems/ModBlocks (port em andamento).
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_SUITS = TABS.register("fiskheroes",
      () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.fiskheroes")).icon(() -> ItemStack.EMPTY).build());
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_ITEMS = TABS.register("fiskheroes.items",
      () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.fiskheroes.items")).icon(() -> ItemStack.EMPTY).build());
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_BLOCKS = TABS.register("fiskheroes.blocks",
      () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.fiskheroes.blocks")).icon(() -> ItemStack.EMPTY).build());
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_EQUIPMENT = TABS.register("fiskheroes.equipment",
      () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.fiskheroes.equipment")).icon(() -> ItemStack.EMPTY).build());
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_ARCHERY = TABS.register("fiskheroes.archery",
      () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.fiskheroes.archery")).icon(() -> ItemStack.EMPTY).build());
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_FIREARMS = TABS.register("fiskheroes.firearms",
      () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.fiskheroes.firearms")).icon(() -> ItemStack.EMPTY).build());
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_DISPLAY = TABS.register("fiskheroes.display",
      () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.fiskheroes.display")).icon(() -> ItemStack.EMPTY).build());

   public static CommonProxy proxy;
   public static boolean isBattlegearLoaded;
   public static boolean isAprilFirst;

   public FiskHeroes(IEventBus modEventBus, ModContainer modContainer) {
      // Fiel a @SidedProxy(clientSide = ClientProxy, serverSide = ServerProxy)
      proxy = FMLEnvironment.dist == Dist.CLIENT ? new ClientProxy() : new ServerProxy();

      TABS.register(modEventBus);
      modEventBus.addListener(this::construction);
      modEventBus.addListener(this::preInit);
      NeoForge.EVENT_BUS.addListener(this::serverStart);
   }

   // Fiel: construction(FMLConstructionEvent) — evento do mod na fase de construcao
   private void construction(FMLConstructModEvent event) {
   }

   // Fiel: preInit(FMLPreInitializationEvent) — config + proxy.preInit()
   private void preInit(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> {
         Calendar calendar = Calendar.getInstance();
         calendar.setTime(new Date());
         isAprilFirst = calendar.get(2) == 3 && calendar.get(5) == 1;
         SHConfig.register();
         isBattlegearLoaded = ModList.get().isLoaded("battlegear2");
         proxy.preInit();
         proxy.init();
         proxy.postInit();
      });
   }

   // Fiel: serverStart(FMLServerStartingEvent) — registro dos comandos do mod
   // (CommandSpeedXP, CommandSeeMartians, CommandForceSlow, CommandHeroPacks,
   //  CommandStatEffect, CommandSuit chegam na fase 2 do port)
   private void serverStart(RegisterCommandsEvent event) {
   }
}
