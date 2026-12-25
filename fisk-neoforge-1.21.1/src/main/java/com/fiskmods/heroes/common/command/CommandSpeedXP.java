package com.fiskmods.heroes.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

/**
 * Port fiel de CommandSpeedXP (1.7.10): /speedxp <quantidade>[l] [jogador] — permissao 2.
 * Sufijo l/L = niveis de speed (comportamento fiel preservado); DataManager na fase 3.
 */
public class CommandSpeedXP extends CommandSH {
   public CommandSpeedXP() {
      super("speedxp", 2);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("speedxp").requires(src -> src.hasPermission(2))
         .then(Commands.argument("amount", StringArgumentType.word())
            .executes(ctx -> run(ctx, StringArgumentType.getString(ctx, "amount"), null))
            .then(Commands.argument("player", EntityArgument.player())
               .executes(ctx -> run(ctx, StringArgumentType.getString(ctx, "amount"), EntityArgument.getPlayer(ctx, "player"))))));
   }

   private static int run(CommandContext<CommandSourceStack> ctx, String s, ServerPlayer target) {
      CommandSourceStack sender = ctx.getSource();
      boolean level = s.endsWith("l") || s.endsWith("L");
      if (level && s.length() > 1) {
         s = s.substring(0, s.length() - 1);
      }
      int amount;
      try {
         amount = Integer.parseInt(s);
      } catch (NumberFormatException e) {
         error(sender, "commands.speedxp.usage");
         return 0;
      }
      boolean negative = amount < 0;
      if (negative) {
         amount *= -1;
      }
      ServerPlayer player = target != null ? target : sender.getPlayer();
      if (player == null) {
         error(sender, "commands.speedxp.usage");
         return 0;
      }
      if (level) {
         // fiel: DataManager.addSpeedExperienceLevel(player, +/-amount) — fase 3
         if (negative) {
            feedbackAll(sender, "commands.speedxp.success.negative.levels", amount, player.getName().getString());
         } else {
            feedbackAll(sender, "commands.speedxp.success.levels", amount, player.getName().getString());
         }
      } else {
         if (negative) {
            error(sender, "commands.speedxp.failure.widthdrawXp");
            return 0;
         }
         // fiel: DataManager.addSpeedExperience(player, amount) — fase 3
         feedbackAll(sender, "commands.speedxp.success", amount, player.getName().getString());
      }
      return 1;
   }
}
