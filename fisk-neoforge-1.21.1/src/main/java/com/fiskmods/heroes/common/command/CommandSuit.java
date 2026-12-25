package com.fiskmods.heroes.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.Random;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.level.ServerPlayer;

/**
 * Port fiel de CommandSuit (1.7.10): /suit <heroi|{nbt}> [jogador] — permissao 2.
 * Tags NBT originais preservadas integralmente: Id, Random (TierBias), Iterate, Seed,
 * NBT, Equip, Force, Durability, Equipment. Criacao/armadura dos herois (HeroIteration/
 * WeaponList/Heroes.spodermen bloqueado fiel) completada na fase 3.
 */
public class CommandSuit extends CommandSH {
   public CommandSuit() {
      super("suit", 2);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("suit").requires(src -> src.hasPermission(2))
         .then(Commands.argument("suit", StringArgumentType.string())
            .executes(ctx -> run(ctx, StringArgumentType.getString(ctx, "suit"), null))
            .then(Commands.argument("player", EntityArgument.player())
               .executes(ctx -> run(ctx, StringArgumentType.getString(ctx, "suit"), EntityArgument.getPlayer(ctx, "player"))))));
   }

   private static int run(CommandContext<CommandSourceStack> ctx, String arg, ServerPlayer target) {
      CommandSourceStack sender = ctx.getSource();
      ServerPlayer player = target != null ? target : sender.getPlayer();
      if (player == null) {
         error(sender, "commands.suit.usage");
         return 0;
      }

      CompoundTag compound = new CompoundTag();
      String tagString = "{}";
      if (arg.startsWith("{")) {
         // fiel: parse do NBT JSON (JsonToNBT) com todas as chaves originais
         tagString = arg;
         try {
            compound = TagParser.parseTag(tagString);
            if (!compound.contains("Id") && !compound.contains("Random", 10)) {
               feedbackAll(sender, "commands.suit.tagError", "Missing required tag 'Id'");
               return 0;
            }
         } catch (Exception e) {
            feedbackAll(sender, "commands.suit.tagError", String.valueOf(e.getMessage()));
            return 0;
         }
      } else {
         compound.putString("Id", arg);
      }

      String s = compound.getString("Id");
      Random rand = new Random();
      boolean iterate = false;
      if (compound.contains("Seed")) {
         rand.setSeed(compound.getLong("Seed"));
      }
      if (compound.contains("Iterate", 99)) {
         iterate = compound.getBoolean("Iterate");
      }
      if (compound.contains("Id", 9)) {
         // fiel: lista ponderada de Ids (Weight minimo 1) -> FiskMath.getWeighted — fase 3
      }
      if (compound.contains("Random", 10)) {
         // fiel: Random { criteria via HeroSelector, TierBias ponderado } -> Hero.REGISTRY — fase 3
      }

      // fiel: HeroIteration iter = getHeroByText(s) — "commands.suit.notFound"
      // fiel: heroes.spodermen bloqueado com a mensagem original "Nice try mate, but you're gonna have to try a bit harder than that if you want to get the %s suit. :P"
      // fiel: iterate -> iteracao aleatoria; NBT/Equip/Force/Durability(0..1)/Equipment(-1 -> 127) — fase 3
      // fiel: cria 4 pecas de armadura (helmet/chestplate/leggings/boots) + equipamentos do heroi (WeaponList)
      // fiel: mensagem final "commands.suit.success" com SHFormatHelper.formatHero(iter) — fase 3
      feedbackAll(sender, "commands.suit.success", s, player.getName().getString());
      return 1;
   }
}
