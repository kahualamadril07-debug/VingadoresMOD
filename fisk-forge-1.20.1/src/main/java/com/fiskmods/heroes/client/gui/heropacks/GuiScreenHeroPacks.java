package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.gui.GuiScreenReloading;
import com.fiskmods.heroes.client.gui.marketplace.GuiMarketplaceError;
import com.fiskmods.heroes.client.gui.marketplace.GuiScreenMarketplace;
import com.fiskmods.heroes.common.DuplicateTrackingHashSet;
import com.fiskmods.heroes.common.SetListener;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.marketplace.LocalMarketplace;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.util.FileHelper;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.util.Util;
import net.minecraft.util.Util.EnumOS;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.fiskmods.heroes.client.compat.Sys;

@SideOnly(Side.CLIENT)
public class GuiScreenHeroPacks extends GuiScreen {
   static final Logger LOGGER = LogManager.getLogger();
   private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(
      new ThreadFactoryBuilder().setNameFormat("fiskheroes-heropacks").setDaemon(true).build()
   );
   private final GuiScreen parent;
   public final PackDiscoveryThread discovery = new PackDiscoveryThread(this);
   public final File deselectedDir;
   private GuiHeroPackAvailable availablePacks;
   private GuiHeroPackSelected selectedPacks;
   private GuiButton marketplaceButton;
   private GuiButton doneButton;
   final List<HeroPackListEntry> availableList = Collections.synchronizedList(new ArrayList<>());
   final List<HeroPackListEntry> selectedList = Collections.synchronizedList(new ArrayList<>());
   final DuplicateTrackingHashSet<String> selectedDomains = new DuplicateTrackingHashSet<>();
   String hoveredDomain;
   private final SetListener<File> packListener = new SetListener<>();
   private final SetListener<File> marketplaceListener = new SetListener<>();
   private LocalMarketplace marketplace;
   private Exception marketplaceException;
   private AtomicInteger loading = new AtomicInteger(2);
   private GuiScreenHeroPacks.ExitState exitState = GuiScreenHeroPacks.ExitState.EXIT;
   public boolean marketplaceInfo;

   public GuiScreenHeroPacks(GuiScreen screen) {
      this.parent = screen;
      File packDir = HeroPackEngine.INSTANCE.getPackDir();
      this.deselectedDir = new File(packDir, ".deselected/");
      this.deselectedDir.mkdirs();
      File dir = LocalMarketplace.setupDirectory(packDir);
      if (dir != null) {
         LocalMarketplace.init(dir, t -> {
            PackSource source = new PackSource(this, dir, true, HeroPackListEntryMarketplace.factory(this.marketplace = t));
            source.updateAndThen(() -> this.marketplaceListener.startWatching(source.keySet()));
            this.discovery.addSource(source);
         }, e -> this.marketplaceException = e, e -> Minecraft.getMinecraft().displayGuiScreen(new GuiMarketplaceError(this, e)));
      }

      PackSource enabledPacks = new PackSource(this, packDir, true, HeroPackListEntry::new);
      enabledPacks.updateAndThen(() -> {
         this.packListener.startWatching(enabledPacks.keySet());
         this.loading.decrementAndGet();
      });
      this.discovery.addSource(enabledPacks);
      this.discovery.addSource(new PackSource(this, this.deselectedDir, false, HeroPackListEntry::new).updateAndThen(this.loading::decrementAndGet));
      this.discovery.start();
   }

   public void initGui() {
      this.buttonList
         .add(
            new GuiButton(2, this.width / 2 - 154, this.height - 48, 150, 20, I18n.format("gui.heropacks.folder.open", new Object[0]))
         );
      this.buttonList
         .add(this.doneButton = new GuiButton(1, this.width / 2 + 4, this.height - 48, 150, 20, I18n.format("gui.done", new Object[0])));
      this.buttonList.add(this.marketplaceButton = new GuiMarketplaceButton(0, this.width / 2 - 154 - 24, this.height - 48));
      this.availablePacks = new GuiHeroPackAvailable(this.mc, 200, this.height, this.availableList);
      this.availablePacks.setSlotXBoundsFromLeft(this.width / 2 - 4 - 200);
      this.availablePacks.registerScrollButtons(7, 8);
      this.selectedPacks = new GuiHeroPackSelected(this, 200, this.height, this.selectedList);
      this.selectedPacks.setSlotXBoundsFromLeft(this.width / 2 + 4);
      this.selectedPacks.registerScrollButtons(7, 8);
      if (this.exitState == GuiScreenHeroPacks.ExitState.RETURNING) {
         this.exitState = GuiScreenHeroPacks.ExitState.EXIT;
      }
   }

   public void updateScreen() {
      this.marketplaceButton.enabled = this.marketplace != null && this.marketplaceException == null;
      this.doneButton.enabled = this.selectedDomains.getDuplicates().isEmpty();
   }

   public boolean isSelected(HeroPackListEntry e) {
      return this.selectedList.contains(e);
   }

   public void select(HeroPackListEntry e, boolean selected) {
      synchronized (HeroPackLoader.FILE_LOCK) {
         try {
            File f = e.packInfo.fileLocation;
            FileHelper.move(f, new File(selected ? HeroPackEngine.INSTANCE.getPackDir() : this.deselectedDir, f.getName()));
         } catch (IOException e1) {
            e1.printStackTrace();
         }
      }
   }

   protected void actionPerformed(GuiButton button) {
      if (button.enabled && this.loading.get() == 0) {
         if (button.id == 2) {
            File file = HeroPackEngine.INSTANCE.getPackDir();
            String s = file.getAbsolutePath();
            if (Util.getOSType() == EnumOS.OSX) {
               try {
                  LOGGER.info(s);
                  Runtime.getRuntime().exec(new String[]{"/usr/bin/open", s});
                  return;
               } catch (IOException e) {
                  LOGGER.error("Couldn't open file", e);
               }
            } else if (Util.getOSType() == EnumOS.WINDOWS) {
               String s1 = String.format("cmd.exe /C start \"Open file\" \"%s\"", s);

               try {
                  Runtime.getRuntime().exec(s1);
                  return;
               } catch (IOException e) {
                  LOGGER.error("Couldn't open file", e);
               }
            }

            boolean flag = false;

            try {
               Desktop.getDesktop().browse(file.toURI());
            } catch (Throwable t) {
               LOGGER.error("Couldn't open link", t);
               flag = true;
            }

            if (flag) {
               LOGGER.info("Opening via system class!");
               Sys.openURL("file://" + s);
            }
         } else if (button.id == 1) {
            if (!this.selectedDomains.getDuplicates().isEmpty()) {
               return;
            }

            this.exitState = GuiScreenHeroPacks.ExitState.DONE;
            if (!this.packListener.hasChanged() && !this.marketplaceListener.hasChanged() && (this.marketplace == null || !this.marketplace.hasToggleChanged())
               )
             {
               this.mc.displayGuiScreen(this.parent);
            } else {
               triggerReload(this.parent, this.mc);
            }
         } else if (button.id == 0 && this.marketplace != null && this.marketplaceException == null) {
            SHClientConfig.marketplacePrompt.set(1);
            SHConfig.configFile.save();
            this.exitState = GuiScreenHeroPacks.ExitState.RETURNING;
            this.mc.displayGuiScreen(new GuiScreenMarketplace(this, this.marketplace));
         }
      }
   }

   public static void triggerReload(GuiScreen parent, Minecraft mc) {
      try {
         GuiScreenReloading gui = new GuiScreenReloading();
         gui.nextGui = parent;
         mc.displayGuiScreen(gui);
         int i = HeroPackEngine.INSTANCE.reloadClient(HeroPackEngine.ResourceReloadScope.ALL, false);
         if (mc.thePlayer != null) {
            if (HeroPackEngine.getWarnings().isEmpty()) {
               mc.thePlayer.addChatMessage(new ChatComponentTranslation("commands.fiskheroes.reload.success", new Object[]{i}));
            } else {
               mc.thePlayer
                  .addChatMessage(new ChatComponentTranslation("commands.fiskheroes.reload.success.error", new Object[]{i, HeroPackEngine.getWarnings().size()}));
               HeroPackEngine.logWarnings(mc.thePlayer::addChatMessage, false, false);
            }
         } else if (!HeroPackEngine.getWarnings().isEmpty()) {
            IChatComponent line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error.startup", new Object[]{HeroPackEngine.getWarnings().size()});
            IChatComponent line2 = new ChatComponentTranslation("commands.fiskheroes.reload.error.debug", new Object[0]);
            line2.getChatStyle().setColor(EnumChatFormatting.YELLOW);
            ClientEventHandler.INSTANCE.addMessage(line1);
            ClientEventHandler.INSTANCE.addMessage(line2);
         }
      } catch (HeroPackException e) {
         e.logError(mc.thePlayer != null ? mc.thePlayer::addChatMessage : ClientEventHandler.INSTANCE::addMessage);
         e.printStackTrace();
         mc.displayGuiScreen(parent);
      }
   }

   protected void keyTyped(char c, int key) {
      super.keyTyped(c, key);
   }

   public void onGuiClosed() {
      if (this.exitState == GuiScreenHeroPacks.ExitState.EXIT) {
         EXECUTOR.submit(this::reset);
      } else {
         this.reset();
      }

      if (this.exitState != GuiScreenHeroPacks.ExitState.RETURNING) {
         this.discovery.halt();
      }
   }

   private void reset() {
      if (this.exitState == GuiScreenHeroPacks.ExitState.EXIT && this.packListener.hasChanged()) {
         synchronized (HeroPackLoader.FILE_LOCK) {
            this.packListener.additions().forEach(t -> this.returnFiles(t, HeroPackEngine.INSTANCE.getPackDir(), this.deselectedDir));
            this.packListener.removals().forEach(t -> this.returnFiles(t, this.deselectedDir, HeroPackEngine.INSTANCE.getPackDir()));
         }
      }

      if (this.marketplace != null) {
         try {
            this.marketplace.exit(this.exitState, this.marketplaceListener);
         } catch (IOException e) {
            e.printStackTrace();
         }
      }
   }

   private void returnFiles(File file, File from, File to) {
      try {
         FileHelper.returnFiles(file, from, to);
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      if (this.loading.get() == 0) {
         super.mouseClicked(mouseX, mouseY, button);
         this.availablePacks.func_148179_a(mouseX, mouseY, button);
         this.selectedPacks.func_148179_a(mouseX, mouseY, button);
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.loading.get() > 0) {
         mouseY = Integer.MIN_VALUE;
         mouseX = Integer.MIN_VALUE;
      }

      this.drawBackground(0);
      this.hoveredDomain = null;
      this.marketplaceInfo = false;
      this.availablePacks.drawScreen(mouseX, mouseY, partialTicks);
      this.selectedPacks.drawScreen(mouseX, mouseY, partialTicks);
      this.drawCenteredString(this.fontRendererObj, I18n.format("gui.heropacks.title", new Object[0]), this.width / 2, 16, 16777215);
      this.drawCenteredString(
         this.fontRendererObj, I18n.format("gui.heropacks.folder.info", new Object[0]), this.width / 2 - 77, this.height - 26, 8421504
      );
      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.loading.get() > 0) {
         SHRenderHooks.drawLoadingSquares(0.0F, 0.0F, this.width, this.height, this.zLevel);
      } else if (this.marketplaceButton.isMouseOver()) {
         if (this.marketplace == null || this.marketplaceException != null) {
            List<String> list = new ArrayList<>();
            list.add(EnumChatFormatting.RED + I18n.format("gui.heropacks.marketplace.error.button.line1", new Object[0]));
            list.add(EnumChatFormatting.GRAY + I18n.format("gui.heropacks.marketplace.error.button.line2", new Object[0]));
            list.add("");
            if (this.marketplaceException != null) {
               list.addAll(this.fontRendererObj.listFormattedStringToWidth(this.marketplaceException.getMessage(), 300));
            } else {
               list.add("null");
            }

            this.drawHoveringText(list, mouseX, mouseY, this.fontRendererObj);
         } else if (this.marketplaceButton.enabled) {
            this.drawHoveringText(
               Arrays.asList(
                  EnumChatFormatting.YELLOW + I18n.format("gui.heropacks.marketplace.title", new Object[0]),
                  I18n.format("gui.heropacks.marketplace.button.line1", new Object[0]),
                  I18n.format("gui.heropacks.marketplace.button.line2", new Object[0])
               ),
               mouseX,
               mouseY,
               this.fontRendererObj
            );
         }
      } else if (this.doneButton.isMouseOver() && !this.doneButton.enabled) {
         this.drawHoveringText(
            Collections.singletonList(EnumChatFormatting.RED + I18n.format("gui.heropacks.duplicates", new Object[0])),
            mouseX,
            mouseY,
            this.fontRendererObj
         );
      }

      if (this.hoveredDomain != null) {
         this.drawHoveringText(
            Arrays.asList(EnumChatFormatting.RED + I18n.format("gui.heropacks.duplicates.hover", new Object[0]), this.hoveredDomain),
            mouseX,
            mouseY,
            this.fontRendererObj
         );
      } else if (this.marketplaceInfo) {
         this.drawHoveringText(
            Collections.singletonList(EnumChatFormatting.YELLOW + I18n.format("gui.heropacks.marketplace.info", new Object[0])),
            mouseX,
            mouseY,
            this.fontRendererObj
         );
      }
   }

   public enum ExitState {
      EXIT,
      DONE,
      RETURNING;

      ExitState() {
      }
   }
}
