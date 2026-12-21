package com.sentinela.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.sentinela.block.CorruptionHelper;
import com.sentinela.incursion.IncursionManager;
import com.sentinela.power.PowerManager;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * /incursao start | stop | set <0-1> | missil | corromper | energia
 * (os subcomandos de teste facilitam ver cada efeito sem esperar a incursao inteira)
 */
public final class IncursionCommand {
	private IncursionCommand() {}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
								CommandRegistryAccess registryAccess,
								CommandManager.RegistrationEnvironment environment) {
		dispatcher.register(CommandManager.literal("incursao")
				.requires(source -> source.hasPermissionLevel(2))
				.then(CommandManager.literal("start").executes(ctx -> {
					IncursionManager.start(ctx.getSource().getServer());
					return 1;
				}))
				.then(CommandManager.literal("stop").executes(ctx -> {
					IncursionManager.cancel(ctx.getSource().getServer());
					return 1;
				}))
				.then(CommandManager.literal("set")
						.then(CommandManager.argument("valor", FloatArgumentType.floatArg(0.0f, 1.0f))
								.executes(ctx -> {
									float value = FloatArgumentType.getFloat(ctx, "valor");
									IncursionManager.setCloseness(ctx.getSource().getServer(), value);
									ctx.getSource().sendFeedback(() -> Text.literal("Proximidade da Terra 2: " + value), false);
									return 1;
								})))
				.then(CommandManager.literal("missil").executes(ctx -> {
					ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
					IncursionManager.spawnMissileNear(player);
					return 1;
				}))
				.then(CommandManager.literal("corromper").executes(ctx -> {
					ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
					CorruptionHelper.seed(player.getServerWorld(), player.getBlockPos(), 10, 4);
					return 1;
				}))
				.then(CommandManager.literal("energia").executes(ctx -> {
					PowerManager.refill(ctx.getSource().getPlayerOrThrow());
					return 1;
				})));
	}
}
