package com.fiskmods.heroes.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Port fiel de CommandForceSlow (1.7.10): /forceslow <amount -2.0..2.0> — permissao 3.
 * TickrateHandler.forceSlow + MessageForceSlow (fase 7 — rede) recebem o valor fiel.
 */
public class CommandForceSlow extends CommandSH {
   public CommandForceSlow() {
      super("forceslow", 3);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("forceslow").requires(src -> src.hasPermission(3))
         .then(Commands.argument("amount", DoubleArgumentType.doubleArg(-2.0, 2.0))
            .executes(ctx -> run(ctx, DoubleArgumentType.getDouble(ctx, "amount")))));
   }

   private static int run(CommandContext<CommandSourceStack> ctx, double amount) {
      CommandSourceStack sender = ctx.getSource();
      float f = (float)amount;
      int i = Math.round(f * 100.0F);
      f = i * 0.01F;
      com.fiskmods.heroes.common.event.TickrateHandler.INSTANCE.forceSlow = f;
      com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToAll(new com.fiskmods.heroes.common.network.MessageForceSlow(f));
      MutableComponent component = Component.translatable("commands.forceslow.success." + (i > 0 ? "on" : "off"))
         .withStyle(i > 0 ? ChatFormatting.GREEN : ChatFormatting.RED);
      sender.getServer().getPlayerList().broadcastSystemMessage(
         Component.translatable("commands.forceslow.success", component, Math.round(f * 100.0F)).withStyle(ChatFormatting.GOLD), false);
      return 1;
   }
}
