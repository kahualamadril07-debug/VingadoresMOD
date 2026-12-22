package com.sentinela.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.sentinela.block.CorruptionHelper;
import com.sentinela.incursion.IncursionManager;
import com.sentinela.power.PowerManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * /incursao start | stop | set <0-1> | missil | corromper | energia
 * (os subcomandos de teste facilitam ver cada efeito sem esperar a incursao inteira)
 */
public final class IncursionCommand {
	private IncursionCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		// /espaco — entra e sai da dimensão CUSTOM Espaço (para explorar/testar).
		dispatcher.register(Commands.literal("espaco")
				.requires(source -> source.hasPermission(2))
				.executes(ctx -> {
					net.minecraft.server.level.ServerPlayer p = ctx.getSource().getPlayer();
					if (p == null) {
						return 0;
					}
					net.minecraft.server.MinecraftServer server = ctx.getSource().getServer();
					if (p.serverLevel().dimension().location().toString().equals("sentinela:espaco")) {
						net.minecraft.server.level.ServerLevel over = server.overworld();
						int y = over.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0) + 1;
						p.teleportTo(over, 0.5, y, 0.5, p.getYRot(), p.getXRot());
						p.displayClientMessage(net.minecraft.network.chat.Component.translatable("msg.sentinela.espaco_volta"), true);
					} else {
						net.minecraft.server.level.ServerLevel esp = server.getLevel(
								net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, new net.minecraft.resources.ResourceLocation("sentinela", "espaco")));
						if (esp != null) {
							p.teleportTo(esp, 0.5, 120, 0.5, p.getYRot(), p.getXRot());
							p.displayClientMessage(net.minecraft.network.chat.Component.translatable("msg.sentinela.espaco_ida"), true);
						}
					}
					return 1;
				}));
		dispatcher.register(Commands.literal("incursao")
				.requires(source -> source.hasPermission(2))
				.then(Commands.literal("start").executes(ctx -> {
					IncursionManager.start(ctx.getSource().getServer());
					return 1;
				}))
				.then(Commands.literal("stop").executes(ctx -> {
					IncursionManager.cancel(ctx.getSource().getServer());
					return 1;
				}))
				.then(Commands.literal("set")
						.then(Commands.argument("valor", FloatArgumentType.floatArg(0.0f, 1.0f))
								.executes(ctx -> {
									float value = FloatArgumentType.getFloat(ctx, "valor");
									IncursionManager.setCloseness(ctx.getSource().getServer(), value);
									ctx.getSource().sendSuccess(() -> Component.literal("Proximidade da Terra 2: " + value), false);
									return 1;
								})))
				.then(Commands.literal("missil").executes(ctx -> {
					ServerPlayer player = ctx.getSource().getPlayerOrException();
					IncursionManager.spawnMissileNear(player);
					return 1;
				}))
				.then(Commands.literal("corromper").executes(ctx -> {
					ServerPlayer player = ctx.getSource().getPlayerOrException();
					CorruptionHelper.seed(player.serverLevel(), player.blockPosition(), 10, 4);
					return 1;
				}))
				.then(Commands.literal("energia").executes(ctx -> {
					PowerManager.refill(ctx.getSource().getPlayerOrException());
					return 1;
				})));
	}
}
