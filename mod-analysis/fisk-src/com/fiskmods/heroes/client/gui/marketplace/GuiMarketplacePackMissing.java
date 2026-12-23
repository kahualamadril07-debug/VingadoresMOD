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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;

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

   public void func_73866_w_() {
      HeroPackMarketplaceException.MissingInfo info = this.exceptions.get(0);
      this.text1 = this.field_146289_q
         .func_78271_c(I18n.func_135052_a("gui.heropacks.marketplace.error.missing.line1", new Object[0]), this.field_146294_l - 50);
      if (info.reason != null) {
         this.text2 = this.field_146289_q.func_78271_c(info.reason, this.field_146294_l - 50);
         this.line2 = I18n.func_135052_a("gui.heropacks.marketplace.error.missing.line2.reason", new Object[0]);
         this.field_146292_n
            .add(
               new GuiButton(
                  0,
                  this.field_146294_l / 2 - 100,
                  this.field_146295_m / 4 + 120 + 12,
                  I18n.func_135052_a("gui.heropacks.marketplace.error.missing.uninstall", new Object[0])
               )
            );
      } else {
         this.line2 = I18n.func_135052_a("gui.heropacks.marketplace.error.missing.line2", new Object[0]);
         this.field_146292_n
            .add(
               new GuiButton(
                  0,
                  this.field_146294_l / 2 - 154,
                  this.field_146295_m / 4 + 120 + 12,
                  150,
                  20,
                  I18n.func_135052_a("gui.heropacks.marketplace.error.missing.uninstall", new Object[0])
               )
            );
         this.field_146292_n
            .add(
               new GuiButton(
                  1,
                  this.field_146294_l / 2 + 4,
                  this.field_146295_m / 4 + 120 + 12,
                  150,
                  20,
                  I18n.func_135052_a("gui.heropacks.marketplace.error.missing.convert", new Object[0])
               )
            );
      }
   }

   protected void func_146284_a(GuiButton button) {
      if (button.field_146127_k == 0 || button.field_146127_k == 1) {
         File packDir = HeroPackEngine.INSTANCE.getPackDir();
         File dir = LocalMarketplace.setupDirectory(packDir);
         if (dir != null) {
            String domain = this.exceptions.get(0).domain;
            Consumer<MarketplaceException> error = e -> Minecraft.func_71410_x().func_147108_a(new GuiMarketplaceError(this.parent, e));
            this.loading = LocalMarketplace.init(dir, t -> {
               MarketplaceInstallation installation = t.getInstallation(domain);
               if (installation != null) {
                  MarketplaceHandler.InstallationResult result = this.getChecked(t.uninstall(this.field_146297_k.field_71439_g, domain));
                  if (result == MarketplaceHandler.InstallationResult.SUCCESS) {
                     try {
                        t.save();
                        File uninstalled = new File(t.getDirectory(), ".uninstalled/");
                        if (button.field_146127_k == 1) {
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

   public void func_73876_c() {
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
         this.field_146297_k.func_147108_a(new GuiMarketplacePackMissing(this.parent, this.exceptions.subList(1, this.exceptions.size()), this.requiresReload));
      } else {
         if (this.requiresReload) {
            GuiScreenHeroPacks.triggerReload(this.parent, this.field_146297_k);
         } else {
            this.field_146297_k.func_147108_a(this.parent);
         }
      }
   }

   protected void func_73869_a(char c, int key) {
   }

   protected void func_73864_a(int mouseX, int mouseY, int button) {
      if (this.loading == null || this.loading.isDone()) {
         super.func_73864_a(mouseX, mouseY, button);
      }
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      if (this.loading != null && !this.loading.isDone()) {
         mouseY = Integer.MIN_VALUE;
         mouseX = Integer.MIN_VALUE;
      }

      this.func_146276_q_();
      int y = this.field_146295_m / 2 - 50;
      if (this.text1 != null) {
         for (String s : this.text1) {
            this.func_73732_a(this.field_146289_q, s, this.field_146294_l / 2, y, 11184810);
            y += this.field_146289_q.field_78288_b;
         }
      }

      HeroPackMarketplaceException.MissingInfo info = this.exceptions.get(0);
      this.func_73732_a(
         this.field_146289_q,
         String.format(
            "%s (%s)", EnumChatFormatting.GOLD + info.domain + EnumChatFormatting.GRAY, EnumChatFormatting.YELLOW + info.version + EnumChatFormatting.GRAY
         ),
         this.field_146294_l / 2,
         y + 10,
         -1
      );
      y += this.field_146289_q.field_78288_b * 4;
      this.func_73732_a(this.field_146289_q, this.line2, this.field_146294_l / 2, y, -1);
      if (this.text2 != null) {
         y += this.field_146289_q.field_78288_b * 2;

         for (String s : this.text2) {
            this.func_73732_a(this.field_146289_q, EnumChatFormatting.RED + s, this.field_146294_l / 2, y, -1);
            y += this.field_146289_q.field_78288_b;
         }
      }

      super.func_73863_a(mouseX, mouseY, partialTicks);
      if (this.loading != null && !this.loading.isDone()) {
         SHRenderHooks.drawLoadingSquares(0.0F, 0.0F, this.field_146294_l, this.field_146295_m, this.field_73735_i);
      }
   }
}
