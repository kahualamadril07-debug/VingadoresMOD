// Port integral de CommandFiskHeroes (1.7.10, 587 linhas) — /fiskheroes reload|rules|structure|fabricator.
// NOTA (1.21.1): ICommand/WrongUsageException viram arvore Brigadier (mesmas sub-acoes/chaves); erros =
// CommandSyntaxException via marcador CommandExceptionType. Adaptacoes: MissingInfo do port expoe
// installation.domain/removalReason (original: domain/reason); MessageMarketplaceMissing adiado (rede F7);
// a checagem de geracao usa gerador/dimensao (flat/surface) sem a flag de features do WorldInfo;
// CommandSyntaxException dos executores de regra nao vira RuntimeException (mantem a mensagem traduzida);
// structure generate adiado p/ o lote do sistema de estruturas (apos as checagens fiéis, falha com a
// chave commands.fiskheroes.structure.generate.failure).
package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.FiskHeroesCore;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRegistry;
import com.fiskmods.heroes.common.world.structure.StructureLocator;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.pack.exception.HeroPackMarketplaceException;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.storage.LevelResource;

public class CommandFiskHeroes extends CommandSH {
   // NOTA 1.21.1: CommandExceptionType e marcador vazio; CommandSyntaxException(type, Message) de 2 args
   private static final CommandExceptionType ERROR_TYPE = new CommandExceptionType() {
   };

   private static CommandSyntaxException syntaxError(Component message) {
      return new CommandSyntaxException(ERROR_TYPE, message);
   }

   public CommandFiskHeroes() {
      super("fiskheroes", 3);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("fiskheroes").requires(src -> src.hasPermission(3))
         // fiel: /fiskheroes reload [--resources|--sounds|--debug|--flushSoundCache]
         .then(Commands.literal("reload")
            .executes(ctx -> reload(ctx, ""))
            .then(Commands.argument("args", StringArgumentType.greedyString())
               .suggests((ctx, builder) -> suggest(builder, Arrays.asList(ReloadArgument.NAMES)))
               .executes(ctx -> reload(ctx, StringArgumentType.getString(ctx, "args")))))
         // fiel: /fiskheroes rules <save|load|print|set|reset|toggle|add|mult|clamp> ...
         .then(Commands.literal("rules")
            .then(Commands.literal("save")
               .then(Commands.argument("key", StringArgumentType.word())
                  .executes(ctx -> rules(ctx, "save", StringArgumentType.getString(ctx, "key")))))
            .then(Commands.literal("load")
               .then(Commands.argument("ruleset", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, RuleHandler.getKeys()))
                  .executes(ctx -> rules(ctx, "load", StringArgumentType.getString(ctx, "ruleset")))))
            .then(Commands.literal("print")
               .then(Commands.argument("rule", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, ruleKeys(RuleMode.PRINT.valueType)))
                  .executes(ctx -> rules(ctx, "print", StringArgumentType.getString(ctx, "rule")))))
            .then(Commands.literal("set")
               .then(Commands.argument("rule", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, ruleKeys(RuleMode.SET.valueType)))
                  .then(Commands.argument("value", StringArgumentType.word())
                     .suggests((ctx, builder) -> suggestBooleanValues(builder, RuleMode.SET.valueType, ctx))
                     .executes(ctx -> rules(ctx, "set", StringArgumentType.getString(ctx, "rule"), StringArgumentType.getString(ctx, "value"))))))
            .then(Commands.literal("reset")
               .then(Commands.argument("rule", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, ruleKeys(RuleMode.RESET.valueType)))
                  .executes(ctx -> rules(ctx, "reset", StringArgumentType.getString(ctx, "rule")))))
            .then(Commands.literal("toggle")
               .then(Commands.argument("rule", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, ruleKeys(RuleMode.TOGGLE.valueType)))
                  .executes(ctx -> rules(ctx, "toggle", StringArgumentType.getString(ctx, "rule")))))
            .then(Commands.literal("add")
               .then(Commands.argument("rule", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, ruleKeys(RuleMode.ADD.valueType)))
                  .then(Commands.argument("value", StringArgumentType.word())
                     .suggests((ctx, builder) -> suggestBooleanValues(builder, RuleMode.ADD.valueType, ctx))
                     .executes(ctx -> rules(ctx, "add", StringArgumentType.getString(ctx, "rule"), StringArgumentType.getString(ctx, "value"))))))
            .then(Commands.literal("mult")
               .then(Commands.argument("rule", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, ruleKeys(RuleMode.MULT.valueType)))
                  .then(Commands.argument("value", StringArgumentType.word())
                     .suggests((ctx, builder) -> suggestBooleanValues(builder, RuleMode.MULT.valueType, ctx))
                     .executes(ctx -> rules(ctx, "mult", StringArgumentType.getString(ctx, "rule"), StringArgumentType.getString(ctx, "value"))))))
            .then(Commands.literal("clamp")
               .then(Commands.argument("rule", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, ruleKeys(RuleMode.CLAMP.valueType)))
                  .then(Commands.argument("value", StringArgumentType.word())
                     .then(Commands.argument("value2", StringArgumentType.word())
                        .executes(ctx -> rules(
                           ctx,
                           "clamp",
                           StringArgumentType.getString(ctx, "rule"),
                           StringArgumentType.getString(ctx, "value"),
                           StringArgumentType.getString(ctx, "value2")
                        )))))))
         // fiel: /fiskheroes structure locate|generate <type> [*] [x z]
         .then(Commands.literal("structure")
            .then(Commands.literal("locate")
               .then(Commands.argument("type", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, List.of(StructureType.NAMES)))
                  .executes(ctx -> structureLocate(ctx, StringArgumentType.getString(ctx, "type"), Integer.MAX_VALUE))
                  .then(Commands.argument("range", IntegerArgumentType.integer())
                     .executes(ctx -> structureLocate(ctx, StringArgumentType.getString(ctx, "type"), IntegerArgumentType.getInteger(ctx, "range"))))))
            .then(Commands.literal("generate")
               .then(Commands.argument("type", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, List.of(StructureType.NAMES)))
                  .executes(ctx -> structureGenerate(ctx, StringArgumentType.getString(ctx, "type"), null, null))
                  .then(Commands.argument("x", StringArgumentType.word())
                     .then(Commands.argument("z", StringArgumentType.word())
                        .executes(ctx -> structureGenerate(
                           ctx, StringArgumentType.getString(ctx, "type"), StringArgumentType.getString(ctx, "x"), StringArgumentType.getString(ctx, "z")
                        )))))))
         // fiel: /fiskheroes fabricator give|take <node|*> [player]
         .then(Commands.literal("fabricator")
            .then(Commands.literal("give")
               .then(Commands.argument("node", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, FabricatorRegistry.map().keySet()))
                  .executes(ctx -> fabricator(ctx, true))
                  .then(Commands.argument("player", EntityArgument.player())
                     .executes(ctx -> fabricator(ctx, true)))))
            .then(Commands.literal("take")
               .then(Commands.argument("node", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, FabricatorRegistry.map().keySet()))
                  .executes(ctx -> fabricator(ctx, false))
                  .then(Commands.argument("player", EntityArgument.player())
                     .executes(ctx -> fabricator(ctx, false)))))));
   }

   // fiel: tab-complete func_71516_a (sugestoes por lista)
   private static CompletableFuture<Suggestions> suggest(SuggestionsBuilder builder, Iterable<String> values) {
      for (String value : values) {
         builder.suggest(value);
      }

      return builder.buildFuture();
   }

   private static Iterable<String> ruleKeys(ValueType valueType) {
      return Rule.REGISTRY.getKeys(r -> valueType.applicable.test(r.getType()));
   }

   // fiel: tab-complete VALUE (true/false apenas p/ regras booleanas aplicaveis ao modo)
   private static CompletableFuture<Suggestions> suggestBooleanValues(SuggestionsBuilder builder, ValueType valueType, CommandContext<CommandSourceStack> ctx) {
      Rule rule = Rule.getFromName(StringArgumentType.getString(ctx, "rule"));
      if (rule != null && rule.ofType(Boolean.class) && valueType.applicable.test(rule.getType())) {
         builder.suggest("true");
         builder.suggest("false");
      }

      return builder.buildFuture();
   }

   // fiel: branch "reload" (flags --resources/--sounds/--debug/--flushSoundCache em qualquer subconjunto)
   private static int reload(CommandContext<CommandSourceStack> ctx, String argsString) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Set<ReloadArgument> set = new HashSet<>();
      if (!argsString.isEmpty()) {
         for (String token : argsString.split(" ")) {
            boolean known = false;

            for (ReloadArgument arg : ReloadArgument.values()) {
               if (arg.key.equals(token)) {
                  set.add(arg);
                  known = true;
                  break;
               }
            }

            if (!known) {
               throw syntaxError(Component.translatable("commands.fiskheroes.reload.unknown", token));
            }
         }
      }

      File serverDir = sender.getServer().getWorldPath(LevelResource.ROOT).toFile();
      Thread thread = new Thread(
         () -> {
            try {
               boolean flushSoundCache = set.contains(ReloadArgument.FLUSH_SOUNDS);
               int i = HeroPackEngine.INSTANCE
                  .reloadServer(
                     HeroPackEngine.ResourceReloadScope.get(
                        set.contains(ReloadArgument.TEXTURES), flushSoundCache || set.contains(ReloadArgument.SOUNDS)
                     ),
                     flushSoundCache,
                     serverDir
                  );
               if (HeroPackEngine.getWarnings().isEmpty()) {
                  feedbackAll(sender, "commands.fiskheroes.reload.success", i);
               } else {
                  feedbackAll(sender, "commands.fiskheroes.reload.success.error", i, HeroPackEngine.getWarnings().size());
                  HeroPackEngine.logWarnings(sender::sendSystemMessage, set.contains(ReloadArgument.DEBUG), true);
               }
            } catch (HeroPackException e) {
               e.logError(sender::sendSystemMessage);
               e.printStackTrace();
            }

            if (!HeroPackEngine.getMissingMarketplacePacks().isEmpty()) {
               if (sender.getServer().isDedicatedServer()) {
                  BiConsumer<Component, ChatFormatting> warn = (c, color) -> sender.sendSystemMessage(style((MutableComponent)c, t -> t.withColor(color)));

                  for (HeroPackMarketplaceException.MissingInfo info : HeroPackEngine.getMissingMarketplacePacks()) {
                     // NOTA: MissingInfo do port expoe installation.domain/removalReason (original: domain/reason)
                     if (info.removalReason != null) {
                        warn.accept(
                           Component.translatable("commands.fiskheroes.reload.error.marketplace.reason", info.installation.domain), ChatFormatting.RED
                        );
                        warn.accept(Component.literal(info.removalReason), ChatFormatting.DARK_RED);
                     } else {
                        warn.accept(Component.translatable("commands.fiskheroes.reload.error.marketplace", info.installation.domain), ChatFormatting.RED);
                     }

                     warn.accept(
                        Component.translatable("commands.fiskheroes.reload.error.marketplace.prompt", info.installation.domain), ChatFormatting.RED
                     );
                  }
               } else if (sender.getEntity() instanceof ServerPlayer) {
                  // NOTA: MessageMarketplaceMissing via SHNetworkManager adiado (rede F7)
               }

               HeroPackEngine.getMissingMarketplacePacks().clear();
            }
         },
         "Server HeroPack reloader"
      );
      feedbackAll(sender, "commands.fiskheroes.reload.start");
      thread.setDaemon(true);
      thread.start();
      return 1;
   }

   // fiel: branch "rules" (validacao de modo/tipo + execucao; a arvore Brigadier garante a contagem de args)
   private static int rules(CommandContext<CommandSourceStack> ctx, String modeName, String... rest) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      RuleMode mode = RuleMode.get(modeName);
      if (mode.argTypes.length > 0 && mode.argTypes[0] == ArgType.RULE) {
         Rule rule = Rule.getFromName(rest[0]);
         if (rule != null && !mode.valueType.applicable.test(rule.getType())) {
            throw syntaxError(
               Component.translatable("commands.fiskheroes.rules.unsupported." + mode.valueType.name().toLowerCase(Locale.ROOT), mode)
            );
         }
      }

      String[] args = new String[rest.length + 2];
      args[0] = "rules";
      args[1] = modeName;
      System.arraycopy(rest, 0, args, 2, rest.length);

      try {
         mode.execute(sender, args);
      } catch (CommandSyntaxException e) {
         throw e;
      } catch (RuntimeException e) {
         throw e;
      } catch (Exception e) {
         throw new RuntimeException(e);
      }

      return 1;
   }

   // fiel: branch "structure locate" (tipo, *, range opcional)
   private static int structureLocate(CommandContext<CommandSourceStack> ctx, String typeName, int range) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      StructureType type = StructureType.get(typeName);
      boolean targetAll = "*".equals(typeName);
      if (type == null && !targetAll) {
         throw syntaxError(Component.translatable("commands.fiskheroes.structure.unknown", typeName));
      }

      Level level = sender.getLevel();
      BlockPos pos = BlockPos.containing(sender.getPosition()); // NOTA: getPosition() retorna Vec3 no 1.21.1
      int x = pos.getX();
      int z = pos.getZ();
      // fiel: terrain != FLAT && isMapFeaturesEnabled && isSurfaceWorld — aproximacao 1.21.1 (gerador/dimensao)
      if (!generatesStructures(level)) {
         throw syntaxError(Component.translatable("commands.fiskheroes.structure.locate.doesNotGenerate", typeName));
      }

      StructureLocator.locate(sender, type, targetAll, range, x, z, 10000);
      return 1;
   }

   private static boolean generatesStructures(Level level) {
      return level.dimension() == Level.OVERWORLD
         && !(level.getChunkSource() instanceof ServerChunkCache cache && cache.getGenerator() instanceof FlatLevelSource);
   }

   // fiel: branch "structure generate" (checagens fiéis; geracao pendente do lote do sistema de estruturas)
   private static int structureGenerate(CommandContext<CommandSourceStack> ctx, String typeName, String xArg, String zArg) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      StructureType type = StructureType.get(typeName);
      if (type == null) {
         throw syntaxError(Component.translatable("commands.fiskheroes.structure.unknown", typeName));
      }

      Level level = sender.getLevel();
      BlockPos pos = BlockPos.containing(sender.getPosition()); // NOTA: getPosition() retorna Vec3 no 1.21.1
      int x = pos.getX();
      int z = pos.getZ();
      if (xArg != null) {
         x = Mth.floor(parseCoordinate(x, xArg));
         z = Mth.floor(parseCoordinate(z, zArg));
      }

      if (!level.isLoaded(new BlockPos(x, 64, z))) {
         throw syntaxError(Component.translatable("commands.fiskheroes.structure.generate.outOfWorld", "generate"));
      }

      // NOTA: StructureGenerator.generateStructure pendente do lote do sistema de estruturas
      throw syntaxError(Component.translatable("commands.fiskheroes.structure.generate.failure"));
   }

   // fiel: func_110666_a (coordenada "~relativa" ou absoluta)
   private static double parseCoordinate(double base, String arg) throws CommandSyntaxException {
      if (arg.startsWith("~")) {
         String rel = arg.substring(1);
         return base + (rel.isEmpty() ? 0.0 : parseCoordinateNumber(rel));
      }

      return parseCoordinateNumber(arg);
   }

   private static double parseCoordinateNumber(String s) throws CommandSyntaxException {
      try {
         return Double.parseDouble(s);
      } catch (NumberFormatException e) {
         throw syntaxError(Component.translatable("commands.generic.num.invalid"));
      }
   }

   // fiel: branch "fabricator give|take" [player]
   private static int fabricator(CommandContext<CommandSourceStack> ctx, boolean give) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      String nodeName = StringArgumentType.getString(ctx, "node");
      ServerPlayer player = resolvePlayer(ctx);
      FabricatorNode node;
      try {
         node = CommandSH.getOrAll(nodeName, FabricatorRegistry::get, "commands.fiskheroes.fabricator.unknownNode");
      } catch (IllegalArgumentException e) {
         throw syntaxError(Component.translatable(e.getMessage()));
      }

      FabricatorData data = FabricatorData.get(player);
      if (node == null) {
         data.clear();
         if (give) {
            for (FabricatorNode n : FabricatorRegistry.nodes()) {
               unlock(player, data, n, false);
            }
         }

         feedbackAll(sender, "commands.fiskheroes.fabricator." + (give ? "give" : "take") + ".success.all", player.getName().getString());
         return 1;
      }

      FabricatorData.NodeEntry e = node.get(player);
      if (give == e.isUnlocked()) {
         throw syntaxError(
            Component.translatable(
               "commands.fiskheroes.fabricator." + (give ? "alreadyHave" : "dontHave"), player.getName().getString(), nodeName
            )
         );
      }

      if (give) {
         unlock(player, data, node, true);
      } else {
         Multimap<String, FabricatorNode> map = HashMultimap.create();

         for (FabricatorNode n : FabricatorRegistry.nodes()) {
            n.requirements.forEach(parent -> map.put(parent, n));
         }

         remove(player, data, node, map);
      }

      Component component;
      if (node.getSuit() != null) {
         component = Component.literal(node.getLocalizedName());
      } else {
         component = node.getDisplayName();
      }

      feedbackAll(sender, "commands.fiskheroes.fabricator." + (give ? "give" : "take") + ".success.one", component, player.getName().getString());
      return 1;
   }

   // fiel: func_71521_c (getCommandSenderAsPlayer) quando o jogador nao e informado
   private static ServerPlayer resolvePlayer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
      try {
         return EntityArgument.getPlayer(ctx, "player");
      } catch (IllegalArgumentException e) {
         return ctx.getSource().getPlayer();
      }
   }

   // fiel: unlock original (desbloqueia node + pais recursivamente quando parents)
   private static void unlock(ServerPlayer player, FabricatorData data, FabricatorNode node, boolean parents) {
      if (parents) {
         for (String s : node.requirements) {
            FabricatorNode parent = FabricatorRegistry.get(s);
            if (parent != null) {
               unlock(player, data, parent, true);
            }
         }
      }

      FabricatorData.NodeEntry e = new FabricatorData.NodeEntry(node.getName(), true);
      node.getConditions().forEach(t -> e.criteria.put(t.key, t.minSuccessCount));
      data.put(node.getName(), e);
   }

   // fiel: remove original (remove node + dependentes recursivamente via mapa de pais)
   private static void remove(ServerPlayer player, FabricatorData data, FabricatorNode node, Multimap<String, FabricatorNode> map) {
      data.remove(node);
      map.get(node.getName()).forEach(t -> remove(player, data, t, map));
   }

   // fiel: ArgType original
   private enum ArgType {
      VALUE,
      RULE,
      RULESET,
      STRING;

      ArgType() {
      }
   }

   // fiel: ICommandExecutor original (sender -> CommandSourceStack)
   private interface ICommandExecutor {
      void execute(CommandSourceStack sender, String[] args) throws Exception;
   }

   // fiel: IRuleExecutor original
   private interface IRuleExecutor extends ICommandExecutor {
      void execute(CommandSourceStack sender, String[] args, Rule rule) throws Exception;

      @Override
      default void execute(CommandSourceStack sender, String[] args) throws Exception {
         Rule rule = Rule.getFromName(args[2]);
         if (rule == null) {
            throw syntaxError(Component.translatable("commands.fiskheroes.rules.unknown", args[2]));
         }

         this.execute(sender, args, rule);
      }
   }

   // fiel: IRuleOrAllExecutor original (getOrAll — "*" vira null; IllegalArgumentException do port vira erro de sintaxe)
   private interface IRuleOrAllExecutor extends IRuleExecutor {
      @Override
      default void execute(CommandSourceStack sender, String[] args) throws Exception {
         Rule rule;
         try {
            rule = CommandSH.getOrAll(args[2], Rule::getFromName, "commands.fiskheroes.rules.unknown");
         } catch (IllegalArgumentException e) {
            throw syntaxError(Component.translatable(e.getMessage()));
         }

         this.execute(sender, args, rule);
      }
   }

   // fiel: ReloadArgument original (chaves identicas + NAMES)
   private enum ReloadArgument {
      TEXTURES("--resources"),
      SOUNDS("--sounds"),
      DEBUG("--debug"),
      FLUSH_SOUNDS("--flushSoundCache");

      private static final String[] NAMES = new String[values().length];
      private final String key;

      ReloadArgument(String key) {
         this.key = key;
      }

      static {
         for (int i = 0; i < NAMES.length; i++) {
            NAMES[i] = values()[i].key;
         }
      }
   }

   // fiel: RuleMode original (executores identicos; CommandBase.func_152373_a -> CommandSH.feedbackAll)
   private enum RuleMode implements ICommandExecutor {
      SAVE(ValueType.ALL, (sender, args) -> {
         String key = args[2].toLowerCase(Locale.ROOT);

         try {
            RuleHandler.INSTANCE.save(sender.getLevel(), FiskHeroesCore.getSaveDir(), key);
            CommandSH.feedbackAll(sender, "commands.fiskheroes.rules.save.success", key + ".dat");
         } catch (IOException e) {
            e.printStackTrace();
            throw syntaxError(Component.translatable("commands.fiskheroes.rules.save.failure", key + ".dat", e.getMessage()));
         }
      }, ArgType.STRING),
      LOAD(ValueType.ALL, (sender, args) -> {
         String key = args[2].toLowerCase(Locale.ROOT);
         if (RuleHandler.INSTANCE.load(key)) {
            CommandSH.feedbackAll(sender, "commands.fiskheroes.rules.load.success", key);
         } else {
            throw syntaxError(Component.translatable("commands.fiskheroes.rules.load.unknown", key));
         }
      }, ArgType.RULESET),
      PRINT(ValueType.ALL, (IRuleOrAllExecutor)(sender, args, r) -> {
         if (r != null) {
            MutableComponent key = style(Component.literal(Rule.getNameFor(r)), t -> t.withColor(ChatFormatting.GREEN));
            MutableComponent value = style(Component.literal(String.valueOf(RuleHandler.getGlobal().get(r))), t -> t.withColor(ChatFormatting.YELLOW));
            MutableComponent message = style(
               Component.translatable("commands.fiskheroes.rules.print.entry", key, value), t -> t.withColor(ChatFormatting.DARK_GREEN)
            );
            sender.sendSystemMessage(message);
         } else {
            MutableComponent message = style(
               Component.translatable("commands.fiskheroes.rules.print.header"), t -> t.withColor(ChatFormatting.DARK_GREEN)
            );
            sender.sendSystemMessage(message);
            List<Rule> rules = Lists.newArrayList(Rule.REGISTRY);
            rules.sort((o1, o2) -> o1.delegate.name().compareTo(o2.delegate.name()));

            for (Rule rule : rules) {
               MutableComponent key = style(Component.literal(Rule.getNameFor(rule)), t -> t.withColor(ChatFormatting.GREEN));
               MutableComponent value = style(
                  Component.literal(String.valueOf(RuleHandler.getGlobal().get(rule))), t -> t.withColor(ChatFormatting.YELLOW)
               );
               MutableComponent entry = style(
                  Component.translatable("commands.fiskheroes.rules.print.entry", key, value), t -> t.withColor(ChatFormatting.DARK_GREEN)
               );
               sender.sendSystemMessage(entry);
            }
         }
      }, ArgType.RULE),
      SET(
         ValueType.ALL,
         (IRuleExecutor)(sender, args, rule) -> CommandSH
            .feedbackAll(
               sender,
               "commands.fiskheroes.rules.set.success",
               Rule.getNameFor(rule),
               RuleHandler.getGlobal().put(rule, rule.parse(sender, args[3]))
            ),
         ArgType.RULE,
         ArgType.VALUE
      ),
      RESET(
         ValueType.ALL,
         (IRuleOrAllExecutor)(sender, args, r) -> {
            if (r != null) {
               CommandSH.feedbackAll(
                  sender, "commands.fiskheroes.rules.reset.success", Rule.getNameFor(r), RuleHandler.getGlobal().put(r, r.defaultValue)
               );
            } else {
               for (Rule rule : Rule.REGISTRY) {
                  RuleHandler.getGlobal().put(rule, rule.defaultValue);
               }

               CommandSH.feedbackAll(sender, "commands.fiskheroes.rules.reset.all.success");
            }
         },
         ArgType.RULE
      ),
      TOGGLE(
         ValueType.BOOLEAN,
         (IRuleExecutor)(sender, args, rule) -> CommandSH
            .feedbackAll(
               sender,
               "commands.fiskheroes.rules.set.success",
               Rule.getNameFor(rule),
               RuleHandler.getGlobal().put(rule, !(Boolean)RuleHandler.getGlobal().get(rule))
            ),
         ArgType.RULE
      ),
      ADD(
         ValueType.NUMERIC,
         (IRuleExecutor)(sender, args, rule) -> CommandSH.feedbackAll(
            sender,
            "commands.fiskheroes.rules.set.success",
            Rule.getNameFor(rule),
            RuleHandler.getGlobal().put(rule, rule.add(RuleHandler.getGlobal().get(rule), rule.parse(sender, args[3])))
         ),
         ArgType.RULE,
         ArgType.VALUE
      ),
      MULT(
         ValueType.NUMERIC,
         (IRuleExecutor)(sender, args, rule) -> CommandSH.feedbackAll(
            sender,
            "commands.fiskheroes.rules.set.success",
            Rule.getNameFor(rule),
            RuleHandler.getGlobal().put(rule, rule.mult(RuleHandler.getGlobal().get(rule), rule.parse(sender, args[3])))
         ),
         ArgType.RULE,
         ArgType.VALUE
      ),
      CLAMP(
         ValueType.NUMERIC,
         (IRuleExecutor)(sender, args, rule) -> CommandSH.feedbackAll(
            sender,
            "commands.fiskheroes.rules.set.success",
            Rule.getNameFor(rule),
            RuleHandler
               .getGlobal()
               .put(rule, rule.clamp(RuleHandler.getGlobal().get(rule), rule.parse(sender, args[3]), rule.parse(sender, args[4])))
         ),
         ArgType.RULE,
         ArgType.VALUE,
         ArgType.VALUE
      );

      private static final String[] NAMES = new String[values().length];
      private final ICommandExecutor executor;
      private final ValueType valueType;
      private final ArgType[] argTypes;

      RuleMode(ValueType type, ICommandExecutor e, ArgType... args) {
         this.valueType = type;
         this.argTypes = args;
         this.executor = e;
      }

      @Override
      public void execute(CommandSourceStack sender, String[] args) throws Exception {
         this.executor.execute(sender, args);
      }

      public static RuleMode get(String s) {
         for (RuleMode mode : values()) {
            if (s.equals(mode.name().toLowerCase(Locale.ROOT))) {
               return mode;
            }
         }

         return null;
      }

      static {
         for (int i = 0; i < NAMES.length; i++) {
            NAMES[i] = values()[i].name().toLowerCase(Locale.ROOT);
         }
      }
   }

   // fiel: ValueType original
   private enum ValueType {
      ALL(c -> true),
      BOOLEAN(Boolean.class),
      NUMERIC(Integer.class, Float.class, Double.class);

      private final Predicate<Class> applicable;

      ValueType(Predicate<Class> p) {
         this.applicable = p;
      }

      ValueType(Class... classes) {
         this(Arrays.asList(classes)::contains);
      }
   }
}
