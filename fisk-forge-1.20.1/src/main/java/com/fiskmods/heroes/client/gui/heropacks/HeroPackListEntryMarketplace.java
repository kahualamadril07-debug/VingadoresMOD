package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.texture.HashedBufferedImage;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.marketplace.LocalMarketplace;
import com.fiskmods.heroes.pack.AbstractHeroPackInfo;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Rectangle;
import java.util.function.BiFunction;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class HeroPackListEntryMarketplace extends HeroPackListEntry {
   private final LocalMarketplace marketplace;
   protected ResourceLocation locationPackIconDisabled;

   public HeroPackListEntryMarketplace(GuiScreenHeroPacks screen, LocalMarketplace marketplace, AbstractHeroPackInfo info) {
      super(screen, info);
      this.marketplace = marketplace;
   }

   @Override
   public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX, int mouseY, boolean hovered) {
      super.drawEntry(index, x, y, width, height, tessellator, mouseX, mouseY, hovered);
      this.mc.getTextureManager().bindTexture(TEXTURE);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Rectangle r = new Rectangle(x + width - 10, y, 9, 11);
      boolean flag = r.contains(mouseX, mouseY);
      if (flag) {
         this.parent.marketplaceInfo = true;
      }

      Gui.drawModalRectWithCustomSizedTexture(r.x, r.y, flag ? 9.0F : 0.0F, 64.0F, 9, 11, 256.0F, 256.0F);
      if (this.mc.gameSettings.touchscreen || hovered) {
         Gui.drawModalRectWithCustomSizedTexture(x, y, this.isDisabled() ? 96.0F : 64.0F, mouseX - x < 32 ? 32.0F : 0.0F, 32, 32, 256.0F, 256.0F);
      }

      String s = I18n.format("gui.heropacks.marketplace.icon", new Object[0]);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(
            s, x + 30 - this.mc.fontRendererObj.getStringWidth(s) / 2, y + 35 - this.mc.fontRendererObj.FONT_HEIGHT, this.isDisabled() ? 16733525 : 16777045
         );
   }

   @Override
   protected String getName() {
      return this.isDisabled() ? EnumChatFormatting.DARK_GRAY + StringUtils.stripControlCodes(super.getName()) : super.getName();
   }

   @Override
   protected String getDescription() {
      return this.isDisabled()
         ? EnumChatFormatting.RED + " " + I18n.format("gui.heropacks.marketplace.disabled", new Object[0])
         : super.getDescription();
   }

   @Override
   protected void bindIcon() {
      HashedBufferedImage img = this.packInfo.getPackIcon();
      if (img != null && this.isDisabled()) {
         if (this.locationPackIconDisabled == null) {
            this.locationPackIconDisabled = this.getIcon(img, "-disabled", t -> TextureHelper.blackAndWhiteTexture(t.getImage()));
         }

         this.mc.getTextureManager().bindTexture(this.locationPackIconDisabled);
         GL11.glColor4f(0.6F, 0.6F, 0.6F, 1.0F);
      } else {
         super.bindIcon();
         if (this.isDisabled()) {
            GL11.glColor4f(0.5F, 0.5F, 0.5F, 1.0F);
         }
      }
   }

   @Override
   public boolean isDisabled() {
      return this.marketplace.isDisabled(this.packInfo.fileLocation.getName());
   }

   @Override
   protected boolean isSelectable() {
      return false;
   }

   @Override
   protected boolean isDeselectable() {
      return false;
   }

   @Override
   protected boolean isMoveable() {
      return true;
   }

   @Override
   public boolean mousePressed(int index, int x, int y, int mouseEvent, int relativeX, int relativeY) {
      if (relativeX <= 32) {
         this.marketplace.toggle(this.packInfo.fileLocation.getName());
         this.parent.discovery.markDirty();
         return true;
      } else {
         return false;
      }
   }

   public static BiFunction<GuiScreenHeroPacks, AbstractHeroPackInfo, HeroPackListEntry> factory(LocalMarketplace marketplace) {
      return (screen, info) -> new HeroPackListEntryMarketplace(screen, marketplace, info);
   }
}
