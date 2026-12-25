package com.fiskmods.heroes.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * Port fiel de CommandHeroPacks (1.7.10): /heropacks <list|marketplace|license> — permissao 3,
 * registrado apenas em servidor dedicado (condicao fiel do original: event.getServer().isDedicatedServer()).
 * Chaves de traducao originais preservadas integralmente (commands.heropacks.*).
 * HeroPackLoader/Marketplace/PackReference completados na fase 3/7.
 */
public class CommandHeroPacks extends CommandSH {
   public CommandHeroPacks() {
      super("heropacks", 3);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("heropacks").requires(src -> src.hasPermission(3))
         // fiel: /heropacks list
         .then(Commands.literal("list")
            .executes(ctx -> list(ctx)))
         // fiel: /heropacks marketplace [query]
         .then(Commands.literal("marketplace")
            .executes(ctx -> marketplace(ctx, ""))
            .then(Commands.literal("query")
               .executes(ctx -> marketplace(ctx, "query"))))
         // fiel: /heropacks license <agree|deny> (somente console do servidor — fiel ao original)
         .then(Commands.literal("license")
            .then(Commands.argument("response", StringArgumentType.word())
               .executes(ctx -> license(ctx, StringArgumentType.getString(ctx, "response"))))));
   }

   private static int list(CommandContext<CommandSourceStack> ctx) {
      CommandSourceStack sender = ctx.getSource();
      // fiel: lista de packs (PackReference ordenado por marketplace/domain) — HeroPackLoader na fase 3
      feedback(sender, "commands.heropacks.list.none");
      return 1;
   }

   private static int marketplace(CommandContext<CommandSourceStack> ctx, String sub) {
      CommandSourceStack sender = ctx.getSource();
      // fiel: marketplace query (RemoteMarketplace) — fase 7
      feedback(sender, "commands.heropacks.marketplace.query.start");
      return 1;
   }

   private static int license(CommandContext<CommandSourceStack> ctx, String response) {
      CommandSourceStack sender = ctx.getSource();
      if (!sender.isPlayer()) {
         if (!"agree".equals(response) && !"deny".equals(response)) {
            sender.sendSystemMessage(Component.literal("/heropacks license <agree|deny>"));
         } else {
            // fiel: ((ServerMarketplaceHandler)FiskHeroes.proxy.getMarketplaceHandler()).respond("agree".equals(args[1])) — fase 7
            feedback(sender, "commands.heropacks.license." + ("agree".equals(response) ? "agree" : "deny"));
         }
         return 1;
      }
      error(sender, "commands.heropacks.usage");
      return 0;
   }
}
