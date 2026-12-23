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
import java.util.List;
import java.util.Map.Entry;
import com.fiskmods.heroes.common.command.CommandBase;
import com.fiskmods.heroes.common.command.CommandException;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.command.WrongUsageException;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatStyle;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.world.level.Level;

public class CommandFiskTag extends CommandBase {
   public CommandFiskTag() {
   }

   public String getCommandName() {
      return "fisktag";
   }

   public int getRequiredPermissionLevel() {
      return 3;
   }

   public boolean canCommandSenderUseCommand(ICommandSender sender) {
      return FTMapData.get(sender.getEntityWorld()).isEnabled() ? super.canCommandSenderUseCommand(sender) : sender.canCommandSenderUseCommand(4, this.getCommandName());
   }

   public String getCommandUsage(ICommandSender sender) {
      return FTMapData.get(sender.getEntityWorld()).isEnabled() ? "commands.fisktag.usage" : "commands.fisktag.setup.status.usage";
   }

   private void checkNotMidGame(Level world) {
      if (FTHelper.isGameInProgress(world) || FTHelper.isTournamentInProgress(world)) {
         throw new CommandException("commands.fisktag.failure.midGame", new Object[0]);
      }
   }

   public void processCommand(ICommandSender sender, String[] args) {
      Level world = sender.getEntityWorld();
      if (args.length >= 1) {
         FTMapData data = FTMapData.get(world);
         String func = args[0];
         if (world.provider.dimensionId != 0) {
            throw new CommandException("commands.fisktag.failure.wrongDimension", new Object[]{0});
         }

         if (func.equals("setup") && args.length > 1 && args[1].equals("status")) {
            if (data.isEnabled()) {
               this.checkNotMidGame(world);
            }

            if (args.length == 2) {
               IChatComponent result = new ChatComponentTranslation(
                     "commands.fisktag.setup.status.query." + (data.isEnabled() ? "enabled" : "disabled"), new Object[0]
                  )
                  .setChatStyle(new ChatStyle().setColor(data.isActive() ? EnumChatFormatting.GREEN : EnumChatFormatting.RED));
               IChatComponent message = new ChatComponentTranslation("commands.fisktag.setup.status.query", new Object[]{result})
                  .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD));
               sender.addChatMessage(message);
               return;
            }

            if (args.length == 3 && (args[2].equals("enable") || args[2].equals("disable"))) {
               data.setEnabled(args[2].equals("enable"));
               notifyOperators(sender, this, "commands.fisktag.setup.status.success." + (data.isEnabled() ? "enable" : "disable"), new Object[0]);
               return;
            }

            throw new WrongUsageException("commands.fisktag.setup.status.usage", new Object[0]);
         }

         if (data.isEnabled()) {
            if (func.equals("setup")) {
               this.checkNotMidGame(world);
               if (args.length > 1 && args[1].equals("location")) {
                  if (args.length != 2 && args.length != 5) {
                     throw new WrongUsageException("commands.fisktag.setup.location.usage", new Object[0]);
                  }

                  ChunkPosition coords;
                  if (args.length == 2) {
                     coords = sender.getCommandSenderPosition();
                  } else {
                     int x = parseInt(sender, args[2]);
                     int y = parseInt(sender, args[3]);
                     int z = parseInt(sender, args[4]);
                     coords = new ChunkPosition(x, y, z);
                  }

                  data.mapCoords = coords;
                  data.markDirty();
                  notifyOperators(
                     sender, this, "commands.fisktag.setup.location.success", new Object[]{coords.posX, coords.posY, coords.posZ}
                  );
                  return;
               }

               if (args.length > 1 && args[1].equals("configuration")) {
                  if (args.length == 3) {
                     FiskTagConfig config = FiskTagConfigRegistry.get(args[2]);
                     if (config == null) {
                        throw new CommandException("commands.fisktag.failure.unknownConfig", new Object[0]);
                     }

                     CommandSH.feedback(sender, "commands.fisktag.setup.configuration.start", config.getName());
                     Thread t = new Thread(() -> {
                        try {
                           if (!FTConfigManager.importMaps(world, config)) {
                              CommandSH.error(sender, "commands.fisktag.setup.configuration.alreadyStarted");
                              return;
                           }

                           CommandSH.feedbackAll(sender, this, "commands.fisktag.setup.configuration.success", config.getName());
                        } catch (FTConfigException e) {
                           ex.printStackTrace();
                           CommandSH.handleException(sender, ex);
                        }
                     }, "FiskTag Configuration Importer");
                     t.setDaemon(true);
                     t.start();
                     return;
                  }

                  throw new WrongUsageException("commands.fisktag.setup.configuration.usage", new Object[0]);
               }

               throw new WrongUsageException("commands.fisktag.setup.usage", new Object[0]);
            }

            if (func.equals("start")) {
               if (args.length != 4 && args.length != 5) {
                  throw new WrongUsageException("commands.fisktag.start.usage", new Object[0]);
               }

               if (FTHelper.isTournamentInProgress(world)) {
                  throw new CommandException("commands.fisktag.start.failure.alreadyStarted.tournament", new Object[0]);
               }

               if (FTHelper.isGameInProgress(world)) {
                  throw new CommandException("commands.fisktag.start.failure.alreadyStarted", new Object[0]);
               }

               FiskTagConfig config = FiskTagConfigRegistry.get(args[1]);
               if (config == null) {
                  throw new CommandException("commands.fisktag.start.failure.unknownConfig", new Object[]{args[1]});
               }

               if (!config.isImported(data)) {
                  throw new CommandException("commands.fisktag.start.failure.notImported", new Object[]{args[1]});
               }

               FTMap map;
               if ((map = data.getMap(config, args[2])) == null) {
                  throw new CommandException("commands.fisktag.start.failure.unknownMap", new Object[]{args[2], args[1]});
               }

               Gamemode gamemode = Gamemode.DEATHMATCH;
               double time;
               if (args[3].endsWith("m")) {
                  time = 60.0 * parseDouble(sender, args[3].substring(0, args[3].length() - 1), 0.016666666666666666);
               } else {
                  time = parseDouble(sender, args[3], 1.0);
               }

               if (args.length == 5 && (gamemode = Gamemode.REGISTRY.get(args[4])) == null) {
                  throw new CommandException("commands.fisktag.start.failure.unknownGameType", new Object[]{args[4]});
               }

               if (gamemode.isTeamBased()) {
                  for (ScoreTeam team : ScoreTeam.values()) {
                     if (MinecraftServer.getServer().isDedicatedServer() && team.isEmpty(world)) {
                        throw new CommandException("commands.fisktag.start.failure.notEnoughPlayers", new Object[0]);
                     }

                     if (map.getSpawns(team).isEmpty()) {
                        throw new CommandException("commands.fisktag.start.failure.notEnoughSpawns", new Object[0]);
                     }
                  }
               } else {
                  if (MinecraftServer.getServer().isDedicatedServer() && world.playerEntities.size() < 2) {
                     throw new CommandException("commands.fisktag.start.failure.notEnoughPlayers", new Object[0]);
                  }

                  if (map.getSpawns(SpawnTeam.NEUTRAL).isEmpty()) {
                     throw new CommandException("commands.fisktag.start.failure.notEnoughSpawns", new Object[0]);
                  }
               }

               data.setConfig(config);
               data.markDirty();
               FiskTagSession.start(world, map, gamemode, (int)(time * 20.0));
               return;
            }

            if (func.equals("stop")) {
               if (FTHelper.isGameInProgress(world)) {
                  FTHelper.stopGame(world);
                  return;
               }

               throw new CommandException("commands.fisktag.stop.failure", new Object[0]);
            }

            if (func.equals("tournament")) {
               if (args.length >= 2) {
                  if (args[1].equals("start") && args.length == 4) {
                     if (FTHelper.isTournamentInProgress(world)) {
                        throw new CommandException("commands.fisktag.tournament.start.failure.alreadyStarted", new Object[0]);
                     }

                     FiskTagConfig config = FiskTagConfigRegistry.get(args[2]);
                     if (config == null) {
                        throw new CommandException("commands.fisktag.tournament.start.failure.unknownConfig", new Object[]{args[2]});
                     }

                     if (!config.isImported(data)) {
                        throw new CommandException("commands.fisktag.tournament.start.failure.notImported", new Object[]{args[2]});
                     }

                     for (FTMap map : config.getMaps(data)) {
                        for (ScoreTeam team : ScoreTeam.values()) {
                           if (map.getSpawns(team).isEmpty()) {
                              throw new CommandException("commands.fisktag.tournament.start.failure.notEnoughSpawns", new Object[]{map.identifier});
                           }
                        }
                     }

                     if ("infinite".equals(args[3])) {
                        data.setConfig(config);
                        data.markDirty();
                        FiskTagSession.start(world, Tournament.infinite());
                        notifyOperators(sender, this, "commands.fisktag.tournament.start.infinite.success", new Object[0]);
                        return;
                     }

                     if (MinecraftServer.getServer().isDedicatedServer() && world.playerEntities.size() < 2) {
                        throw new CommandException("commands.fisktag.tournament.start.failure.notEnoughPlayers", new Object[0]);
                     }

                     int rounds = parseIntWithMin(sender, args[3], 1);
                     data.setConfig(config);
                     data.markDirty();
                     FiskTagSession.start(world, Tournament.bounded(rounds));
                     notifyOperators(sender, this, "commands.fisktag.tournament.start.success", new Object[]{rounds});
                     return;
                  }

                  if (args[1].equals("stop") && args.length == 2) {
                     if (FTHelper.isTournamentInProgress(world)) {
                        FTHelper.stopTournament(world);
                        return;
                     }

                     throw new CommandException("commands.fisktag.tournament.stop.failure", new Object[0]);
                  }
               }

               throw new WrongUsageException("commands.fisktag.tournament.usage", new Object[0]);
            }

            if (func.equals("join")) {
               FiskTagSession session = FTMapData.get(world).getActiveSession();
               if (session != null && session.getMatch() != null) {
                  if (args.length == 3 || args.length == 2 || args.length == 1 && sender instanceof ServerPlayer) {
                     ServerPlayer player = args.length > 1 ? getPlayer(sender, args[1]) : (ServerPlayer)sender;
                     if (args.length == 3) {
                        if (!session.getMatch().getGamemode().isTeamBased()) {
                           throw new CommandException("commands.fisktag.join.failure.noTeams", new Object[0]);
                        }

                        if (!args[2].equals("red") && !args[2].equals("blue")) {
                           throw new CommandException("commands.fisktag.join.failure.unknownTeam", new Object[]{args[2]});
                        }

                        (args[2].equals("red") ? ScoreTeam.RED : ScoreTeam.BLUE).join(player);
                     } else if (ScoreTeam.get(player) == null) {
                        int reds = (int)ScoreTeam.RED.getMembers2(world).count();
                        int blues = (int)ScoreTeam.BLUE.getMembers2(world).count();
                        (blues < reds ? ScoreTeam.BLUE : ScoreTeam.RED).join(player);
                     }

                     FTPlayerData.getData(player).setState(FTPlayerData.PlayerState.PLAYING);
                     session.respawn(player, FiskTagMatch.MatchState.UNKNOWN);
                     notifyOperators(sender, this, "commands.fisktag.join.success", new Object[]{sender.getCommandSenderName()});
                     return;
                  }

                  throw new WrongUsageException("commands.fisktag.join.usage", new Object[0]);
               }

               throw new CommandException("commands.fisktag.join.failure", new Object[0]);
            }

            if (func.equals("maps")) {
               if (args.length >= 2) {
                  if (args[1].equals("import")) {
                     this.checkNotMidGame(world);
                     if (args.length == 3) {
                        String path = "fisktag/" + args[2] + ".zip";
                        boolean flag = FTHelper.importMap(world, args[2], path);
                        path = ".../fiskutils/" + path;
                        if (flag) {
                           notifyOperators(sender, this, "commands.fisktag.maps.import.success", new Object[]{path, args[2]});
                           return;
                        }

                        throw new CommandException("commands.fisktag.maps.import.failure", new Object[]{path});
                     }

                     throw new WrongUsageException("commands.fisktag.maps.import.usage", new Object[0]);
                  }

                  if (args[1].equals("remove")) {
                     if (args.length == 3) {
                        if (FTMapData.get(world).removeMap(args[2])) {
                           notifyOperators(sender, this, "commands.fisktag.maps.remove.success", new Object[]{args[2]});
                           return;
                        }

                        throw new CommandException("commands.fisktag.maps.unknownMap", new Object[]{args[2]});
                     }

                     throw new WrongUsageException("commands.fisktag.maps.remove.usage", new Object[0]);
                  }

                  if (args[1].equals("preview")) {
                     this.checkNotMidGame(world);
                     String s = args.length == 3 ? args[2] : null;
                     if (FTMapData.get(world).projectMap(s)) {
                        notifyOperators(sender, this, "commands.fisktag.maps.preview.success", new Object[]{s});
                        return;
                     }

                     throw new CommandException("commands.fisktag.maps.unknownMap", new Object[]{s});
                  }

                  if (args[1].equals("list")) {
                     synchronized (data.maps) {
                        if (data.maps.size() > 0) {
                           ChatComponentTranslation message = new ChatComponentTranslation("commands.fisktag.maps.list.count", new Object[]{data.maps.size()});
                           message.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
                           sender.addChatMessage(message);

                           for (Entry<String, FTMap> e : data.maps.entrySet()) {
                              sender.addChatMessage(new ChatComponentTranslation("commands.fisktag.maps.list.entry", new Object[]{e.getKey()}));
                           }

                           return;
                        }
                     }

                     throw new CommandException("commands.fisktag.maps.list.empty", new Object[0]);
                  }
               }

               throw new WrongUsageException("commands.fisktag.maps.usage", new Object[0]);
            }
         }
      }

      throw new WrongUsageException(this.getCommandUsage(sender), new Object[0]);
   }

   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      Level world = sender.getEntityWorld();
      if (!FTMapData.get(world).isEnabled()) {
         switch (args.length) {
            case 1:
               return getListOfStringsMatchingLastWord(args, new String[]{"setup"});
            case 2:
               return getListOfStringsMatchingLastWord(args, new String[]{"status"});
            case 3:
               return getListOfStringsMatchingLastWord(args, new String[]{"enable", "disable"});
            default:
               return null;
         }
      } else {
         label144: {
            if (args.length <= 0) {
               return null;
            }

            if (args.length == 1) {
               return getListOfStringsMatchingLastWord(args, new String[]{"setup", "start", "stop", "join", "maps", "tournament"});
            }

            if (args.length == 2) {
               switch (args[0]) {
                  case "setup":
                     return getListOfStringsMatchingLastWord(args, new String[]{"status", "location", "configuration"});
                  case "start":
                     return getListOfStringsFromIterableMatchingLastWord(args, FiskTagConfigRegistry.keys());
                  case "join":
                     return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
                  case "maps":
                     return getListOfStringsMatchingLastWord(args, new String[]{"import", "remove", "preview", "list"});
                  case "tournament":
                     return getListOfStringsMatchingLastWord(args, new String[]{"start", "stop"});
                  default:
                     return null;
               }
            } else if (args.length == 3 && args[0].equals("setup")) {
               switch (args[1]) {
                  case "status":
                     return getListOfStringsMatchingLastWord(args, new String[]{"enable", "disable"});
                  case "configuration":
                     return getListOfStringsFromIterableMatchingLastWord(args, FiskTagConfigRegistry.keys());
                  default:
                     return null;
               }
            } else {
               if (args.length == 3 && args[0].equals("start")) {
                  FiskTagConfig config = FiskTagConfigRegistry.get(args[1]);
                  return config != null ? getListOfStringsFromIterableMatchingLastWord(args, config.getMaps().keySet()) : null;
               }

               if (args.length == 3 && args[0].equals("tournament") && args[1].equals("start")) {
                  return getListOfStringsFromIterableMatchingLastWord(args, FiskTagConfigRegistry.keys());
               }

               if (args.length == 3 && args[0].equals("join")) {
                  return getListOfStringsMatchingLastWord(args, new String[]{"red", "blue"});
               }

               if (args.length == 3 && args[0].equals("maps")) {
                  switch (args[1]) {
                     case "remove":
                     case "preview":
                        return this.getMaps(world, args);
                     case "import":
                        return getListOfStringsFromIterableMatchingLastWord(args, FTHelper.getMapZipNames(world));
                  }
               } else if (args.length == 5 && args[0].equals("start")) {
                  return getListOfStringsFromIterableMatchingLastWord(args, Gamemode.REGISTRY.keySet());
               }
               break label144;
            }
         }
      }
   }

   private List<String> getMaps(Level world, String[] args) {
      FTMapData data = FTMapData.get(world);
      synchronized (data.maps) {
         return getListOfStringsFromIterableMatchingLastWord(args, data.maps.keySet());
      }
   }

   public boolean isUsernameIndex(String[] args, int index) {
      return index == 1 && args.length == 2 && args[0].equals("join");
   }
}
