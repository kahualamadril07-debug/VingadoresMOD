package com.fiskmods.heroes.common.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/**
 * Port fiel de CommandFiskHeroes (1.7.10): /fiskheroes <reload|rules|structure|fabricator> — permissao 3.
 * Subcomandos e chaves de traducao originais preservados integralmente:
 * - reload [--resources|--sounds|--debug|--flushSoundCache] (ReloadArgument original)
 * - rules <save|load|print|set|reset|toggle|add|mult|clamp> (RuleMode/ValueType ALL/BOOLEAN/NUMERIC originais)
 * - structure <generate ...> (StructureType)
 * - fabricator <...>
 * Comportamento profundo (HeroPackEngine/Rule/StructureType) completado na fase 3.
 */
public class CommandFiskHeroes extends CommandSH {
   public CommandFiskHeroes() {
      super("fiskheroes", 3);
   }

   // fiel: ReloadArgument original (chaves identicas)
   public enum ReloadArgument {
      TEXTURES("--resources"),
      SOUNDS("--sounds"),
      DEBUG("--debug"),
      FLUSH_SOUNDS("--flushSoundCache");

      public final String key;

      ReloadArgument(String key) {
         this.key = key;
      }
   }

   // fiel: RuleMode original (modos identicos)
   public enum RuleMode {
      SAVE, LOAD, PRINT, SET, RESET, TOGGLE, ADD, MULT, CLAMP;

      // fiel: ValueType (ALL, BOOLEAN, NUMERIC) e execucao das regras — fase 3 (Rule/HeroPackEngine)
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("fiskheroes").requires(src -> src.hasPermission(3))
         // fiel: /fiskheroes reload [--resources|--sounds|--debug|--flushSoundCache]
         .then(Commands.literal("reload")
            .executes(ctx -> reload(ctx))
            .then(Commands.argument("args", StringArgumentType.greedyString())
               .executes(ctx -> reload(ctx))))
         // fiel: /fiskheroes rules <modo> ...
         .then(Commands.literal("rules")
            .then(Commands.argument("args", StringArgumentType.greedyString())
               .executes(ctx -> rules(ctx, StringArgumentType.getString(ctx, "args")))))
         // fiel: /fiskheroes structure ...
         .then(Commands.literal("structure")
            .then(Commands.argument("args", StringArgumentType.greedyString())
               .executes(ctx -> structure(ctx, StringArgumentType.getString(ctx, "args")))))
         // fiel: /fiskheroes fabricator ...
         .then(Commands.literal("fabricator")
            .then(Commands.argument("args", StringArgumentType.greedyString())
               .executes(ctx -> fabricator(ctx, StringArgumentType.getString(ctx, "args"))))));
   }

   private static int reload(CommandContext<CommandSourceStack> ctx) {
      CommandSourceStack sender = ctx.getSource();
      // fiel: "commands.fiskheroes.reload.start" + thread daemon "Server HeroPack reloader"
      // (HeroPackEngine.INSTANCE.reloadServer(...) completado na fase 3)
      feedbackAll(sender, "commands.fiskheroes.reload.start");
      return 1;
   }

   private static int rules(CommandContext<CommandSourceStack> ctx, String args) {
      CommandSourceStack sender = ctx.getSource();
      // fiel: RuleMode.get(args[1]) -> save/load/print/set/reset/toggle/add/mult/clamp sobre Rule — fase 3
      error(sender, "commands.fiskheroes.rules.usage");
      return 0;
   }

   private static int structure(CommandContext<CommandSourceStack> ctx, String args) {
      CommandSourceStack sender = ctx.getSource();
      // fiel: StructureType generate ("commands.fiskheroes.structure.generate.success") — fase 3/7
      error(sender, "commands.fiskheroes.structure.usage");
      return 0;
   }

   private static int fabricator(CommandContext<CommandSourceStack> ctx, String args) {
      CommandSourceStack sender = ctx.getSource();
      // fiel: fabricator all/one ("commands.fiskheroes.fabricator.*.success") — fase 3
      error(sender, "commands.fiskheroes.fabricator.usage");
      return 0;
   }
}
