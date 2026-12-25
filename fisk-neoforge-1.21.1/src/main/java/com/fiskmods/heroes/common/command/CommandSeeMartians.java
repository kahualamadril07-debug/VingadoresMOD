package com.fiskmods.heroes.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

/**
 * Port fiel de CommandSeeMartians (1.7.10): /seemartians <true|false> [jogador] — permissao 2.
 * Vars.PENETRATE_MARTIAN_INVIS (fase 3) recebe o valor fiel.
 */
public class CommandSeeMartians extends CommandSH {
   public CommandSeeMartians() {
      super("seemartians", 2);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("seemartians").requires(src -> src.hasPermission(2))
         .then(Commands.argument("value", BoolArgumentType.bool())
            .executes(ctx -> run(ctx, BoolArgumentType.getBool(ctx, "value"), null))
            .then(Commands.argument("player", EntityArgument.player())
               .executes(ctx -> run(ctx, BoolArgumentType.getBool(ctx, "value"), EntityArgument.getPlayer(ctx, "player"))))));
   }

   private static int run(CommandContext<CommandSourceStack> ctx, boolean flag, ServerPlayer target) {
      CommandSourceStack sender = ctx.getSource();
      ServerPlayer player = target != null ? target : sender.getPlayer();
      if (player == null) {
         error(sender, "commands.seemartians.usage");
         return 0;
      }
      // fiel: Vars.PENETRATE_MARTIAN_INVIS.set(player, flag).sync() — Vars na fase 3
      if (player != sender.getPlayer()) {
         feedbackAll(sender, "commands.seemartians.success.other", player.getName().getString(), flag);
      } else {
         feedbackAll(sender, "commands.seemartians.success.self", flag);
      }
      return 1;
   }
}
