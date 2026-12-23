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
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import com.fiskmods.heroes.common.command.CommandException;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import com.fiskmods.heroes.common.compat.ChatComponentText;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;

public class CommandHeroPacks extends CommandSH {
   public CommandHeroPacks() {
      super("heropacks", 3);
   }

   public void processCommand(ICommandSender sender, String[] args) {
      HeroPackLoader.loaded().ifPresent(() -> this.processCommandUnsafe(sender, args), () -> {
         throw new CommandException("commands.heropacks.reloading", new Object[0]);
      });
   }

   private void processCommandUnsafe(ICommandSender sender, String[] args) {
      if (sender == MinecraftServer.getServer() && args.length == 2 && "license".equals(args[0])) {
         if (!"agree".equals(args[1]) && !"deny".equals(args[1])) {
            sender.sendSystemMessage(new ChatComponentText("/heropacks license <agree|deny>"));
         } else {
            ((ServerMarketplaceHandler)FiskHeroes.proxy.getMarketplaceHandler()).respond("agree".equals(args[1]));
         }
      } else {
         if (args.length > 0) {
            if ("list".equals(args[0])) {
               if (args.length != 1) {
                  throw new WrongUsageException("commands.heropacks.list.usage", new Object[0]);
               }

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
                     IChatComponent domain = style(ref.domain, ref.marketplace ? EnumChatFormatting.GOLD : EnumChatFormatting.YELLOW);
                     IChatComponent name = style(ref.name, EnumChatFormatting.WHITE);
                     IChatComponent c = style(
                        new ChatComponentTranslation("commands.heropacks.list.entry", new Object[]{domain, name}),
                        t -> t.setColor(EnumChatFormatting.GRAY)
                     );
                     if (ref.marketplace) {
                        c = style(
                           new ChatComponentTranslation("commands.heropacks.list.entry.marketplace", new Object[]{c}),
                           t -> t.setColor(EnumChatFormatting.GOLD)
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
                              new ChatComponentTranslation("commands.heropacks.list.reload.entry", new Object[]{style(domain, EnumChatFormatting.GOLD)}),
                              t -> t.setColor(EnumChatFormatting.GRAY)
                           )
                        );
                     }
                  }
               }

               return;
            }

            if ("marketplace".equals(args[0])) {
               if (args.length > 1 && "query".equals(args[1])) {
                  if (args.length == 2) {
                     List<MarketplacePack> packs = new ArrayList<>();
                     feedback(sender, "commands.heropacks.marketplace.query.start");
                     RemoteMarketplace.init(
                        packs::add,
                        () -> {
                           packs.sort(MarketplacePack.DOMAIN);
                           feedback(sender, "commands.heropacks.marketplace.query.success", packs.size());

                           for (MarketplacePack pack : packs) {
                              CFMod mod = pack.getMod();
                              IChatComponent domainx = style(pack.domain, EnumChatFormatting.GOLD);
                              IChatComponent namex = style(mod.name, EnumChatFormatting.WHITE);
                              sender.sendSystemMessage(
                                 style(
                                    new ChatComponentTranslation("commands.heropacks.list.entry", new Object[]{domainx, namex}),
                                    t -> t.setColor(EnumChatFormatting.GRAY)
                                 )
                              );
                           }
                        },
                        e -> handleException(sender, e)
                     );
                     return;
                  }

                  if (args.length == 3) {
                     new HashMap();
                     feedback(sender, "commands.heropacks.marketplace.query.domain.start");
                     this.findMarketplacePack(
                        args[2],
                        sender,
                        pack -> {
                           CFMod mod = pack.getMod();
                           CFFile file = mod.latestFile().getOrQueryNow();
                           IChatComponent separator = style("------------------------------------", EnumChatFormatting.GRAY);
                           sender.sendSystemMessage(separator);
                           sender.sendSystemMessage(
                              style(
                                 new ChatComponentTranslation(
                                    "commands.heropacks.marketplace.query.domain.success.title",
                                    new Object[]{
                                       style(mod.name, t -> t.setColor(EnumChatFormatting.GOLD).setBold(true)),
                                       style(pack.domain, EnumChatFormatting.WHITE)
                                    }
                                 ),
                                 t -> t.setColor(EnumChatFormatting.GRAY)
                              )
                           );
                           sender.sendSystemMessage(style(new ChatComponentText(mod.summary), t -> t.setItalic(true)));
                           List<Pair<String, String>> list = new ArrayList<>();
                           list.add(Pair.of("author", mod.authors[0].name));
                           list.add(Pair.of("downloads", SHFormatHelper.formatNumber(mod.downloadCount)));
                           list.add(Pair.of("updated", mod.dateReleased.toString()));
                           list.add(Pair.of("latest", file.displayName));
                           list.add(Pair.of("size", SHFormatHelper.formatFileSize(file.fileLength)));

                           for (Pair<String, String> p : list) {
                              sender.sendSystemMessage(
                                 style(
                                    new ChatComponentTranslation(
                                       "commands.heropacks.marketplace.query.domain.success." + p.getKey(),
                                       new Object[]{EnumChatFormatting.RESET + p.getValue()}
                                    ),
                                    t -> t.setColor(EnumChatFormatting.GRAY)
                                 )
                              );
                           }

                           sender.sendSystemMessage(separator);
                        }
                     );
                     return;
                  }
               } else {
                  if (args.length > 1 && "install".equals(args[1])) {
                     if (args.length == 3) {
                        File dir = this.setupMarketplaceDir();
                        feedback(sender, "commands.heropacks.marketplace.query.domain.start");
                        this.findMarketplacePack(
                           args[2],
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
                                 MarketplaceHandler.InstallationResult result = this.getChecked(f);
                                 if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                                    marketplace.save();
                                    this.feedbackAll(sender, "commands.heropacks.marketplace.install.success", pack.domain);
                                 } else {
                                    this.installationError(result, sender, "install", pack.domain, null);
                                 }
                              }
                           }
                        );
                        return;
                     }

                     throw new WrongUsageException("commands.heropacks.marketplace.install.usage", new Object[0]);
                  }

                  if (args.length > 1 && "uninstall".equals(args[1])) {
                     if (args.length == 3) {
                        feedback(sender, "commands.heropacks.marketplace.uninstall.start", args[2]);
                        this.initLocalMarketplace(sender, marketplace -> {
                           MarketplaceInstallation installation = marketplace.getInstallation(args[2]);
                           if (installation == null) {
                              error(sender, "commands.heropacks.marketplace.notInstalled", args[2]);
                           } else {
                              MarketplaceHandler.InstallationResult result = this.getChecked(marketplace.uninstall(sender, installation.domain));
                              if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                                 marketplace.save();
                                 this.feedbackAll(sender, "commands.heropacks.marketplace.uninstall.success", installation.domain);
                              } else {
                                 this.installationError(result, sender, "uninstall", installation.domain, installation.fileName);
                              }
                           }
                        });
                        return;
                     }

                     throw new WrongUsageException("commands.heropacks.marketplace.install.usage", new Object[0]);
                  }

                  if (args.length > 1 && "update".equals(args[1])) {
                     if (args.length == 4 && "check".equals(args[2])) {
                        boolean all = "*".equals(args[3]);
                        if (all) {
                           feedback(sender, "commands.heropacks.marketplace.update.start.all");
                        } else {
                           feedback(sender, "commands.heropacks.marketplace.update.start", args[3]);
                        }

                        this.initLocalMarketplace(
                           sender,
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
                                                new ChatComponentTranslation("commands.heropacks.marketplace.update.check.noUpdates.all", new Object[0]),
                                                t -> t.setColor(EnumChatFormatting.YELLOW)
                                             )
                                          );
                                       } else {
                                          feedback(sender, "commands.heropacks.marketplace.update.check.success.all", packs.size());

                                          for (MarketplacePack pack : packs) {
                                             MarketplaceInstallation installationx = marketplace.getInstallation(pack.domain);
                                             CFFile file = pack.getMod().latestFile().getOrQueryNow();
                                             sender.sendSystemMessage(
                                                style(
                                                   new ChatComponentTranslation(
                                                      "commands.heropacks.marketplace.update.check.success.all.entry",
                                                      new Object[]{
                                                         style(pack.domain, EnumChatFormatting.GOLD),
                                                         style(installationx.displayName, EnumChatFormatting.WHITE),
                                                         style(file.displayName, EnumChatFormatting.WHITE)
                                                      }
                                                   ),
                                                   t -> t.setColor(EnumChatFormatting.GRAY)
                                                )
                                             );
                                          }
                                       }
                                    },
                                    e -> handleException(sender, e)
                                 );
                              } else {
                                 MarketplaceInstallation installation = marketplace.getInstallation(args[3]);
                                 if (installation == null) {
                                    error(sender, "commands.heropacks.marketplace.notInstalled", args[3]);
                                 } else {
                                    this.findMarketplacePack(
                                       args[3],
                                       sender,
                                       pack -> {
                                          CFFile file = pack.getMod().latestFile().getOrQueryNow();
                                          if (installation.matches(file)) {
                                             sender.sendSystemMessage(
                                                style(
                                                   new ChatComponentTranslation(
                                                      "commands.heropacks.marketplace.update.check.noUpdates", new Object[]{pack.domain}
                                                   ),
                                                   t -> t.setColor(EnumChatFormatting.YELLOW)
                                                )
                                             );
                                          } else {
                                             feedback(sender, "commands.heropacks.marketplace.update.check.success", pack.domain);
                                             sender.sendSystemMessage(
                                                style(
                                                   new ChatComponentTranslation(
                                                      "commands.heropacks.marketplace.update.check.success.entry",
                                                      new Object[]{
                                                         style(installation.displayName, EnumChatFormatting.GOLD),
                                                         style(file.displayName, EnumChatFormatting.GOLD)
                                                      }
                                                   ),
                                                   t -> t.setColor(EnumChatFormatting.GRAY)
                                                )
                                             );
                                          }
                                       }
                                    );
                                 }
                              }
                           }
                        );
                        return;
                     }

                     if (args.length == 4 && "download".equals(args[2])) {
                        File dir = this.setupMarketplaceDir();
                        boolean all = "*".equals(args[3]);
                        if (all) {
                           feedback(sender, "commands.heropacks.marketplace.update.start.all");
                        } else {
                           feedback(sender, "commands.heropacks.marketplace.update.start", args[3]);
                        }

                        this.initLocalMarketplace(
                           sender,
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
                                                new ChatComponentTranslation("commands.heropacks.marketplace.update.download.noUpdates.all", new Object[0]),
                                                t -> t.setColor(EnumChatFormatting.YELLOW)
                                             )
                                          );
                                       } else {
                                          List<Pair<String, Object[]>> list = new ArrayList<>();

                                          for (int i = 0; i < packs.size(); i++) {
                                             MarketplacePack pack = packs.get(i);
                                             MarketplaceInstallation installationx = marketplace.getInstallation(pack.domain);
                                             this.feedbackAll(
                                                sender, "commands.heropacks.marketplace.update.download.start.all", pack.domain, i + 1, packs.size()
                                             );
                                             CFFile file = pack.getMod().latestFile().getOrQueryNow();
                                             MarketplaceHandler.InstallationResult result = this.getChecked(marketplace.update(sender, pack));
                                             if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                                                list.add(
                                                   Pair.of(
                                                      "commands.heropacks.marketplace.update.download.success.all.entry",
                                                      new Object[]{
                                                         style(pack.domain, EnumChatFormatting.GOLD),
                                                         style(installationx.displayName, EnumChatFormatting.WHITE),
                                                         style(file.displayName, EnumChatFormatting.WHITE)
                                                      }
                                                   )
                                                );
                                                return;
                                             }

                                             this.installationError(result, sender, "update.download", pack.domain, installationx.fileName);
                                          }

                                          if (list.isEmpty()) {
                                             this.feedbackAll(sender, "commands.heropacks.marketplace.update.download.allFailed");
                                          } else {
                                             marketplace.save();
                                             this.feedbackAll(sender, "commands.heropacks.marketplace.update.download.success.all", list.size());
                                             list.forEach(
                                                p -> this.feedbackAll(sender, t -> t.setColor(EnumChatFormatting.GRAY), p.getKey(), p.getValue())
                                             );
                                          }
                                       }
                                    },
                                    e -> handleException(sender, e)
                                 );
                              } else {
                                 MarketplaceInstallation installation = marketplace.getInstallation(args[3]);
                                 if (installation == null) {
                                    error(sender, "commands.heropacks.marketplace.notInstalled", args[3]);
                                 } else {
                                    this.findMarketplacePack(
                                       args[3],
                                       sender,
                                       pack -> {
                                          CFFile file = pack.getMod().latestFile().getOrQueryNow();
                                          if (installation.matches(file)) {
                                             sender.sendSystemMessage(
                                                style(
                                                   new ChatComponentTranslation(
                                                      "commands.heropacks.marketplace.update.download.noUpdates", new Object[]{pack.domain}
                                                   ),
                                                   t -> t.setColor(EnumChatFormatting.YELLOW)
                                                )
                                             );
                                          } else {
                                             this.feedbackAll(sender, "commands.heropacks.marketplace.update.download.start", pack.domain);
                                             MarketplaceHandler.InstallationResult result = this.getChecked(marketplace.update(sender, pack));
                                             if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                                                marketplace.save();
                                                this.feedbackAll(
                                                   sender, "commands.heropacks.marketplace.update.download.success", installation.displayName, file.displayName
                                                );
                                             } else {
                                                this.installationError(result, sender, "update.download", pack.domain, installation.fileName);
                                             }
                                          }
                                       }
                                    );
                                 }
                              }
                           }
                        );
                        return;
                     }

                     throw new WrongUsageException("commands.heropacks.marketplace.update.usage", new Object[0]);
                  }
               }

               throw new WrongUsageException("commands.heropacks.marketplace.usage", new Object[0]);
            }
         }

         throw new WrongUsageException("commands.heropacks.usage", new Object[0]);
      }
   }

   private File setupMarketplaceDir() {
      File packDir = HeroPackEngine.INSTANCE.getPackDir();
      File dir = LocalMarketplace.setupDirectory(packDir);
      if (dir == null) {
         throw new CommandException("commands.heropacks.marketplace.noDirectory", new Object[0]);
      } else {
         return dir;
      }
   }

   private void findMarketplacePack(String domain, ICommandSender sender, HandledConsumer<MarketplacePack, Exception> consumer) {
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

   private void initLocalMarketplace(ICommandSender sender, HandledConsumer<LocalMarketplace, Exception> consumer) {
      LocalMarketplace.init(this.setupMarketplaceDir(), marketplace -> {
         try {
            consumer.accept(marketplace);
         } catch (Exception e) {
            e.printStackTrace();
            handleException(sender, e);
         }
      }, e -> handleException(sender, e), e -> handleException(sender, e));
   }

   private <T> T getChecked(Future<T> future) throws InterruptedException, MarketplaceException {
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

   private void installationError(MarketplaceHandler.InstallationResult result, ICommandSender sender, String key, String domain, String fileName) {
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

   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      if (args.length == 1) {
         return getListOfStringsMatchingLastWord(args, new String[]{"list", "marketplace"});
      }

      if ("marketplace".equals(args[0])) {
         if (args.length == 2) {
            return getListOfStringsMatchingLastWord(args, new String[]{"query", "install", "uninstall", "update"});
         }

         if (args.length == 3 && "query".equals(args[1])) {
            return getListOfStringsFromIterableMatchingLastWord(args, RemoteMarketplace.getCachedPacks().stream().map(t -> t.domain).collect(Collectors.toList()));
         }

         if (args.length == 3 && "install".equals(args[1])) {
            return getListOfStringsFromIterableMatchingLastWord(args, this.getNonInstalledMarketplaceDomains());
         }

         if (args.length == 3 && "update".equals(args[1])) {
            return getListOfStringsMatchingLastWord(args, new String[]{"check", "download"});
         }

         if (args.length == 3 && "uninstall".equals(args[1]) || args.length == 4 && "update".equals(args[1])) {
            return getListOfStringsFromIterableMatchingLastWord(args, this.getInstalledMarketplaceDomains());
         }
      }

      return null;
   }

   private List<String> getInstalledMarketplaceDomains() {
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

   private List<String> getNonInstalledMarketplaceDomains() {
      List<String> list = this.getInstalledMarketplaceDomains();
      return RemoteMarketplace.getCachedPacks().stream().map(t -> t.domain).filter(t -> !list.contains(t)).sorted().collect(Collectors.toList());
   }
}
