package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.FiskHeroesCore;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRegistry;
import com.fiskmods.heroes.common.network.MessageMarketplaceMissing;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.world.structure.StructureGenerator;
import com.fiskmods.heroes.common.world.structure.StructureLocator;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.pack.exception.HeroPackMarketplaceException;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.storage.WorldInfo;

public class CommandFiskHeroes extends CommandSH {
   public CommandFiskHeroes() {
      super("fiskheroes", 3);
   }

   public void func_71515_b(ICommandSender sender, String[] args) {
      if (args.length > 0) {
         if ("reload".equals(args[0])) {
            Set<CommandFiskHeroes.ReloadArgument> set = new HashSet<>();

            label149:
            for (int i = 1; i < args.length; i++) {
               for (CommandFiskHeroes.ReloadArgument arg : CommandFiskHeroes.ReloadArgument.values()) {
                  if (arg.key.equals(args[i])) {
                     set.add(arg);
                     continue label149;
                  }
               }

               throw new CommandException("commands.fiskheroes.reload.unknown", new Object[]{args[i]});
            }

            Thread thread = new Thread(
               () -> {
                  try {
                     boolean flushSoundCache = set.contains(CommandFiskHeroes.ReloadArgument.FLUSH_SOUNDS);
                     int i = HeroPackEngine.INSTANCE
                        .reloadServer(
                           HeroPackEngine.ResourceReloadScope.get(
                              set.contains(CommandFiskHeroes.ReloadArgument.TEXTURES), flushSoundCache || set.contains(CommandFiskHeroes.ReloadArgument.SOUNDS)
                           ),
                           flushSoundCache
                        );
                     if (HeroPackEngine.getWarnings().isEmpty()) {
                        func_152373_a(sender, this, "commands.fiskheroes.reload.success", new Object[]{i});
                     } else {
                        func_152373_a(sender, this, "commands.fiskheroes.reload.success.error", new Object[]{i, HeroPackEngine.getWarnings().size()});
                        HeroPackEngine.logWarnings(sender::func_145747_a, set.contains(CommandFiskHeroes.ReloadArgument.DEBUG), true);
                     }
                  } catch (HeroPackException e) {
                     ex.logError(sender::func_145747_a);
                     ex.printStackTrace();
                  }

                  if (!HeroPackEngine.getMissingMarketplacePacks().isEmpty()) {
                     if (MinecraftServer.func_71276_C().func_71262_S()) {
                        BiConsumer<IChatComponent, EnumChatFormatting> warn = (c, color) -> sender.func_145747_a(
                           c.func_150255_a(c.func_150256_b().func_150238_a(color))
                        );

                        for (HeroPackMarketplaceException.MissingInfo info : HeroPackEngine.getMissingMarketplacePacks()) {
                           if (info.reason != null) {
                              warn.accept(
                                 new ChatComponentTranslation("commands.fiskheroes.reload.error.marketplace.reason", new Object[]{info.domain}),
                                 EnumChatFormatting.RED
                              );
                              warn.accept(new ChatComponentText(info.reason), EnumChatFormatting.DARK_RED);
                           } else {
                              warn.accept(
                                 new ChatComponentTranslation("commands.fiskheroes.reload.error.marketplace", new Object[]{info.domain}),
                                 EnumChatFormatting.RED
                              );
                           }

                           warn.accept(
                              new ChatComponentTranslation("commands.fiskheroes.reload.error.marketplace.prompt", new Object[]{info.domain}),
                              EnumChatFormatting.RED
                           );
                        }
                     } else if (sender instanceof EntityPlayerMP) {
                        SHNetworkManager.wrapper.sendTo(new MessageMarketplaceMissing(HeroPackEngine.getMissingMarketplacePacks()), (EntityPlayerMP)sender);
                     }

                     HeroPackEngine.getMissingMarketplacePacks().clear();
                  }
               },
               "Server HeroPack reloader"
            );
            func_152373_a(sender, this, "commands.fiskheroes.reload.start", new Object[0]);
            thread.setDaemon(true);
            thread.start();
            return;
         }

         if ("rules".equals(args[0])) {
            if (args.length > 1) {
               CommandFiskHeroes.RuleMode mode = CommandFiskHeroes.RuleMode.get(args[1]);
               if (mode != null) {
                  if (args.length - 2 == mode.argTypes.length) {
                     if (mode.argTypes.length > 0 && mode.argTypes[0] == CommandFiskHeroes.ArgType.RULE) {
                        Rule rule = Rule.getFromName(args[2]);
                        if (rule != null && !mode.valueType.applicable.test(rule.getType())) {
                           throw new CommandException(
                              "commands.fiskheroes.rules.unsupported." + mode.valueType.name().toLowerCase(Locale.ROOT), new Object[]{mode}
                           );
                        }
                     }

                     try {
                        mode.execute(this, sender, args);
                        return;
                     } catch (RuntimeException e) {
                        throw e;
                     } catch (Exception e) {
                        throw new RuntimeException(e);
                     }
                  }

                  throw new WrongUsageException("commands.fiskheroes.rules." + args[1] + ".usage", new Object[0]);
               }
            }

            throw new WrongUsageException("commands.fiskheroes.rules.usage", new Object[0]);
         }

         if ("structure".equals(args[0])) {
            if (args.length > 1) {
               String arg = args[1];
               if (arg.equals("locate") ? args.length == 3 || args.length == 4 : args.length == 3 || args.length == 5) {
                  StructureType type = StructureType.get(args[2]);
                  boolean targetAll = arg.equals("locate") && args[2].equals("*");
                  int x = sender.func_82114_b().field_71574_a;
                  int z = sender.func_82114_b().field_71573_c;
                  if (!arg.equals("locate") && args.length == 5) {
                     x = MathHelper.func_76128_c(func_110666_a(sender, x, args[3]));
                     z = MathHelper.func_76128_c(func_110666_a(sender, z, args[4]));
                  }

                  if (type == null && !targetAll) {
                     throw new CommandException("commands.fiskheroes.structure.unknown", new Object[]{args[2]});
                  }

                  World world = sender.func_130014_f_();
                  if (arg.equals("locate")) {
                     WorldInfo info = world.func_72912_H();
                     if (info.func_76067_t() != WorldType.field_77138_c && info.func_76089_r() && world.field_73011_w.func_76569_d()) {
                        int range = Integer.MAX_VALUE;
                        if (args.length == 4) {
                           range = func_71528_a(sender, args[3], 0);
                        }

                        StructureLocator.locate(this, sender, type, targetAll, range, x, z, 10000);
                        return;
                     }

                     throw new CommandException("commands.fiskheroes.structure.locate.doesNotGenerate", new Object[]{args[2]});
                  }

                  if (arg.equals("generate")) {
                     if (!world.func_72899_e(x, 64, z)) {
                        throw new CommandException("commands.fiskheroes.structure.generate.outOfWorld", new Object[]{arg});
                     }

                     try {
                        StructureGenerator.generateStructure(world, x, z, type, false);
                        func_152373_a(sender, this, "commands.fiskheroes.structure.generate.success", new Object[]{type.key, x, z});
                        return;
                     } catch (Exception e) {
                        throw new CommandException("commands.fiskheroes.structure.generate.failure", new Object[0]);
                     }
                  }
               }

               if (arg.equals("locate") || arg.equals("generate")) {
                  throw new WrongUsageException(String.format("commands.fiskheroes.structure.%s.usage", arg), new Object[0]);
               }
            }

            throw new WrongUsageException("commands.fiskheroes.structure.usage", new Object[0]);
         }

         if ("fabricator".equals(args[0])) {
            if (args.length > 1 && (args.length == 3 || args.length == 4)) {
               String arg = args[1];
               boolean give;
               if ((give = arg.equals("give")) || arg.equals("take")) {
                  EntityPlayerMP player = args.length == 4 ? func_82359_c(sender, args[3]) : func_71521_c(sender);
                  FabricatorNode node = getOrAll(args[2], FabricatorRegistry::get, "commands.fiskheroes.fabricator.unknownNode");
                  FabricatorData data = FabricatorData.get(player);
                  if (node == null) {
                     data.clear();
                     if (give) {
                        for (FabricatorNode n : FabricatorRegistry.nodes()) {
                           this.unlock(player, data, n, false);
                        }
                     }

                     func_152373_a(sender, this, "commands.fiskheroes.fabricator." + arg + ".success.all", new Object[]{player.func_70005_c_()});
                     return;
                  }

                  FabricatorData.NodeEntry e = node.get(player);
                  if (give == e.isUnlocked()) {
                     throw new CommandException(
                        "commands.fiskheroes.fabricator." + (give ? "alreadyHave" : "dontHave"), new Object[]{player.func_70005_c_(), args[2]}
                     );
                  }

                  if (give) {
                     this.unlock(player, data, node, true);
                  } else {
                     Multimap<String, FabricatorNode> map = HashMultimap.create();

                     for (FabricatorNode n : FabricatorRegistry.nodes()) {
                        n.requirements.forEach(parent -> map.put(parent, n));
                     }

                     this.remove(player, data, node, map);
                  }

                  IChatComponent component;
                  if (node.getSuit() != null) {
                     component = new ChatComponentText(node.getLocalizedName());
                  } else {
                     component = node.getDisplayName();
                  }

                  func_152373_a(sender, this, "commands.fiskheroes.fabricator." + arg + ".success.one", new Object[]{component, player.func_70005_c_()});
                  return;
               }
            }

            throw new WrongUsageException("commands.fiskheroes.fabricator.usage", new Object[0]);
         }
      }

      throw new WrongUsageException("commands.fiskheroes.usage", new Object[0]);
   }

   private void unlock(EntityPlayer player, FabricatorData data, FabricatorNode node, boolean parents) {
      if (parents) {
         for (String s : node.requirements) {
            FabricatorNode parent = FabricatorRegistry.get(s);
            if (parent != null) {
               this.unlock(player, data, parent, true);
            }
         }
      }

      FabricatorData.NodeEntry e = new FabricatorData.NodeEntry(node.getName(), true);
      node.getConditions().forEach(t -> {
         Integer var10000 = e.criteria.put(t.key, t.minSuccessCount);
      });
      data.put(node.getName(), e);
   }

   private void remove(EntityPlayer player, FabricatorData data, FabricatorNode node, Multimap<String, FabricatorNode> map) {
      data.remove(node);
      map.get(node.getName()).forEach(t -> this.remove(player, data, t, map));
   }

   public List func_71516_a(ICommandSender sender, String[] args) {
      if (args.length == 1) {
         return func_71530_a(args, new String[]{"reload", "rules", "structure", "fabricator"});
      }

      if (args[0].equals("reload") && args.length > 1) {
         return func_71530_a(args, CommandFiskHeroes.ReloadArgument.NAMES);
      }

      if (args[0].equals("rules")) {
         switch (args.length) {
            case 2:
               return func_71530_a(args, CommandFiskHeroes.RuleMode.NAMES);
            default:
               CommandFiskHeroes.RuleMode mode = CommandFiskHeroes.RuleMode.get(args[1]);
               if (mode != null && mode.argTypes.length > args.length - 3) {
                  CommandFiskHeroes.ArgType type = mode.argTypes[args.length - 3];
                  switch (type) {
                     case VALUE:
                        Rule rule = Rule.getFromName(args[2]);
                        return rule != null && rule.ofType(Boolean.class) && mode.valueType.applicable.test(rule.getType())
                           ? func_71530_a(args, new String[]{"true", "false"})
                           : null;
                     case RULE:
                        return getDomainOptionalListOfStringsMatchingLastWord(args, Rule.REGISTRY.getKeys(r -> mode.valueType.applicable.test(r.getType())));
                     case RULESET:
                        return func_71531_a(args, RuleHandler.getKeys());
                     default:
                        return null;
                  }
               } else {
                  return null;
               }
         }
      } else {
         if (args[0].equals("structure")) {
            if (args.length == 2) {
               return func_71530_a(args, new String[]{"locate", "generate"});
            }

            if (args.length == 3) {
               return func_71530_a(args, StructureType.NAMES);
            }
         } else if (args[0].equals("fabricator")) {
            if (args.length == 2) {
               return func_71530_a(args, new String[]{"give", "take"});
            }

            if (args.length == 3) {
               return getDomainOptionalListOfStringsMatchingLastWord(args, FabricatorRegistry.map().keySet());
            }

            if (args.length == 4) {
               return func_71530_a(args, this.getAllUsernames());
            }
         }

         return null;
      }
   }

   public boolean func_82358_a(String[] args, int index) {
      return args.length > 0 && args[0].equals("fabricator") && index == 3;
   }

   private enum ArgType {
      VALUE,
      RULE,
      RULESET,
      STRING;

      ArgType() {
      }
   }

   private interface ICommandExecutor {
      void execute(ICommand var1, ICommandSender var2, String[] var3) throws Exception;
   }

   private interface IRuleExecutor extends CommandFiskHeroes.ICommandExecutor {
      void execute(ICommand var1, ICommandSender var2, String[] var3, Rule var4) throws Exception;

      @Override
      default void execute(ICommand command, ICommandSender sender, String[] args) throws Exception {
         Rule rule = Rule.getFromName(args[2]);
         if (rule == null) {
            throw new CommandException("commands.fiskheroes.rules.unknown", new Object[]{args[2]});
         }

         this.execute(command, sender, args, rule);
      }
   }

   private interface IRuleOrAllExecutor extends CommandFiskHeroes.IRuleExecutor {
      @Override
      default void execute(ICommand command, ICommandSender sender, String[] args) throws Exception {
         this.execute(command, sender, args, CommandSH.getOrAll(args[2], Rule::getFromName, "commands.fiskheroes.rules.unknown"));
      }
   }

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

   private enum RuleMode implements CommandFiskHeroes.ICommandExecutor {
      SAVE(CommandFiskHeroes.ValueType.ALL, (command, sender, args) -> {
         String key = args[2].toLowerCase(Locale.ROOT);

         try {
            RuleHandler.INSTANCE.save(sender.func_130014_f_(), FiskHeroesCore.getSaveDir(), key);
            CommandBase.func_152373_a(sender, command, "commands.fiskheroes.rules.save.success", new Object[]{key + ".dat"});
         } catch (IOException e) {
            e.printStackTrace();
            throw new CommandException("commands.fiskheroes.rules.save.failure", new Object[]{key + ".dat", e.getMessage()});
         }
      }, CommandFiskHeroes.ArgType.STRING),
      LOAD(CommandFiskHeroes.ValueType.ALL, (command, sender, args) -> {
         String key = args[2].toLowerCase(Locale.ROOT);
         if (RuleHandler.INSTANCE.load(key)) {
            CommandBase.func_152373_a(sender, command, "commands.fiskheroes.rules.load.success", new Object[]{key});
         } else {
            throw new CommandException("commands.fiskheroes.rules.load.unknown", new Object[]{key});
         }
      }, CommandFiskHeroes.ArgType.RULESET),
      PRINT(CommandFiskHeroes.ValueType.ALL, (CommandFiskHeroes.IRuleOrAllExecutor)(command, sender, args, r) -> {
         if (r != null) {
            IChatComponent key = new ChatComponentText(Rule.getNameFor(r));
            IChatComponent value = new ChatComponentText(String.valueOf(RuleHandler.getGlobal().get(r)));
            IChatComponent message = new ChatComponentTranslation("commands.fiskheroes.rules.print.entry", new Object[]{key, value});
            key.func_150256_b().func_150238_a(EnumChatFormatting.GREEN);
            value.func_150256_b().func_150238_a(EnumChatFormatting.YELLOW);
            message.func_150256_b().func_150238_a(EnumChatFormatting.DARK_GREEN);
            sender.func_145747_a(message);
         } else {
            IChatComponent message = new ChatComponentTranslation("commands.fiskheroes.rules.print.header", new Object[0]);
            message.func_150256_b().func_150238_a(EnumChatFormatting.DARK_GREEN);
            sender.func_145747_a(message);
            List<Rule> rules = Lists.newArrayList(Rule.REGISTRY);
            rules.sort((o1, o2) -> o1.delegate.name().compareTo(o2.delegate.name()));

            for (Rule rule : rules) {
               IChatComponent key = new ChatComponentText(Rule.getNameFor(rule));
               IChatComponent value = new ChatComponentText(String.valueOf(RuleHandler.getGlobal().get(rule)));
               IChatComponent var10 = new ChatComponentTranslation("commands.fiskheroes.rules.print.entry", new Object[]{key, value});
               key.func_150256_b().func_150238_a(EnumChatFormatting.GREEN);
               value.func_150256_b().func_150238_a(EnumChatFormatting.YELLOW);
               var10.func_150256_b().func_150238_a(EnumChatFormatting.DARK_GREEN);
               sender.func_145747_a(var10);
            }
         }
      }, CommandFiskHeroes.ArgType.RULE),
      SET(
         CommandFiskHeroes.ValueType.ALL,
         (CommandFiskHeroes.IRuleExecutor)(command, sender, args, rule) -> CommandBase.func_152373_a(
            sender,
            command,
            "commands.fiskheroes.rules.set.success",
            new Object[]{Rule.getNameFor(rule), RuleHandler.getGlobal().put(rule, rule.parse(sender, args[3]))}
         ),
         CommandFiskHeroes.ArgType.RULE,
         CommandFiskHeroes.ArgType.VALUE
      ),
      RESET(
         CommandFiskHeroes.ValueType.ALL,
         (CommandFiskHeroes.IRuleOrAllExecutor)(command, sender, args, r) -> {
            if (r != null) {
               CommandBase.func_152373_a(
                  sender, command, "commands.fiskheroes.rules.reset.success", new Object[]{Rule.getNameFor(r), RuleHandler.getGlobal().put(r, r.defaultValue)}
               );
            } else {
               for (Rule rule : Rule.REGISTRY) {
                  RuleHandler.getGlobal().put(rule, rule.defaultValue);
               }

               CommandBase.func_152373_a(sender, command, "commands.fiskheroes.rules.reset.all.success", new Object[0]);
            }
         },
         CommandFiskHeroes.ArgType.RULE
      ),
      TOGGLE(
         CommandFiskHeroes.ValueType.BOOLEAN,
         (CommandFiskHeroes.IRuleExecutor)(command, sender, args, rule) -> CommandBase.func_152373_a(
            sender,
            command,
            "commands.fiskheroes.rules.set.success",
            new Object[]{Rule.getNameFor(rule), RuleHandler.getGlobal().put(rule, !RuleHandler.getGlobal().<Boolean>get(rule))}
         ),
         CommandFiskHeroes.ArgType.RULE
      ),
      ADD(
         CommandFiskHeroes.ValueType.NUMERIC,
         (CommandFiskHeroes.IRuleExecutor)(command, sender, args, rule) -> CommandBase.func_152373_a(
            sender,
            command,
            "commands.fiskheroes.rules.set.success",
            new Object[]{Rule.getNameFor(rule), RuleHandler.getGlobal().put(rule, rule.add(RuleHandler.getGlobal().get(rule), rule.parse(sender, args[3])))}
         ),
         CommandFiskHeroes.ArgType.RULE,
         CommandFiskHeroes.ArgType.VALUE
      ),
      MULT(
         CommandFiskHeroes.ValueType.NUMERIC,
         (CommandFiskHeroes.IRuleExecutor)(command, sender, args, rule) -> CommandBase.func_152373_a(
            sender,
            command,
            "commands.fiskheroes.rules.set.success",
            new Object[]{Rule.getNameFor(rule), RuleHandler.getGlobal().put(rule, rule.mult(RuleHandler.getGlobal().get(rule), rule.parse(sender, args[3])))}
         ),
         CommandFiskHeroes.ArgType.RULE,
         CommandFiskHeroes.ArgType.VALUE
      ),
      CLAMP(
         CommandFiskHeroes.ValueType.NUMERIC,
         (CommandFiskHeroes.IRuleExecutor)(command, sender, args, rule) -> CommandBase.func_152373_a(
            sender,
            command,
            "commands.fiskheroes.rules.set.success",
            new Object[]{
               Rule.getNameFor(rule),
               RuleHandler.getGlobal().put(rule, rule.clamp(RuleHandler.getGlobal().get(rule), rule.parse(sender, args[3]), rule.parse(sender, args[4])))
            }
         ),
         CommandFiskHeroes.ArgType.RULE,
         CommandFiskHeroes.ArgType.VALUE,
         CommandFiskHeroes.ArgType.VALUE
      );

      private static final String[] NAMES = new String[values().length];
      private final CommandFiskHeroes.ICommandExecutor executor;
      private final CommandFiskHeroes.ValueType valueType;
      private final CommandFiskHeroes.ArgType[] argTypes;

      RuleMode(CommandFiskHeroes.ValueType type, CommandFiskHeroes.ICommandExecutor e, CommandFiskHeroes.ArgType... args) {
         this.valueType = type;
         this.argTypes = args;
         this.executor = e;
      }

      @Override
      public void execute(ICommand command, ICommandSender sender, String[] args) throws Exception {
         this.executor.execute(command, sender, args);
      }

      public static CommandFiskHeroes.RuleMode get(String s) {
         for (CommandFiskHeroes.RuleMode mode : values()) {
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
