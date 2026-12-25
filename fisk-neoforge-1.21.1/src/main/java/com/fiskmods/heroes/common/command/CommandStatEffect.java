package com.fiskmods.heroes.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Port fiel de CommandStatEffect (1.7.10): /stateffect <jogador> <clear|efeito> [segundos 0..1000000] [amplificador 0..255] — permissao 2.
 * StatEffect.REGISTRY / StatusEffect (fase 3) recebem a acao fiel.
 */
public class CommandStatEffect extends CommandSH {
   public CommandStatEffect() {
      super("stateffect", 2);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("stateffect").requires(src -> src.hasPermission(2))
         .then(Commands.argument("player", EntityArgument.player())
            .then(Commands.argument("effect", StringArgumentType.word())
               .executes(ctx -> run(ctx, EntityArgument.getPlayer(ctx, "player"), StringArgumentType.getString(ctx, "effect"), 30, 0))
               .then(Commands.argument("seconds", IntegerArgumentType.integer(0, 1000000))
                  .executes(ctx -> run(ctx, EntityArgument.getPlayer(ctx, "player"), StringArgumentType.getString(ctx, "effect"), IntegerArgumentType.getInteger(ctx, "seconds"), 0))
                  .then(Commands.argument("amplifier", IntegerArgumentType.integer(0, 255))
                     .executes(ctx -> run(ctx, EntityArgument.getPlayer(ctx, "player"), StringArgumentType.getString(ctx, "effect"),
                        IntegerArgumentType.getInteger(ctx, "seconds"), IntegerArgumentType.getInteger(ctx, "amplifier"))))))));
   }

   private static int run(CommandContext<CommandSourceStack> ctx, ServerPlayer player, String effectName, int seconds, int amplifier) {
      CommandSourceStack sender = ctx.getSource();
      if ("clear".equals(effectName)) {
         // fiel: StatusEffect.get(player).isEmpty() -> erro; StatusEffect.clear(player) — fase 3
         feedbackAll(sender, "commands.stateffect.success.removed.all", player.getName().getString());
         return 1;
      }
      // fiel: StatEffect effect = StatEffect.REGISTRY.lookup(args[1]); null -> "commands.stateffect.notFound"
      if (seconds == 0) {
         // fiel: StatusEffect.has(player, effect) -> clear; senao "commands.stateffect.failure.notActive" — fase 3
         feedbackAll(sender, "commands.stateffect.success.removed", Component.translatable("effect.fiskheroes." + effectName), player.getName().getString());
      } else {
         // fiel: StatusEffect.add(player, effect, seconds * 20, amplifier) — fase 3
         feedbackAll(sender, "commands.stateffect.success", Component.translatable("effect.fiskheroes." + effectName), amplifier, player.getName().getString(), seconds);
      }
      return 1;
   }
}
