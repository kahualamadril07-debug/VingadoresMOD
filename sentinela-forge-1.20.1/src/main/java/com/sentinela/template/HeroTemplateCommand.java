package com.sentinela.template;

import com.mojang.brigadier.CommandDispatcher;
import com.sentinela.net.Payloads;
import com.sentinela.net.TemplateOpenPayload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

/**
 * TODO TEMPLATE: comandos de desenvolvedor do sistema de capacetes.
 *
 *   /herotemplate menu   -> reabre o menu na hora (só teste)
 *   /herotemplate reset  -> faz o menu abrir de novo no próximo login (só teste)
 *
 * NÃO são comandos de gameplay; não entregam itens nem heróis.
 */
public final class HeroTemplateCommand {
	private HeroTemplateCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("herotemplate")
				// So OP/criador pode usar (mesma trava do /incursao).
				.requires(source -> source.hasPermission(2))
				.then(Commands.literal("menu").executes(ctx -> {
					ServerPlayer player;
					try {
						player = ctx.getSource().getPlayerOrException();
					} catch (Exception e) {
						ctx.getSource().sendFailure(Component.literal("So funciona para jogadores."));
						return 0;
					}
					Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TemplateOpenPayload());
					return 1;
				}))
				.then(Commands.literal("reset").executes(ctx -> {
					ServerPlayer player;
					try {
						player = ctx.getSource().getPlayerOrException();
					} catch (Exception e) {
						ctx.getSource().sendFailure(Component.literal("So funciona para jogadores."));
						return 0;
					}
					PlayerHeroData.resetMenu(player);
					ctx.getSource().sendSuccess(() -> Component.literal("Menu template reabre no proximo login."), true);
					return 1;
				})));
	}
}
