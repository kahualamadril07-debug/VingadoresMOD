package com.sentinela;

import com.sentinela.command.IncursionCommand;
import com.sentinela.incursion.IncursionManager;
import com.sentinela.net.Payloads;
import com.sentinela.power.PowerManager;
import com.sentinela.registry.ModBlocks;
import com.sentinela.registry.ModEntities;
import com.sentinela.registry.ModItems;
import com.sentinela.registry.ModParticles;
import com.sentinela.template.HeroTemplateCommand;
import com.sentinela.template.PlayerHeroData;
import com.sentinela.template.TemplateHelmetItem;
import com.sentinela.net.TemplateOpenPayload;
import com.sentinela.net.TemplateStatePayload;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.minecraft.resources.ResourceLocation;

/**
 * Entrada principal do mod (Forge). Registra blocos/itens/entidades, a rede e os
 * eventos de servidor. Tudo que e so cliente vive em com.sentinela.client.*
 */
@Mod(SentinelaMod.MOD_ID)
public class SentinelaMod {
	public static final String MOD_ID = "sentinela";

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}

	public SentinelaMod() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModBlocks.BLOCKS.register(modBus);
		ModBlocks.BLOCK_ITEMS.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModParticles.PARTICLES.register(modBus);
		ModEntities.ENTITY_TYPES.register(modBus);
		modBus.addListener(this::commonSetup);
		modBus.addListener(ModEntities::registerAttributes);
		modBus.addListener(SentinelaMod::onBuildTabContents);

		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onServerTick);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onPlayerLogin);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onPlayerLogout);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onServerStopped);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onRegisterCommands);
		// Robustez de respawn (morte/troca de dimensao) + deteccao do capacete template.
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onPlayerClone);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onPlayerRespawn);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onPlayerChangedDimension);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onEquipmentChange);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onServerStarted);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onLivingHurt);
	}

	/** Fator de Cura do Deadpool: marcar combate quando ele leva dano. */
	private static void onLivingHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			com.sentinela.heroes.DeadpoolPowers.onHurt(player);
		}
	}

	private static void onBuildTabContents(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(ModItems.EARTH_FRAGMENT.get());
			event.accept(ModBlocks.CORRUPTED_BLOCK.get());
			// TODO TEMPLATE: entrada de TESTE do capacete placeholder (sem poderes).
			event.accept(ModItems.TEMPLATE_HELMET.get());
			event.accept(ModItems.PISTOLA.get());
			// Capacetes dos 10 heróis do menu (identidade visual, sem poderes ainda).
			for (net.minecraft.world.item.Item helmet : ModItems.heroHelmets()) {
				event.accept(helmet);
			}
		}
	}

	private void commonSetup(final FMLCommonSetupEvent event) {
		event.enqueueWork(Payloads::register);
	}

	private static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) {
			return;
		}
		IncursionManager.tick(server);
		PowerManager.tick(server);
	}

	private static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			IncursionManager.syncTo(player);
			// Carrega energia/voo salvos ANTES de sincronizar (sem recarga gratis ao relogar).
			PowerManager.loadFrom(player);
			// Garante que o voo salvo de uma sessao anterior nao fique "fantasma":
			// se o estado novo diz que nao esta voando, desliga o voo do jogo.
			PowerManager.syncAbilities(player);
			PowerManager.syncState(player);
			// TODO TEMPLATE: menu de selecao abre so na primeira entrada do jogador.
			if (!PlayerHeroData.isMenuDone(player)) {
				Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TemplateOpenPayload());
			} else {
				Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
						new TemplateStatePayload(true, PlayerHeroData.getHelmetId(player)));
			}
		}
	}

	private static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			PowerManager.saveTo(player);
			PowerManager.remove(player.getUUID());
		}
	}

	/** Ao ligar o servidor: restaura a incursao que estava em andamento. */
	private static void onServerStarted(net.minecraftforge.event.server.ServerStartedEvent event) {
		IncursionManager.restore(event.getServer());
	}

	private static void onServerStopped(ServerStoppedEvent event) {
		IncursionManager.reset();
		PowerManager.reset();
	}

	private static void onRegisterCommands(RegisterCommandsEvent event) {
		IncursionCommand.register(event.getDispatcher());
		// TODO TEMPLATE: comandos de teste do sistema de capacetes (/herotemplate).
		HeroTemplateCommand.register(event.getDispatcher());
	}

	// ------------------------------------------- respawn / troca de dimensao

	/** Copia os dados do template no respawn e zera estados temporarios. */
	private static void onPlayerClone(PlayerEvent.Clone event) {
		if (event.getOriginal() != null && event.getEntity() != null) {
			PlayerHeroData.copyOnClone(event.getOriginal(), event.getEntity());
			PowerManager.copyOnClone(event.getOriginal(), event.getEntity());
		}
		if (event.getEntity() instanceof ServerPlayer player) {
			PowerManager.onPlayerRespawn(player);
		}
	}

	/** Depois do respawn: re-sincroniza habilidades e estado (evita voo/poderes "fantasma"). */
	private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			PowerManager.syncAbilities(player);
			PowerManager.syncState(player);
			IncursionManager.syncTo(player);
		}
	}

	/** Depois de trocar de dimensao: mesma re-sincronizacao do respawn. */
	private static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			PowerManager.syncAbilities(player);
			PowerManager.syncState(player);
			IncursionManager.syncTo(player);
		}
	}

	// Detecta equipar/desequipar do capacete-herói/template.
	// Só mostra mensagem — nenhum poder ou atributo é concedido ainda.
	private static void onEquipmentChange(LivingEquipmentChangeEvent event) {
		if (event.getEntity() instanceof ServerPlayer player && event.getSlot() == EquipmentSlot.HEAD) {
			if (event.getTo().getItem() instanceof TemplateHelmetItem helmet) {
				if (helmet.heroId() != null && com.sentinela.template.HeroRegistry.isRegistered(helmet.heroId())) {
					player.displayClientMessage(Component.translatable("msg.sentinela.hero_chosen",
							Component.translatable(com.sentinela.template.HeroRegistry.get(helmet.heroId()).nameKey())), true);
				} else {
					player.displayClientMessage(Component.translatable("msg.sentinela.template_equipped"), true);
				}
			} else if (event.getFrom().getItem() instanceof TemplateHelmetItem) {
				player.displayClientMessage(Component.translatable("msg.sentinela.template_removed"), true);
			}
		}
	}
}
