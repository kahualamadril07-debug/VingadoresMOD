// Port integral de CommandHeroPacks (1.7.10, 579 linhas) — /heropacks list|marketplace|license.
// NOTA (1.21.1): ICommand/WrongUsageException viram arvore Brigadier (mesmas sub-acoes e chaves
// commands.heropacks.*); CommandException de reloading vira CommandSyntaxException; o sender
// console do license (== MinecraftServer) mapeia p/ getEntity() nulo (console/RCON/bloco de
// comando — bloco de comando nao respondia no original); EnumChatFormatting.RESET do valor em
// query domain sem equivalente (valor herda o cinza do pai); o "new HashMap();" morto do
// original foi omitido; o return dentro do for de update download all e bug fiel preservado.
package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.marketplace.LocalMarketplace;
import com.fiskmods.heroes.marketplace.MarketplaceException;
import com.fiskmods.heroes.marketplace.MarketplaceHandler;
import com.fiskmods.heroes.marketplace.MarketplaceInstallation;
import com.fiskmods.heroes.marketplace.MarketplacePack;
import com.fiskmods.heroes.marketplace.RemoteMarketplace;
import com.fiskmods.heroes.marketplace.ServerMarketplaceHandler;
import com.fiskmods.heroes.marketplace.curse.schemas.CFFile;
import com.fiskmods.heroes.marketplace.curse.schemas.CFMod;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.PackReference;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.function.HandledConsumer;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class CommandHeroPacks extends CommandSH {
   // NOTA 1.21.1: CommandSyntaxException exige CommandExceptionType (ctor de 3 args do Brigadier empacotado)
   private static final CommandExceptionType ERROR_TYPE = new CommandExceptionType() {
      @Override
      public CommandSyntaxException create(Component message, StringReader context) {
         return new CommandSyntaxException(this, message, context);
      }
   };

   private static CommandSyntaxException syntaxError(Component message, StringReader context) {
      return ERROR_TYPE.create(message, context);
   }

   public CommandHeroPacks() {
      super("heropacks", 3);
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("heropacks").requires(src -> src.hasPermission(3))
         // fiel: /heropacks list
         .then(Commands.literal("list")
            .executes(ctx -> {
               checkLoaded(ctx);
               return list(ctx.getSource());
            }))
         .then(Commands.literal("marketplace")
            // fiel: /heropacks marketplace query [domain]
            .then(Commands.literal("query")
               .executes(ctx -> {
                  checkLoaded(ctx);
                  return queryAll(ctx.getSource());
               })
               .then(Commands.argument("domain", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, RemoteMarketplace.getCachedPacks().stream().map(t -> t.domain).collect(Collectors.toList())))
                  .executes(ctx -> {
                     checkLoaded(ctx);
                     return queryDomain(ctx.getSource(), StringArgumentType.getString(ctx, "domain"));
                  })))
            // fiel: /heropacks marketplace install <domain>
            .then(Commands.literal("install")
               .then(Commands.argument("domain", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, getNonInstalledMarketplaceDomains()))
                  .executes(ctx -> {
                     checkLoaded(ctx);
                     return install(ctx.getSource(), StringArgumentType.getString(ctx, "domain"));
                  })))
            // fiel: /heropacks marketplace uninstall <domain>
            .then(Commands.literal("uninstall")
               .then(Commands.argument("domain", StringArgumentType.word())
                  .suggests((ctx, builder) -> suggest(builder, getInstalledMarketplaceDomains()))
                  .executes(ctx -> {
                     checkLoaded(ctx);
                     return uninstall(ctx.getSource(), StringArgumentType.getString(ctx, "domain"));
                  })))
            // fiel: /heropacks marketplace update check|download <domain|*>
            .then(Commands.literal("update")
               .then(Commands.literal("check")
                  .then(Commands.argument("domain", StringArgumentType.word())
                     .suggests((ctx, builder) -> suggest(builder, getInstalledMarketplaceDomains()))
                     .executes(ctx -> {
                        checkLoaded(ctx);
                        return updateCheck(ctx.getSource(), StringArgumentType.getString(ctx, "domain"));
                     })))
               .then(Commands.literal("download")
                  .then(Commands.argument("domain", StringArgumentType.word())
                     .suggests((ctx, builder) -> suggest(builder, getInstalledMarketplaceDomains()))
                     .executes(ctx -> {
                        checkLoaded(ctx);
                        return updateDownload(ctx.getSource(), StringArgumentType.getString(ctx, "domain"));
                     })))))
         // fiel: /heropacks license <agree|deny> (somente console do servidor)
         .then(Commands.literal("license")
            .then(Commands.argument("response", StringArgumentType.word())
               .executes(ctx -> license(ctx, StringArgumentType.getString(ctx, "response"))))));
   }

   // fiel: HeroPackLoader.loaded() — durante reload lanca CommandException(commands.heropacks.reloading)
   private static void checkLoaded(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
      if (HeroPackLoader.loaded().get(() -> Boolean.TRUE).isEmpty()) {
         throw syntaxError(Component.translatable("commands.heropacks.reloading"), ctx.getInput());
      }
   }

   // fiel: tab-complete func_71516_a (sugestoes por lista)
   private static CompletableFuture<Suggestions> suggest(SuggestionsBuilder builder, List<String> values) {
      for (String value : values) {
         builder.suggest(value);
      }

      return builder.buildFuture();
   }

   // fiel: branch "list"
   private static int list(CommandSourceStack sender) {
      List<PackReference> list = HeroPackLoader.INSTANCE
         .getPacks()
         .stream()
         .sorted(PackReference.COMPARE_MARKETPLACE.thenComparing(PackReference.COMPARE_DOMAIN))
         .collect(Collectors.toList());
      if (list.isEmpty()) {
         feedback(sender, "commands.heropacks.list.none");
      } else {
         feedback(sender, "commands.heropacks.list.header", list.size());

         for (PackReference ref : list) {
            MutableComponent domain = style(ref.domain, ref.marketplace ? ChatFormatting.GOLD : ChatFormatting.YELLOW);
            MutableComponent name = style(ref.name, ChatFormatting.WHITE);
            MutableComponent c = style(
               Component.translatable("commands.heropacks.list.entry", domain, name),
               t -> t.withColor(ChatFormatting.GRAY)
            );
            if (ref.marketplace) {
               c = style(
                  Component.translatable("commands.heropacks.list.entry.marketplace", c),
                  t -> t.withColor(ChatFormatting.GOLD)
               );
            }

            sender.sendSystemMessage(c);
         }

         Collection<String> added = FiskHeroes.proxy.getMarketplaceHandler().tracker.additions();
         if (!added.isEmpty()) {
            feedback(sender, "commands.heropacks.list.reload", added.size());

            for (String domain : added) {
               sender.sendSystemMessage(
                  style(
                     Component.translatable("commands.heropacks.list.reload.entry", style(domain, ChatFormatting.GOLD)),
                     t -> t.withColor(ChatFormatting.GRAY)
                  )
               );
            }
         }
      }

      return 1;
   }

   // fiel: branch "marketplace query" (sem dominio — lista remota)
   private static int queryAll(CommandSourceStack sender) {
      List<MarketplacePack> packs = new ArrayList<>();
      feedback(sender, "commands.heropacks.marketplace.query.start");
      RemoteMarketplace.init(
         packs::add,
         () -> {
            packs.sort(MarketplacePack.DOMAIN);
            feedback(sender, "commands.heropacks.marketplace.query.success", packs.size());

            for (MarketplacePack pack : packs) {
               CFMod mod = pack.getMod();
               MutableComponent domainx = style(pack.domain, ChatFormatting.GOLD);
               MutableComponent namex = style(mod.name, ChatFormatting.WHITE);
               sender.sendSystemMessage(
                  style(
                     Component.translatable("commands.heropacks.list.entry", domainx, namex),
                     t -> t.withColor(ChatFormatting.GRAY)
                  )
               );
            }
         },
         e -> handleException(sender, e)
      );
      return 1;
   }

   // fiel: branch "marketplace query <domain>" (detalhes do pack)
   private static int queryDomain(CommandSourceStack sender, String domain) {
      feedback(sender, "commands.heropacks.marketplace.query.domain.start");
      findMarketplacePack(
         domain,
         sender,
         pack -> {
            CFMod mod = pack.getMod();
            CFFile file = mod.latestFile().getOrQueryNow();
            MutableComponent separator = style("------------------------------------", ChatFormatting.GRAY);
            sender.sendSystemMessage(separator);
            sender.sendSystemMessage(
               style(
                  Component.translatable(
                     "commands.heropacks.marketplace.query.domain.success.title",
                     style(mod.name, t -> t.withColor(ChatFormatting.GOLD).withBold(true)),
                     style(pack.domain, ChatFormatting.WHITE)
                  ),
                  t -> t.withColor(ChatFormatting.GRAY)
               )
            );
            sender.sendSystemMessage(style(Component.literal(mod.summary), t -> t.withItalic(true)));
            List<Pair<String, String>> list = new ArrayList<>();
            list.add(Pair.of("author", mod.authors[0].name));
            list.add(Pair.of("downloads", SHFormatHelper.formatNumber(mod.downloadCount)));
            list.add(Pair.of("updated", mod.dateReleased.toString()));
            list.add(Pair.of("latest", file.displayName));
            list.add(Pair.of("size", SHFormatHelper.formatFileSize(file.fileLength)));

            for (Pair<String, String> p : list) {
               sender.sendSystemMessage(
                  style(
                     Component.translatable(
                        "commands.heropacks.marketplace.query.domain.success." + p.getKey(),
                        // fiel: EnumChatFormatting.RESET + valor (reset cinza sem equivalente no 1.21.1)
                        p.getValue()
                     ),
                     t -> t.withColor(ChatFormatting.GRAY)
                  )
               );
            }

            sender.sendSystemMessage(separator);
         }
      );
      return 1;
   }

   // fiel: branch "marketplace install <domain>"
   private static int install(CommandSourceStack sender, String domain) throws CommandSyntaxException {
      File dir = setupMarketplaceDir(new StringReader(""));
      feedback(sender, "commands.heropacks.marketplace.query.domain.start");
      findMarketplacePack(
         domain,
         sender,
         pack -> {
            LocalMarketplace marketplace = LocalMarketplace.load(dir, e -> handleException(sender, e));
            if (marketplace.isInstalled(pack)) {
               error(sender, "commands.heropacks.marketplace.alreadyInstalled", pack.domain);
            } else {
               CFMod mod = pack.getMod();
               feedback(
                  sender, "commands.heropacks.marketplace.install.start", pack.domain, mod.name, mod.latestFile().getOrQueryNow().displayName
               );
               Future<MarketplaceHandler.InstallationResult> f = marketplace.install(sender, pack);
               MarketplaceHandler.InstallationResult result = getChecked(f);
               if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                  marketplace.save();
                  feedbackAll(sender, "commands.heropacks.marketplace.install.success", pack.domain);
               } else {
                  installationError(result, sender, "install", pack.domain, null);
               }
            }
         }
      );
      return 1;
   }

   // fiel: branch "marketplace uninstall <domain>"
   private static int uninstall(CommandSourceStack sender, String domain) throws CommandSyntaxException {
      feedback(sender, "commands.heropacks.marketplace.uninstall.start", domain);
      initLocalMarketplace(
         sender,
         new StringReader(""),
         marketplace -> {
            MarketplaceInstallation installation = marketplace.getInstallation(domain);
            if (installation == null) {
               error(sender, "commands.heropacks.marketplace.notInstalled", domain);
            } else {
               MarketplaceHandler.InstallationResult result = getChecked(marketplace.uninstall(sender, installation.domain));
               if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                  marketplace.save();
                  feedbackAll(sender, "commands.heropacks.marketplace.uninstall.success", installation.domain);
               } else {
                  installationError(result, sender, "uninstall", installation.domain, installation.fileName);
               }
            }
         }
      );
      return 1;
   }

   // fiel: branch "marketplace update check <domain|*>"
   private static int updateCheck(CommandSourceStack sender, String domain) throws CommandSyntaxException {
      boolean all = "*".equals(domain);
      if (all) {
         feedback(sender, "commands.heropacks.marketplace.update.start.all");
      } else {
         feedback(sender, "commands.heropacks.marketplace.update.start", domain);
      }

      initLocalMarketplace(
         sender,
         new StringReader(""),
         marketplace -> {
            if (all) {
               List<MarketplacePack> packs = new ArrayList<>();
               RemoteMarketplace.init(
                  t -> marketplace.isInstalled(t.domain),
                  packs::add,
                  () -> {
                     Iterator<MarketplacePack> iter = packs.iterator();

                     while (iter.hasNext()) {
                        MarketplacePack pack = iter.next();
                        if (marketplace.isInstalled(pack, pack.getMod().latestFile().getOrQueryNow())) {
                           iter.remove();
                        }
                     }

                     if (packs.isEmpty()) {
                        sender.sendSystemMessage(
                           style(
                              Component.translatable("commands.heropacks.marketplace.update.check.noUpdates.all"),
                              t -> t.withColor(ChatFormatting.YELLOW)
                           )
                        );
                     } else {
                        feedback(sender, "commands.heropacks.marketplace.update.check.success.all", packs.size());

                        for (MarketplacePack pack : packs) {
                           MarketplaceInstallation installationx = marketplace.getInstallation(pack.domain);
                           CFFile file = pack.getMod().latestFile().getOrQueryNow();
                           sender.sendSystemMessage(
                              style(
                                 Component.translatable(
                                    "commands.heropacks.marketplace.update.check.success.all.entry",
                                    style(pack.domain, ChatFormatting.GOLD),
                                    style(installationx.displayName, ChatFormatting.WHITE),
                                    style(file.displayName, ChatFormatting.WHITE)
                                 ),
                                 t -> t.withColor(ChatFormatting.GRAY)
                              )
                           );
                        }
                     }
                  },
                  e -> handleException(sender, e)
               );
            } else {
               MarketplaceInstallation installation = marketplace.getInstallation(domain);
               if (installation == null) {
                  error(sender, "commands.heropacks.marketplace.notInstalled", domain);
               } else {
                  findMarketplacePack(
                     domain,
                     sender,
                     pack -> {
                        CFFile file = pack.getMod().latestFile().getOrQueryNow();
                        if (installation.matches(file)) {
                           sender.sendSystemMessage(
                              style(
                                 Component.translatable("commands.heropacks.marketplace.update.check.noUpdates", pack.domain),
                                 t -> t.withColor(ChatFormatting.YELLOW)
                              )
                           );
                        } else {
                           feedback(sender, "commands.heropacks.marketplace.update.check.success", pack.domain);
                           sender.sendSystemMessage(
                              style(
                                 Component.translatable(
                                    "commands.heropacks.marketplace.update.check.success.entry",
                                    style(installation.displayName, ChatFormatting.GOLD),
                                    style(file.displayName, ChatFormatting.GOLD)
                                 ),
                                 t -> t.withColor(ChatFormatting.GRAY)
                              )
                           );
                        }
                     }
                  );
               }
            }
         }
      );
      return 1;
   }

   // fiel: branch "marketplace update download <domain|*>"
   private static int updateDownload(CommandSourceStack sender, String domain) throws CommandSyntaxException {
      // fiel: original chamava setupMarketplaceDir() aqui (dir nao usado neste branch; initLocalMarketplace chama de novo)
      setupMarketplaceDir(new StringReader(""));
      boolean all = "*".equals(domain);
      if (all) {
         feedback(sender, "commands.heropacks.marketplace.update.start.all");
      } else {
         feedback(sender, "commands.heropacks.marketplace.update.start", domain);
      }

      initLocalMarketplace(
         sender,
         new StringReader(""),
         marketplace -> {
            if (all) {
               List<MarketplacePack> packs = new ArrayList<>();
               RemoteMarketplace.init(
                  t -> marketplace.isInstalled(t.domain),
                  packs::add,
                  () -> {
                     Iterator<MarketplacePack> iter = packs.iterator();

                     while (iter.hasNext()) {
                        MarketplacePack pack = iter.next();
                        if (marketplace.isInstalled(pack, pack.getMod().latestFile().getOrQueryNow())) {
                           iter.remove();
                        }
                     }

                     if (packs.isEmpty()) {
                        sender.sendSystemMessage(
                           style(
                              Component.translatable("commands.heropacks.marketplace.update.download.noUpdates.all"),
                              t -> t.withColor(ChatFormatting.YELLOW)
                           )
                        );
                     } else {
                        List<Pair<String, Object[]>> list = new ArrayList<>();

                        for (int i = 0; i < packs.size(); i++) {
                           MarketplacePack pack = packs.get(i);
                           MarketplaceInstallation installationx = marketplace.getInstallation(pack.domain);
                           feedbackAll(
                              sender, "commands.heropacks.marketplace.update.download.start.all", pack.domain, i + 1, packs.size()
                           );
                           CFFile file = pack.getMod().latestFile().getOrQueryNow();
                           MarketplaceHandler.InstallationResult result = getChecked(marketplace.update(sender, pack));
                           if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                              list.add(
                                 Pair.of(
                                    "commands.heropacks.marketplace.update.download.success.all.entry",
                                    new Object[]{
                                       style(pack.domain, ChatFormatting.GOLD),
                                       style(installationx.displayName, ChatFormatting.WHITE),
                                       style(file.displayName, ChatFormatting.WHITE)
                                    }
                                 )
                              );
                              // fiel: return original dentro do for — sai do Runnable apos o 1o sucesso (bug preservado)
                              return;
                           }

                           installationError(result, sender, "update.download", pack.domain, installationx.fileName);
                        }

                        if (list.isEmpty()) {
                           feedbackAll(sender, "commands.heropacks.marketplace.update.download.allFailed");
                        } else {
                           marketplace.save();
                           feedbackAll(sender, "commands.heropacks.marketplace.update.download.success.all", list.size());
                           list.forEach(
                              p -> feedbackAll(sender, t -> t.withColor(ChatFormatting.GRAY), p.getKey(), p.getValue())
                           );
                        }
                     }
                  },
                  e -> handleException(sender, e)
               );
            } else {
               MarketplaceInstallation installation = marketplace.getInstallation(domain);
               if (installation == null) {
                  error(sender, "commands.heropacks.marketplace.notInstalled", domain);
               } else {
                  findMarketplacePack(
                     domain,
                     sender,
                     pack -> {
                        CFFile file = pack.getMod().latestFile().getOrQueryNow();
                        if (installation.matches(file)) {
                           sender.sendSystemMessage(
                              style(
                                 Component.translatable("commands.heropacks.marketplace.update.download.noUpdates", pack.domain),
                                 t -> t.withColor(ChatFormatting.YELLOW)
                              )
                           );
                        } else {
                           feedbackAll(sender, "commands.heropacks.marketplace.update.download.start", pack.domain);
                           MarketplaceHandler.InstallationResult result = getChecked(marketplace.update(sender, pack));
                           if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                              marketplace.save();
                              feedbackAll(
                                 sender, "commands.heropacks.marketplace.update.download.success", installation.displayName, file.displayName
                              );
                           } else {
                              installationError(result, sender, "update.download", pack.domain, installation.fileName);
                           }
                        }
                     }
                  );
               }
            }
         }
      );
      return 1;
   }

   // fiel: branch "license" (somente console do servidor)
   private static int license(CommandContext<CommandSourceStack> ctx, String response) throws CommandSyntaxException {
      checkLoaded(ctx);
      CommandSourceStack sender = ctx.getSource();
      // fiel: sender == MinecraftServer.func_71276_C() — console nao tem entidade (bloco de comando tambem nao: diverge)
      if (sender.getEntity() == null) {
         if (!"agree".equals(response) && !"deny".equals(response)) {
            sender.sendSystemMessage(Component.literal("/heropacks license <agree|deny>"));
         } else {
            ((ServerMarketplaceHandler)FiskHeroes.proxy.getMarketplaceHandler()).respond("agree".equals(response));
         }
      } else {
         throw syntaxError(Component.translatable("commands.heropacks.usage"), ctx.getInput());
      }

      return 1;
   }

   // fiel: setupMarketplaceDir (cria diretorio; lanca CommandException se impossivel)
   private static File setupMarketplaceDir(StringReader input) throws CommandSyntaxException {
      File packDir = HeroPackEngine.INSTANCE.getPackDir();
      File dir = LocalMarketplace.setupDirectory(packDir);
      if (dir == null) {
         throw syntaxError(Component.translatable("commands.heropacks.marketplace.noDirectory"), input);
      } else {
         return dir;
      }
   }

   // fiel: findMarketplacePack (busca remota; consumidor com try/catch de Exception)
   private static void findMarketplacePack(String domain, CommandSourceStack sender, HandledConsumer<MarketplacePack, Exception> consumer) {
      RemoteMarketplace.initAndSearch(domain, pack -> {
         if (pack == null) {
            error(sender, "commands.heropacks.marketplace.notFound", domain);
         } else {
            try {
               consumer.accept(pack);
            } catch (Exception e) {
               e.printStackTrace();
               handleException(sender, e);
            }
         }
      }, e -> handleException(sender, e));
   }

   // fiel: initLocalMarketplace (carrega marketplace local; consumidor com try/catch de Exception)
   private static void initLocalMarketplace(CommandSourceStack sender, StringReader input, HandledConsumer<LocalMarketplace, Exception> consumer)
      throws CommandSyntaxException {
      LocalMarketplace.init(setupMarketplaceDir(input), marketplace -> {
         try {
            consumer.accept(marketplace);
         } catch (Exception e) {
            e.printStackTrace();
            handleException(sender, e);
         }
      }, e -> handleException(sender, e), e -> handleException(sender, e));
   }

   // fiel: getChecked (desembrulha ExecutionException/MarketplaceException)
   private static <T> T getChecked(Future<T> future) throws InterruptedException, MarketplaceException {
      try {
         return future.get();
      } catch (ExecutionException e) {
         if (e.getCause() instanceof MarketplaceException) {
            throw (MarketplaceException)e.getCause();
         } else {
            throw new MarketplaceException(e.getCause());
         }
      }
   }

   // fiel: installationError (erro generico + detalhe por resultado)
   private static void installationError(MarketplaceHandler.InstallationResult result, CommandSourceStack sender, String key, String domain, String fileName) {
      error(sender, "commands.heropacks.marketplace." + key + ".error", domain);
      switch (result) {
         case NOT_FOUND:
            error(sender, "commands.heropacks.marketplace.error.notFound", fileName);
            break;
         case BUSY:
            error(sender, "commands.heropacks.marketplace.error.busy");
            break;
         case AWAITING_LICENSE:
            error(sender, "commands.heropacks.marketplace.error.awaitingLicense");
            break;
         case LICENSE_DENIED:
            error(sender, "commands.heropacks.marketplace.error.licenseDenied");
      }
   }

   // fiel: getInstalledMarketplaceDomains (marketplace carregados menos removidos, mais adicoes pendentes)
   private static List<String> getInstalledMarketplaceDomains() {
      List<String> list = HeroPackLoader.INSTANCE
         .getPacks()
         .stream()
         .filter(t -> t.marketplace && !FiskHeroes.proxy.getMarketplaceHandler().tracker.removals().contains(t.domain))
         .map(t -> t.domain)
         .collect(Collectors.toList());
      FiskHeroes.proxy.getMarketplaceHandler().tracker.additions().forEach(list::add);
      list.sort(null);
      return list;
   }

   // fiel: getNonInstalledMarketplaceDomains (cache remoto menos instalados)
   private static List<String> getNonInstalledMarketplaceDomains() {
      List<String> list = getInstalledMarketplaceDomains();
      return RemoteMarketplace.getCachedPacks().stream().map(t -> t.domain).filter(t -> !list.contains(t)).sorted().collect(Collectors.toList());
   }
}
