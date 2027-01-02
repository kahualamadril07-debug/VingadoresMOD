package com.fiskmods.fisktag.common.command;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FTConfigException;
import com.fiskmods.fisktag.common.configuration.FTConfigManager;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.configuration.FiskTagConfigRegistry;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.SpawnTeam;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.match.Tournament;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.command.CommandSH;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * Port fiel de CommandFiskTag (fisktag 1.7.10): comando `/fisktag` (setup/start/stop/
 * join/tournament/maps) — permissão 3, ou 4 com o minimapa desabilitado (só `setup status`).
 * NOTA (1.21.1): CommandBase vira árvore Brigadier (molde dos comandos do port); os
 * WrongUsage do 1.7 viram erros de sintaxe do Brigadier onde a estrutura cobre a aridade,
 * e `CommandSyntaxException` com a mesma chave de tradução onde a checagem é manual;
 * `func_76185_a()` (markDirty 1.7) omitido (FTMapData sem SavedData, como no F9g);
 * mínimos do parse de tempo (1s / 1min em `func_110664_a`) viram erro de uso.
 */
public class CommandFiskTag extends CommandSH {
   private static final CommandExceptionType ERROR_TYPE = new CommandExceptionType() {
   };
   public CommandFiskTag() {
      super("fisktag", 3);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         Commands.literal("fisktag")
            .requires(src -> src.hasPermission(3) && (src.getLevel() == null || FTMapData.get(src.getLevel()).isEnabled() || src.hasPermission(4)))
            .then(
               Commands.literal("setup")
                  .then(
                     Commands.literal("status")
                        .executes(ctx -> status(ctx, null))
                        .then(Commands.literal("enable").executes(ctx -> status(ctx, true)))
                        .then(Commands.literal("disable").executes(ctx -> status(ctx, false)))
                  )
                  .then(
                     Commands.literal("location")
                        .executes(ctx -> location(ctx, null))
                        .then(
                           Commands.argument("x", IntegerArgumentType.integer())
                              .then(
                                 Commands.argument("y", IntegerArgumentType.integer())
                                    .then(
                                       Commands.argument("z", IntegerArgumentType.integer())
                                          .executes(ctx -> location(ctx, new BlockPos(
                                             IntegerArgumentType.getInteger(ctx, "x"),
                                             IntegerArgumentType.getInteger(ctx, "y"),
                                             IntegerArgumentType.getInteger(ctx, "z")
                                          )))
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.literal("configuration")
                        .then(
                           Commands.argument("configuration", StringArgumentType.string())
                              .suggests(configKeys())
                              .executes(ctx -> configuration(ctx, StringArgumentType.getString(ctx, "configuration")))
                        )
                  )
            )
            .then(
               Commands.literal("start")
                  .then(
                     Commands.argument("configuration", StringArgumentType.string())
                        .suggests(configKeys())
                        .then(
                           Commands.argument("map", StringArgumentType.string())
                              .suggests((ctx, builder) -> {
                                 FiskTagConfig config = FiskTagConfigRegistry.get(StringArgumentType.getString(ctx, "configuration"));
                                 return config != null ? suggest(builder, config.getMaps().keySet()) : builder.buildFuture();
                              })
                              .then(
                                 Commands.argument("time", StringArgumentType.string())
                                    .executes(ctx -> start(ctx))
                                    .then(
                                       Commands.argument("gamemode", StringArgumentType.string())
                                          .suggests(suggest(Gamemode.REGISTRY.keySet()))
                                          .executes(ctx -> start(ctx))
                                    )
                              )
                        )
                  )
            )
            .then(Commands.literal("stop").executes(CommandFiskTag::stop))
            .then(
               Commands.literal("tournament")
                  .then(
                     Commands.literal("start")
                        .then(
                           Commands.argument("configuration", StringArgumentType.string())
                              .suggests(configKeys())
                              .then(
                                 Commands.argument("rounds", StringArgumentType.string())
                                    .suggests(suggest(java.util.List.of("infinite")))
                                    .executes(ctx -> tournamentStart(ctx, StringArgumentType.getString(ctx, "rounds")))
                              )
                        )
                  )
                  .then(Commands.literal("stop").executes(CommandFiskTag::tournamentStop))
            )
            .then(
               Commands.literal("join")
                  .executes(ctx -> join(ctx, null, null))
                  .then(
                     Commands.argument("player", EntityArgument.player())
                        .suggests((ctx, builder) -> suggest(
                           builder,
                           ctx.getSource().getServer().getPlayerList().getPlayers().stream().map(p -> p.getName().getString()).toList()
                        ))
                        .executes(ctx -> join(ctx, EntityArgument.getPlayer(ctx, "player"), null))
                        .then(
                           Commands.argument("team", StringArgumentType.string())
                              .suggests(suggest(java.util.List.of("red", "blue")))
                              .executes(ctx -> join(ctx, EntityArgument.getPlayer(ctx, "player"), StringArgumentType.getString(ctx, "team")))
                        )
                  )
            )
            .then(
               Commands.literal("maps")
                  .then(
                     Commands.literal("import")
                        .then(
                           Commands.argument("map", StringArgumentType.string())
                              .suggests((ctx, builder) -> suggest(builder, FTHelper.getMapZipNames(ctx.getSource().getLevel())))
                              .executes(ctx -> mapsImport(ctx, StringArgumentType.getString(ctx, "map")))
                        )
                  )
                  .then(
                     Commands.literal("remove")
                        .then(
                           Commands.argument("map", StringArgumentType.string())
                              .suggests(mapKeys())
                              .executes(ctx -> mapsRemove(ctx, StringArgumentType.getString(ctx, "map")))
                        )
                  )
                  .then(
                     Commands.literal("preview")
                        .executes(ctx -> mapsPreview(ctx, null))
                        .then(
                           Commands.argument("map", StringArgumentType.string())
                              .suggests(mapKeys())
                              .executes(ctx -> mapsPreview(ctx, StringArgumentType.getString(ctx, "map")))
                        )
                  )
                  .then(Commands.literal("list").executes(CommandFiskTag::mapsList))
            )
      );
   }

   private static SuggestionProvider<CommandSourceStack> configKeys() {
      return suggest(FiskTagConfigRegistry.keys());
   }

   private static SuggestionProvider<CommandSourceStack> mapKeys() {
      return (ctx, builder) -> suggest(builder, FTMapData.get(ctx.getSource().getLevel()).maps.keySet());
   }

   private static SuggestionProvider<CommandSourceStack> suggest(Collection<String> values) {
      return (ctx, builder) -> suggest(builder, values);
   }

   private static CompletableFuture<Suggestions> suggest(SuggestionsBuilder builder, Collection<String> values) {
      String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);

      for (String value : values) {
         if (value.toLowerCase(Locale.ROOT).startsWith(remaining)) {
            builder.suggest(value);
         }
      }

      return builder.buildFuture();
   }

   private static Level world(CommandContext<CommandSourceStack> ctx) {
      return ctx.getSource().getLevel();
   }

   private static void checkDimension(Level world) throws CommandSyntaxException {
      if (world.dimension() != Level.OVERWORLD) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.failure.wrongDimension", 0));
      }
   }

   private static void requireEnabled(Level world) throws CommandSyntaxException {
      if (!FTMapData.get(world).isEnabled()) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.setup.status.usage"));
      }
   }

   private static void checkNotMidGame(Level world) throws CommandSyntaxException {
      if (FTHelper.isGameInProgress(world) || FTHelper.isTournamentInProgress(world)) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.failure.midGame"));
      }
   }

   private static int status(CommandContext<CommandSourceStack> ctx, Boolean enable) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      FTMapData data = FTMapData.get(world);
      if (data.isEnabled()) {
         checkNotMidGame(world);
      }

      if (enable == null) {
         Component result = Component.translatable("commands.fisktag.setup.status.query." + (data.isEnabled() ? "enabled" : "disabled"))
            .withStyle(data.isActive() ? ChatFormatting.GREEN : ChatFormatting.RED);
         Component message = Component.translatable("commands.fisktag.setup.status.query", result).withStyle(ChatFormatting.GOLD);
         sender.sendSystemMessage(message);
         return 1;
      }

      data.setEnabled(enable);
      feedbackAll(sender, "commands.fisktag.setup.status.success." + (data.isEnabled() ? "enable" : "disable"));
      return 1;
   }

   private static int location(CommandContext<CommandSourceStack> ctx, BlockPos coords) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      checkNotMidGame(world);
      FTMapData data = FTMapData.get(world);
      if (coords == null) {
         ServerPlayer player = sender.getPlayer();
         if (player == null) {
            throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.setup.location.usage"));
         }

         coords = player.blockPosition();
      }

      data.mapCoords = coords;
      feedbackAll(sender, "commands.fisktag.setup.location.success", coords.getX(), coords.getY(), coords.getZ());
      return 1;
   }

   private static int configuration(CommandContext<CommandSourceStack> ctx, String key) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      checkNotMidGame(world);
      FiskTagConfig config = FiskTagConfigRegistry.get(key);
      if (config == null) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.failure.unknownConfig"));
      }

      feedback(sender, "commands.fisktag.setup.configuration.start", config.getName());
      Thread t = new Thread(() -> {
         try {
            if (!FTConfigManager.importMaps(world, config)) {
               error(sender, "commands.fisktag.setup.configuration.alreadyStarted");
               return;
            }

            feedbackAll(sender, "commands.fisktag.setup.configuration.success", config.getName());
         } catch (FTConfigException e) {
            e.printStackTrace();
            handleException(sender, e);
         }
      }, "FiskTag Configuration Importer");
      t.setDaemon(true);
      t.start();
      return 1;
   }

   private static int start(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      FTMapData data = FTMapData.get(world);
      if (FTHelper.isTournamentInProgress(world)) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.alreadyStarted.tournament"));
      }

      if (FTHelper.isGameInProgress(world)) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.alreadyStarted"));
      }

      String configKey = StringArgumentType.getString(ctx, "configuration");
      String mapKey = StringArgumentType.getString(ctx, "map");
      FiskTagConfig config = FiskTagConfigRegistry.get(configKey);
      if (config == null) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.unknownConfig", configKey));
      }

      if (!config.isImported(data)) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.notImported", configKey));
      }

      FTMap map = data.getMap(config, mapKey);
      if (map == null) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.unknownMap", mapKey, configKey));
      }

      Gamemode gamemode = Gamemode.DEATHMATCH;
      String timeArg = StringArgumentType.getString(ctx, "time");
      double time;
      try {
         if (timeArg.endsWith("m")) {
            time = 60.0 * Double.parseDouble(timeArg.substring(0, timeArg.length() - 1));
            if (Double.parseDouble(timeArg.substring(0, timeArg.length() - 1)) < 0.016666666666666666) {
               throw new NumberFormatException();
            }
         } else {
            time = Double.parseDouble(timeArg);
            if (time < 1.0) {
               throw new NumberFormatException();
            }
         }
      } catch (NumberFormatException e) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.usage"));
      }

      try {
         String gamemodeArg = StringArgumentType.getString(ctx, "gamemode");
         if ((gamemode = Gamemode.REGISTRY.get(gamemodeArg)) == null) {
            throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.unknownGameType", gamemodeArg));
         }
      } catch (IllegalArgumentException e) {
         // nó "gamemode" ausente (execução sem o argumento opcional) — deathmatch fiel
      }

      boolean dedicated = sender.getServer().isDedicatedServer();
      if (gamemode.isTeamBased()) {
         for (ScoreTeam team : ScoreTeam.values()) {
            if (dedicated && team.isEmpty(world)) {
               throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.notEnoughPlayers"));
            }

            if (map.getSpawns(team).isEmpty()) {
               throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.notEnoughSpawns"));
            }
         }
      } else {
         if (dedicated && world.players().size() < 2) {
            throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.notEnoughPlayers"));
         }

         if (map.getSpawns(SpawnTeam.NEUTRAL).isEmpty()) {
            throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.start.failure.notEnoughSpawns"));
         }
      }

      data.setConfig(config);
      FiskTagSession.start(world, map, gamemode, (int)(time * 20.0));
      return 1;
   }

   private static int stop(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      if (FTHelper.isGameInProgress(world)) {
         FTHelper.stopGame(world);
         return 1;
      }

      throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.stop.failure"));
   }

   private static int tournamentStart(CommandContext<CommandSourceStack> ctx, String roundsArg) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      FTMapData data = FTMapData.get(world);
      if (FTHelper.isTournamentInProgress(world)) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.tournament.start.failure.alreadyStarted"));
      }

      String configKey = StringArgumentType.getString(ctx, "configuration");
      FiskTagConfig config = FiskTagConfigRegistry.get(configKey);
      if (config == null) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.tournament.start.failure.unknownConfig", configKey));
      }

      if (!config.isImported(data)) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.tournament.start.failure.notImported", configKey));
      }

      for (FTMap map : config.getMaps(data)) {
         for (ScoreTeam team : ScoreTeam.values()) {
            if (map.getSpawns(team).isEmpty()) {
               throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.tournament.start.failure.notEnoughSpawns", map.identifier));
            }
         }
      }

      if (roundsArg.equals("infinite")) {
         data.setConfig(config);
         FiskTagSession.start(world, Tournament.infinite());
         feedbackAll(sender, "commands.fisktag.tournament.start.infinite.success");
         return 1;
      }

      if (sender.getServer().isDedicatedServer() && world.players().size() < 2) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.tournament.start.failure.notEnoughPlayers"));
      }

      int rounds;
      try {
         rounds = Integer.parseInt(roundsArg);
         if (rounds < 1) {
            throw new NumberFormatException();
         }
      } catch (NumberFormatException e) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.tournament.start.usage"));
      }

      data.setConfig(config);
      FiskTagSession.start(world, Tournament.bounded(rounds));
      feedbackAll(sender, "commands.fisktag.tournament.start.success", rounds);
      return 1;
   }

   private static int tournamentStop(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      if (FTHelper.isTournamentInProgress(world)) {
         FTHelper.stopTournament(world);
         return 1;
      }

      throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.tournament.stop.failure"));
   }

   private static int join(CommandContext<CommandSourceStack> ctx, ServerPlayer playerArg, String teamArg) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      FiskTagSession session = FTMapData.get(world).getActiveSession();
      if (session == null || session.getMatch() == null) {
         throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.join.failure"));
      }

      ServerPlayer player = playerArg != null ? playerArg : sender.getPlayerOrException();
      if (teamArg != null) {
         if (!session.getMatch().getGamemode().isTeamBased()) {
            throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.join.failure.noTeams"));
         }

         if (!teamArg.equals("red") && !teamArg.equals("blue")) {
            throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.join.failure.unknownTeam", teamArg));
         }

         (teamArg.equals("red") ? ScoreTeam.RED : ScoreTeam.BLUE).join(player);
      } else if (ScoreTeam.get(player) == null) {
         int reds = (int)ScoreTeam.RED.getMembers2(world).count();
         int blues = (int)ScoreTeam.BLUE.getMembers2(world).count();
         (blues < reds ? ScoreTeam.BLUE : ScoreTeam.RED).join(player);
      }

      FTPlayerData.getData(player).setState(FTPlayerData.PlayerState.PLAYING);
      session.respawn(player, FiskTagMatch.MatchState.UNKNOWN);
      feedbackAll(sender, "commands.fisktag.join.success", sender.getTextName());
      return 1;
   }

   private static int mapsImport(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      checkNotMidGame(world);
      String path = "fisktag/" + name + ".zip";
      boolean flag = FTHelper.importMap(world, name, path);
      path = ".../fiskutils/" + path;
      if (flag) {
         feedbackAll(sender, "commands.fisktag.maps.import.success", path, name);
         return 1;
      }

      throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.maps.import.failure", path));
   }

   private static int mapsRemove(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      if (FTMapData.get(world).removeMap(name)) {
         feedbackAll(sender, "commands.fisktag.maps.remove.success", name);
         return 1;
      }

      throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.maps.unknownMap", name));
   }

   private static int mapsPreview(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      checkNotMidGame(world);
      if (FTMapData.get(world).projectMap(name)) {
         feedbackAll(sender, "commands.fisktag.maps.preview.success", name);
         return 1;
      }

      throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.maps.unknownMap", name));
   }

   private static int mapsList(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
      CommandSourceStack sender = ctx.getSource();
      Level world = world(ctx);
      checkDimension(world);
      requireEnabled(world);
      FTMapData data = FTMapData.get(world);
      synchronized (data.maps) {
         if (!data.maps.isEmpty()) {
            Component message = Component.translatable("commands.fisktag.maps.list.count", data.maps.size()).withStyle(ChatFormatting.DARK_GREEN);
            sender.sendSystemMessage(message);

            for (Map.Entry<String, FTMap> e : data.maps.entrySet()) {
               sender.sendSystemMessage(Component.translatable("commands.fisktag.maps.list.entry", e.getKey()));
            }

            return 1;
         }
      }

      throw new CommandSyntaxException(ERROR_TYPE, Component.translatable("commands.fisktag.maps.list.empty"));
   }
}
