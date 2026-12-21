package com.sentinela;

import com.sentinela.command.IncursionCommand;
import com.sentinela.incursion.IncursionManager;
import com.sentinela.net.ActionPayload;
import com.sentinela.net.Payloads;
import com.sentinela.power.PowerManager;
import com.sentinela.registry.ModBlocks;
import com.sentinela.registry.ModEntities;
import com.sentinela.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public class SentinelaMod implements ModInitializer {
	public static final String MOD_ID = "sentinela";

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		Payloads.register();

		ServerPlayNetworking.registerGlobalReceiver(ActionPayload.ID,
				(payload, context) -> context.server().execute(() ->
						PowerManager.handleAction(context.player(), payload.action())));

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			IncursionManager.tick(server);
			PowerManager.tick(server);
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			IncursionManager.syncTo(handler.player);
			// Garante que o voo salvo de uma sessao anterior nao fique "fantasma":
			// se o estado novo diz que nao esta voando, desliga o voo do jogo.
			PowerManager.syncAbilities(handler.player);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PowerManager.remove(handler.player.getUuid()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			IncursionManager.reset();
			PowerManager.reset();
		});

		CommandRegistrationCallback.EVENT.register(IncursionCommand::register);
	}
}
