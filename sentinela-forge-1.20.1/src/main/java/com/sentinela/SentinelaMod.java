package com.sentinela;

import com.sentinela.command.IncursionCommand;
import com.sentinela.incursion.IncursionManager;
import com.sentinela.net.Payloads;
import com.sentinela.power.PowerManager;
import com.sentinela.registry.ModBlocks;
import com.sentinela.registry.ModEntities;
import com.sentinela.registry.ModItems;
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
		ModEntities.ENTITY_TYPES.register(modBus);
		modBus.addListener(this::commonSetup);
		modBus.addListener(ModEntities::registerAttributes);
		modBus.addListener(SentinelaMod::onBuildTabContents);

		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onServerTick);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onPlayerLogin);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onPlayerLogout);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onServerStopped);
		MinecraftForge.EVENT_BUS.addListener(SentinelaMod::onRegisterCommands);
	}

	private static void onBuildTabContents(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			event.accept(ModItems.EARTH_FRAGMENT.get());
			event.accept(ModBlocks.CORRUPTED_BLOCK.get());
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
			// Garante que o voo salvo de uma sessao anterior nao fique "fantasma":
			// se o estado novo diz que nao esta voando, desliga o voo do jogo.
			PowerManager.syncAbilities(player);
		}
	}

	private static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			PowerManager.remove(player.getUUID());
		}
	}

	private static void onServerStopped(ServerStoppedEvent event) {
		IncursionManager.reset();
		PowerManager.reset();
	}

	private static void onRegisterCommands(RegisterCommandsEvent event) {
		IncursionCommand.register(event.getDispatcher());
	}
}
