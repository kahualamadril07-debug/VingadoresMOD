package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.gui.heropacks.GuiScreenHeroPacks;
import com.fiskmods.heroes.marketplace.LocalMarketplace;
import com.fiskmods.heroes.marketplace.MarketplaceException;
import com.fiskmods.heroes.marketplace.MarketplaceHandler;
import com.fiskmods.heroes.marketplace.MarketplaceInstallation;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.exception.HeroPackMarketplaceException;
import com.fiskmods.heroes.util.FileHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

@SideOnly(Side.CLIENT)
public class GuiMarketplacePackMissing extends GuiScreen {
   private final GuiScreen parent;
   private final List<HeroPackMarketplaceException.MissingInfo> exceptions;
   private boolean requiresReload;
   private List<String> text1;
   private List<String> text2;
   private String line2;
   private Future<?> loading;

   private GuiMarketplacePackMissing(GuiScreen parent, List<HeroPackMarketplaceException.MissingInfo> exceptions, boolean requiresReload) {
      this.parent = parent;
      this.exceptions = exceptions;
      this.requiresReload = requiresReload;
   }

   public GuiMarketplacePackMissing(GuiScreen parent, List<HeroPackMarketplaceException.MissingInfo> exceptions) {
      this(parent, exceptions, false);
   }

   public void initGui() {
      HeroPackMarketplaceException.MissingInfo info = this.exceptions.get(0);
      this.text1 = this.fontRendererObj
         .listFormattedStringToWidth(I18n.format("gui.heropacks.marketplace.error.missing.line1", new Object[0]), this.width - 50);
      if (info.reason != null) {
         this.text2 = this.fontRendererObj.listFormattedStringToWidth(info.reason, this.width - 50);
         this.line2 = I18n.format("gui.heropacks.marketplace.error.missing.line2.reason", new Object[0]);
         this.buttonList
            .add(
               new GuiButton(
                  0,
                  this.width / 2 - 100,
                  this.height / 4 + 120 + 12,
                  I18n.format("gui.heropacks.marketplace.error.missing.uninstall", new Object[0])
               )
            );
      } else {
         this.line2 = I18n.format("gui.heropacks.marketplace.error.missing.line2", new Object[0]);
         this.buttonList
            .add(
               new GuiButton(
                  0,
                  this.width / 2 - 154,
                  this.height / 4 + 120 + 12,
                  150,
                  20,
                  I18n.format("gui.heropacks.marketplace.error.missing.uninstall", new Object[0])
               )
            );
         this.buttonList
            .add(
               new GuiButton(
                  1,
                  this.width / 2 + 4,
                  this.height / 4 + 120 + 12,
                  150,
                  20,
                  I18n.format("gui.heropacks.marketplace.error.missing.convert", new Object[0])
               )
            );
      }
   }

   protected void actionPerformed(GuiButton button) {
      if (button.id == 0 || button.id == 1) {
         File packDir = HeroPackEngine.INSTANCE.getPackDir();
         File dir = LocalMarketplace.setupDirectory(packDir);
         if (dir != null) {
            String domain = this.exceptions.get(0).domain;
            Consumer<MarketplaceException> error = e -> Minecraft.getMinecraft().displayGuiScreen(new GuiMarketplaceError(this.parent, e));
            this.loading = LocalMarketplace.init(dir, t -> {
               MarketplaceInstallation installation = t.getInstallation(domain);
               if (installation != null) {
                  MarketplaceHandler.InstallationResult result = this.getChecked(t.uninstall(this.mc.thePlayer, domain));
                  if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                     try {
                        t.save();
                        File uninstalled = new File(t.getDirectory(), ".uninstalled/");
                        if (button.id == 1) {
                           uninstalled.mkdirs();
                           FileHelper.move(new File(uninstalled, installation.fileName), new File(packDir, installation.fileName));
                        } else {
                           this.requiresReload = true;
                           if (uninstalled.exists()) {
                              FileHelper.deleteDirectory(uninstalled, null);
                           }
                        }
                     } catch (IOException e) {
                        throw new MarketplaceException(e);
                     }
                  }
               }
            }, error, error);
         } else {
            this.proceed();
         }
      }
   }

   public void updateScreen() {
      if (this.loading != null && this.loading.isDone()) {
         this.proceed();
      }
   }

   private <T> T getChecked(Future<T> future) throws MarketplaceException {
      try {
         return future.get();
      } catch (ExecutionException | InterruptedException e) {
         if (e.getCause() instanceof MarketplaceException) {
            throw (MarketplaceException)e.getCause();
         } else {
            throw new MarketplaceException(e.getCause());
         }
      }
   }

   private void proceed() {
      if (this.exceptions.size() > 1) {
         this.mc.displayGuiScreen(new GuiMarketplacePackMissing(this.parent, this.exceptions.subList(1, this.exceptions.size()), this.requiresReload));
      } else {
         if (this.requiresReload) {
            GuiScreenHeroPacks.triggerReload(this.parent, this.mc);
         } else {
            this.mc.displayGuiScreen(this.parent);
         }
      }
   }

   protected void keyTyped(char c, int key) {
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      if (this.loading == null || this.loading.isDone()) {
         super.mouseClicked(mouseX, mouseY, button);
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.loading != null && !this.loading.isDone()) {
         mouseY = Integer.MIN_VALUE;
         mouseX = Integer.MIN_VALUE;
      }

      this.drawDefaultBackground();
      int y = this.height / 2 - 50;
      if (this.text1 != null) {
         for (String s : this.text1) {
            this.drawCenteredString(this.fontRendererObj, s, this.width / 2, y, 11184810);
            y += this.fontRendererObj.FONT_HEIGHT;
         }
      }

      HeroPackMarketplaceException.MissingInfo info = this.exceptions.get(0);
      this.drawCenteredString(
         this.fontRendererObj,
         String.format(
            "%s (%s)", EnumChatFormatting.GOLD + info.domain + EnumChatFormatting.GRAY, EnumChatFormatting.YELLOW + info.version + EnumChatFormatting.GRAY
         ),
         this.width / 2,
         y + 10,
         -1
      );
      y += this.fontRendererObj.FONT_HEIGHT * 4;
      this.drawCenteredString(this.fontRendererObj, this.line2, this.width / 2, y, -1);
      if (this.text2 != null) {
         y += this.fontRendererObj.FONT_HEIGHT * 2;

         for (String s : this.text2) {
            this.drawCenteredString(this.fontRendererObj, EnumChatFormatting.RED + s, this.width / 2, y, -1);
            y += this.fontRendererObj.FONT_HEIGHT;
         }
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.loading != null && !this.loading.isDone()) {
         SHRenderHooks.drawLoadingSquares(0.0F, 0.0F, this.width, this.height, this.zLevel);
      }
   }
}
