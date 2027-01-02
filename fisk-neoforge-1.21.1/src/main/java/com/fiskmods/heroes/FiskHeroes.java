package com.fiskmods.heroes;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.command.CommandFiskHeroes;
import com.fiskmods.heroes.common.command.CommandForceSlow;
import com.fiskmods.heroes.common.command.CommandHeroPacks;
import com.fiskmods.heroes.common.command.CommandSeeMartians;
import com.fiskmods.heroes.common.command.CommandSpeedXP;
import com.fiskmods.heroes.common.command.CommandStatEffect;
import com.fiskmods.heroes.common.command.CommandSuit;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import com.fiskmods.heroes.common.proxy.CommonProxy;
import com.fiskmods.heroes.common.proxy.ServerProxy;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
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
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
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

   // Abas criativas fiéis do mod original (nomes e icones originais preservados).
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

   // fiel: CreativeTabFiskHeroes("fiskheroes") — icone: ModItems.metahumanLog
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_SUITS = TABS.register("fiskheroes",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.fiskheroes"))
         .icon(() -> new ItemStack(ModItems.metahumanLog != null ? ModItems.metahumanLog : net.minecraft.world.item.Items.BOOK))
         .displayItems((params, out) -> RegistryBuilder.fillTabByName("fiskheroes", out::accept))
         .build());

   // fiel: icone ModItems.tutridiumGem
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_ITEMS = TABS.register("fiskheroes.items",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.fiskheroes.items"))
         .icon(() -> new ItemStack(ModItems.tutridiumGem != null ? ModItems.tutridiumGem : net.minecraft.world.item.Items.BOOK))
         .displayItems((params, out) -> RegistryBuilder.fillTabByName("fiskheroes.items", out::accept))
         .build());

   // fiel: icone ModBlocks.tutridiumBlock
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_BLOCKS = TABS.register("fiskheroes.blocks",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.fiskheroes.blocks"))
         .icon(() -> new ItemStack(ModBlocks.tutridiumBlock != null ? ModBlocks.tutridiumBlock : net.minecraft.world.item.Items.STONE))
         .displayItems((params, out) -> RegistryBuilder.fillTabByName("fiskheroes.blocks", out::accept))
         .build());

   // fiel: icone ModItems.captainAmericasShield
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_EQUIPMENT = TABS.register("fiskheroes.equipment",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.fiskheroes.equipment"))
         .icon(() -> new ItemStack(ModItems.captainAmericasShield != null ? ModItems.captainAmericasShield : net.minecraft.world.item.Items.SHIELD))
         .displayItems((params, out) -> RegistryBuilder.fillTabByName("fiskheroes.equipment", out::accept))
         .build());

   // fiel: icone ModItems.compoundBow
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_ARCHERY = TABS.register("fiskheroes.archery",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.fiskheroes.archery"))
         .icon(() -> new ItemStack(ModItems.compoundBow != null ? ModItems.compoundBow : net.minecraft.world.item.Items.BOW))
         .displayItems((params, out) -> RegistryBuilder.fillTabByName("fiskheroes.archery", out::accept))
         .build());

   // fiel: CreativeTabFirearms — icone ModItems.bullet
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_FIREARMS = TABS.register("fiskheroes.firearms",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.fiskheroes.firearms"))
         .icon(() -> new ItemStack(ModItems.bullet != null ? ModItems.bullet : net.minecraft.world.item.Items.IRON_NUGGET))
         .displayItems((params, out) -> RegistryBuilder.fillTabByName("fiskheroes.firearms", out::accept))
         .build());

   // fiel: icone ModBlocks.displayStand
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_DISPLAY = TABS.register("fiskheroes.display",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.fiskheroes.display"))
         .icon(() -> new ItemStack(ModBlocks.displayStand != null ? ModBlocks.displayStand : net.minecraft.world.item.Items.ARMOR_STAND))
         .displayItems((params, out) -> RegistryBuilder.fillTabByName("fiskheroes.display", out::accept))
         .build());

   public static CommonProxy proxy;
   public static boolean isBattlegearLoaded;
   public static boolean isAprilFirst;

   public FiskHeroes(IEventBus modEventBus, ModContainer modContainer) {
      // Fiel a @SidedProxy(clientSide = ClientProxy, serverSide = ServerProxy)
      proxy = FMLEnvironment.dist == Dist.CLIENT ? new ClientProxy() : new ServerProxy();

      // fiel: SHConfig.register(file, side) — config registrada no container (adaptacao 1.21.1)
      SHConfig.register(modContainer);

      // Abas + pocoes + sons via DeferredRegister (nao dependem dos eventos de bloco/item)
      TABS.register(modEventBus);
      SHPotions.EFFECTS.register(modEventBus);
      SHSounds.SOUND_EVENTS.register(modEventBus);
      // fiel: registro dos sons do fisktag (FiskTagSounds) — lote F9i, mesmo molde SHSounds
      com.fiskmods.fisktag.FiskTagSounds.SOUND_EVENTS.register(modEventBus);
      SHEntities.ENTITIES.register(modEventBus);
      // tipos de partícula (providers no cliente abaixo)
      com.fiskmods.heroes.client.particle.SHParticleType.initTypes().register(modEventBus);

      modEventBus.addListener(this::construction);
      modEventBus.addListener(this::onRegisterEvent);
      modEventBus.addListener(this::preInit);
         // fiel: SHNetworkManager.registerPackets() original — canal de rede via payloads (Fase 7)
         modEventBus.addListener(com.fiskmods.heroes.common.network.SHNetworkManager::registerPayloads);
         // fiel: FTNetworkManager.registerPackets() original — canal fisktag via payloads (molde SHNetworkManager)
         modEventBus.addListener(com.fiskmods.fisktag.common.network.FTNetworkManager::registerPayloads);
      NeoForge.EVENT_BUS.addListener(this::serverStart);

      // fiel: ASMHooks.onEntityRemoved original — EntityRemovedEvent via leave level (lote asm F5g)
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e) -> com.fiskmods.heroes.asm.ASMHooks.onEntityRemoved(e.getLevel(), e.getEntity()));

      // fiel: getSubItems() por cor/cartucho do original — variantes criativas do gameboii (1.21.1: evento de tabs)
      modEventBus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) -> {
         if (e.getTabKey().equals(TAB_ITEMS.getKey())) {
            for (com.fiskmods.heroes.common.gameboii.GameboiiColor color : com.fiskmods.heroes.common.gameboii.GameboiiColor.values()) {
               net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(ModItems.gameboii);
               com.fiskmods.heroes.common.gameboii.GameboiiColor.set(stack, color);
               e.accept(stack);
            }

            com.fiskmods.gameboii.Cartridge.values().forEach(cartridge -> e.accept(com.fiskmods.heroes.common.item.ItemGameboiiCartridge.create(cartridge)));

            // fiel: getSubItems() do ItemCapsShield — variante Electromagnetic na aba criativa
            e.accept(com.fiskmods.heroes.common.item.weapon.ItemCapsShield.setElectromagnetic(new net.minecraft.world.item.ItemStack(ModItems.captainAmericasShield), true));
         }

         if (e.getTabKey().equals(TAB_EQUIPMENT.getKey())) {
            // fiel: func_150895_a (getSubItems) do ItemFTWeapon — cada arma visivel como stack proprio
            com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry.weapons().stream().filter(w -> !w.isHidden).sorted()
               .forEach(w -> e.accept(com.fiskmods.fisktag.common.item.ItemFTWeapon.set(new net.minecraft.world.item.ItemStack(com.fiskmods.fisktag.common.item.FTItems.weapon), w)));
         }
      });

      // fiel: SHKeyBinds.register() no ClientProxy.preInit original — no 1.21.1 o registro
      // de teclas acontece via RegisterKeyMappingsEvent (mod bus, somente cliente)
      if (FMLEnvironment.dist == Dist.CLIENT) {
         modEventBus.addListener(com.fiskmods.heroes.client.keybinds.SHKeyBinds::register);
         // fiel: new SilhouetteShader()/new ShieldShader() no reload do SHResourceHandler original —
         // no 1.21.1 os shaders core registram via RegisterShadersEvent e a instancia chega no callback (lote F9k)
         modEventBus.addListener((net.neoforged.neoforge.client.event.RegisterShadersEvent e) -> {
            try {
               e.registerShader(
                  new net.minecraft.client.renderer.ShaderInstance(
                     e.getResourceProvider(),
                     net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("fisktag", "core/fm_silhouette"),
                     com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR
                  ),
                  shader -> com.fiskmods.heroes.client.SHResourceHandler.INSTANCE.setSilhouetteShader(
                     new com.fiskmods.fisktag.client.render.shader.SilhouetteShader(shader)
                  )
               );
               e.registerShader(
                  new net.minecraft.client.renderer.ShaderInstance(
                     e.getResourceProvider(),
                     net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("fisktag", "core/fm_shield"),
                     com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR
                  ),
                  shader -> com.fiskmods.heroes.client.SHResourceHandler.INSTANCE.setShieldShader(
                     new com.fiskmods.fisktag.client.render.shader.ShieldShader(shader)
                  )
               );
            } catch (java.io.IOException ex) {
               throw new RuntimeException("Error creating fisktag shaders", ex);
            }
         });
         // fiel: handlers de cliente registrados no ClientProxy original (fase 4)
         NeoForge.EVENT_BUS.register(com.fiskmods.heroes.common.event.ClientInputHandler.INSTANCE);
         NeoForge.EVENT_BUS.register(com.fiskmods.heroes.common.event.ClientEventHandler.INSTANCE);
         // fiel: registerEventHandler(ClientRenderHandler) no ClientProxy original
         NeoForge.EVENT_BUS.register(com.fiskmods.heroes.common.event.ClientRenderHandler.INSTANCE);
         // fiel: registerEventHandler(ClientEventHandlerFT) no ClientProxyFT original (lote F9b)
         NeoForge.EVENT_BUS.register(com.fiskmods.fisktag.common.event.ClientEventHandlerFT.INSTANCE);
         // fiel: registerEventHandler(FTExplosionRenderer) no ClientProxyFT original (lote F9f)
         NeoForge.EVENT_BUS.register(com.fiskmods.fisktag.client.render.world.FTExplosionRenderer.INSTANCE);
         // fiel: registerEventHandler(GUI_OVERLAY) no ClientProxyFT original (lote F9i)
         NeoForge.EVENT_BUS.register(com.fiskmods.fisktag.common.proxy.ClientProxyFT.GUI_OVERLAY);
         // fiel: registerEventHandler(LaserImpactRenderer) no ClientProxyFT original (lote F9i)
         NeoForge.EVENT_BUS.register(com.fiskmods.fisktag.client.render.world.LaserImpactRenderer.INSTANCE);
         // fiel: registerEventHandler(FTShieldRenderer) no ClientProxyFT original (lote F9i; classe do lote F9g)
         NeoForge.EVENT_BUS.register(com.fiskmods.fisktag.client.render.world.FTShieldRenderer.INSTANCE);
         // fiel: registerEventHandler(ControlPointRenderer) no ClientProxyFT original (lote F9i)
         NeoForge.EVENT_BUS.register(com.fiskmods.fisktag.client.render.world.ControlPointRenderer.INSTANCE);
         // fiel: registerEventHandler(EliminationTagRenderer) no ClientProxyFT original (lote F9i)
         NeoForge.EVENT_BUS.register(com.fiskmods.fisktag.client.render.world.EliminationTagRenderer.INSTANCE);
         // fiel: registerEventHandler(BountyTagRenderer) no ClientProxyFT original (lote F9i)
         NeoForge.EVENT_BUS.register(com.fiskmods.fisktag.client.render.world.BountyTagRenderer.INSTANCE);
         // fiel: registerEventHandler(ClientSuitHandler) no ClientProxy original (Fase 6z)
         NeoForge.EVENT_BUS.register(com.fiskmods.heroes.common.event.hero.ClientSuitHandler.INSTANCE);
         // fiel: HeroPackEngine.INSTANCE registrado no bus do cliente (original ClientProxy) — lote F6cr
         NeoForge.EVENT_BUS.register(com.fiskmods.heroes.pack.HeroPackEngine.INSTANCE);
         // fiel: registerEventHandler(JSHeroesResources) no ClientProxy original — lote F6cw
         NeoForge.EVENT_BUS.register(com.fiskmods.heroes.pack.JSHeroesResources.INSTANCE);
         // fiel: SHEntityRenderer substituia o EntityRenderer (ASM) no original — lote F4q como helper estatico
         NeoForge.EVENT_BUS.register(com.fiskmods.heroes.client.render.entity.SHEntityRenderer.class);
         // fiel: registro de providers de partícula (cliente)
         modEventBus.addListener(com.fiskmods.heroes.client.particle.SHParticlesClient::registerProviders);
         // fiel: registerEntityRenderers() no ClientProxy.init original
         modEventBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> ((com.fiskmods.heroes.common.proxy.ClientProxy) proxy).registerEntityRenderers(e));
         // fiel: bindTileEntitySpecialRenderer no ClientProxy.init original (lote tile)
         modEventBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> ((com.fiskmods.heroes.common.proxy.ClientProxy) proxy).registerBlockEntityRenderers(e));
         // fiel: onRenderPlayerSpecialsPost (item 3rd person + equipment) — no 1.21.1 vira camada apos a armadura (Fase 6q; registro via metodo estatico p/ nao carregar RenderLayer no servidor)
         modEventBus.addListener(com.fiskmods.heroes.client.SHRenderHooks::addPlayerLayers);
         // fiel: registerItemRenderers() no ClientProxy.init original — lote F4p (builtin renderers)
         modEventBus.addListener((net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent e) -> ((com.fiskmods.heroes.common.proxy.ClientProxy) proxy).registerItemRenderers(e));
         // fiel: SHResourceHandler.register() no ClientProxy original — no 1.21.1 o listener de reload entra via RegisterClientReloadListenersEvent (lote de reload F6bj; dirige tambem o HeroRendererLoader)
         modEventBus.addListener((net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent e) -> e.registerReloadListener(com.fiskmods.heroes.client.SHResourceHandler.INSTANCE));
         // fiel: registerEventHandler(guiOverlay) no ClientProxy original (HUD)
         NeoForge.EVENT_BUS.register(com.fiskmods.heroes.common.proxy.ClientProxy.getGuiOverlay());
      }
   }

   // Fiel: construction(FMLConstructionEvent) — Hero.REGISTRY.construct + SHPotions.construct
   private void construction(FMLConstructModEvent event) {
      try {
         Hero.REGISTRY.construct(event);
      } catch (Exception e) {
         e.printStackTrace();
      }

      SHPotions.construct();
      SHEntities.register();
   }

   // fiel: registros do mod (preInit no 1.7.10) — no 1.21.1 acontecem DURANTE o RegisterEvent
   // (o registry fica congelado fora dele); MESMOS call sites, nomes e ordem do original.
   private void onRegisterEvent(RegisterEvent event) {
      RegistryBuilder.onRegisterEvent(event);
      var key = event.getRegistryKey();
      if (key.equals(Registries.BLOCK)) {
         ModBlocks.register();
         com.fiskmods.fisktag.common.block.FTBlocks.register(); // fiel: FTBlocks.register() do CommonProxyFT original
      } else if (key.equals(Registries.ITEM)) {
         ModItems.register();
         com.fiskmods.fisktag.common.item.FTItems.register(); // fiel: FTItems.register() do CommonProxyFT original
      }
   }

   // Fiel: preInit(FMLPreInitializationEvent) — config lida + proxy.preInit()
   private void preInit(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> {
         Calendar calendar = Calendar.getInstance();
         calendar.setTime(new Date());
         isAprilFirst = calendar.get(2) == 3 && calendar.get(5) == 1;
         SHConfig.bake();
         FiskHeroesCore.initSaveDir(FMLPaths.CONFIGDIR.get().toFile()); // fiel: saveDir = <config>/fiskutils + RuleHandler.load
         isBattlegearLoaded = ModList.get().isLoaded("battlegear2");
         SHPotions.register();
         proxy.preInit();
         proxy.init();
         proxy.postInit();
         com.fiskmods.fisktag.common.interaction.FTInteractions.register(); // fiel: FTInteractions.register() do CommonProxyFT.init() original
         LOGGER.info("Fisk's Superheroes {} — registros fieis carregados (blocos, itens, pocoes, config).", VERSION);
      });
   }

   // Fiel: serverStart(FMLServerStartingEvent) — registro dos comandos originais (ordem fiel):
   // CommandSpeedXP, CommandSeeMartians, CommandSuit, CommandStatEffect, CommandFiskHeroes,
   // CommandForceSlow e (apenas servidor dedicado) CommandHeroPacks.
   private void serverStart(RegisterCommandsEvent event) {
      CommandSpeedXP.register(event.getDispatcher());
      CommandSeeMartians.register(event.getDispatcher());
      CommandSuit.register(event.getDispatcher());
      CommandStatEffect.register(event.getDispatcher());
      CommandFiskHeroes.register(event.getDispatcher());
      CommandForceSlow.register(event.getDispatcher());
      // fiel: serverStart FMLServerStartingEvent do FiskTag original (registerServerCommand CommandFiskTag) — lote F9j
      com.fiskmods.fisktag.common.command.CommandFiskTag.register(event.getDispatcher());
      if (event.getCommandSelection().name().contains("DEDICATED")) {
         CommandHeroPacks.register(event.getDispatcher());
      }
      // fiel: HeroPackEngine.INSTANCE.init(Side.SERVER, net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer()) — fase 3
      LOGGER.info("Fisk's Superheroes — comandos registrados (speedxp, seemartians, suit, stateffect, fiskheroes, forceslow{})",
         (event.getCommandSelection().name().contains("DEDICATED") ? ", heropacks" : ""));
   }

   /** fiel: namespace(key) do original 1.7.10 — adiciona "fiskheroes:" quando ausente. */
   public static String namespace(String key) {
      return key != null && key.indexOf(':') == -1 ? "fiskheroes:" + key : key;
   }
}
