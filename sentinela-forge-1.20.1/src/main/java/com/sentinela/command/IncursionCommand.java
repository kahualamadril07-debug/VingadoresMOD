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
