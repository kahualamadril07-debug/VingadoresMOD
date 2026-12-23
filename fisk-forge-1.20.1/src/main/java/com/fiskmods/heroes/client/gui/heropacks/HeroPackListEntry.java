package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.texture.HashedBufferedImage;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.pack.AbstractHeroPackInfo;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackInfo;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.GuiListExtended.IGuiListEntry;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import com.fiskmods.heroes.client.compat.TextureUtil;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class HeroPackListEntry implements IGuiListEntry, Comparable<HeroPackListEntry> {
   public static final Map<String, ResourceLocation> PACK_ICONS = new HashMap<>();
   protected static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/gui/heropacks.png");
   protected static ResourceLocation missingPackIcon;
   protected final Minecraft mc = Minecraft.getMinecraft();
   protected final GuiScreenHeroPacks parent;
   public final AbstractHeroPackInfo packInfo;
   protected ResourceLocation locationPackIcon;

   public HeroPackListEntry(GuiScreenHeroPacks screen, AbstractHeroPackInfo info) {
      this.parent = screen;
      this.packInfo = info;
   }

   public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX, int mouseY, boolean hovered) {
      if (this.parent.isSelected(this) && this.packInfo.getDomain() != null && this.parent.selectedDomains.getDuplicates().contains(this.packInfo.getDomain())) {
         int c1 = -1593896944;
         int c2 = -2146430960;
         if (this.parent.hoveredDomain != null) {
            if (!hovered && !Objects.equals(this.parent.hoveredDomain, this.packInfo.getDomain())) {
               c1 = 822022160;
               c2 = 806359056;
            } else {
               c1 = -61424;
               c2 = -1609560048;
            }
         }

         Gui.drawRect(x - 1, y - 1, x + width + 1, y + height + 1, c1);
         Gui.drawRect(x, y, x + width, y + height, c2);
      }

      this.bindIcon();
      Gui.drawModalRectWithCustomSizedTexture(x, y, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
      if ((this.mc.gameSettings.touchscreen || hovered) && this.isMoveable()) {
         this.mc.getTextureManager().bindTexture(TEXTURE);
         Gui.drawRect(x, y, x + 32, y + 32, -1601138544);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int dx = mouseX - x;
         if (this.isSelectable()) {
            Gui.drawModalRectWithCustomSizedTexture(x, y, 0.0F, dx < 32 ? 32.0F : 0.0F, 32, 32, 256.0F, 256.0F);
         } else if (this.isDeselectable()) {
            Gui.drawModalRectWithCustomSizedTexture(x, y, 32.0F, dx < 32 ? 32.0F : 0.0F, 32, 32, 256.0F, 256.0F);
         }
      }

      this.mc.fontRendererObj.drawStringWithShadow(SHRenderHelper.shortenStringToLength(this.mc.fontRendererObj, this.getName(), 157), x + 32 + 2, y + 1, 16777215);
      List list = this.mc.fontRendererObj.listFormattedStringToWidth(this.getDescription(), 157);

      for (int i = 0; i < 2 && i < list.size(); i++) {
         this.mc.fontRendererObj.drawStringWithShadow((String)list.get(i), x + 32 + 2, y + 12 + 10 * i, 8421504);
      }
   }

   protected String getName() {
      return this.packInfo.getName();
   }

   protected String getDescription() {
      return this.packInfo.getDescription();
   }

   protected ResourceLocation getIcon(HashedBufferedImage img, String variant, Function<HashedBufferedImage, BufferedImage> func) {
      return PACK_ICONS.computeIfAbsent(
         img.getHash() + variant, k -> this.mc.getTextureManager().getDynamicTextureLocation("heropackicon", new DynamicTexture(func.apply(img)))
      );
   }

   protected void bindIcon() {
      HashedBufferedImage img = this.packInfo.getPackIcon();
      if (img != null) {
         if (this.locationPackIcon == null) {
            this.locationPackIcon = this.getIcon(img, "", HashedBufferedImage::getImage);
         }

         this.mc.getTextureManager().bindTexture(this.locationPackIcon);
      } else {
         if (missingPackIcon == null) {
            HeroPackInfo info = HeroPackEngine.INSTANCE.getDefaultPack();
            DynamicTexture tex = TextureUtil.missingTexture;
            if (info != null && (img = info.getPackIcon()) != null) {
               tex = new DynamicTexture(TextureHelper.blackAndWhiteTexture(img.getImage()));
            }

            missingPackIcon = this.mc.getTextureManager().getDynamicTextureLocation("heropackicon", tex);
         }

         this.mc.getTextureManager().bindTexture(missingPackIcon);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public boolean isDisabled() {
      return false;
   }

   protected boolean isMoveable() {
      return true;
   }

   protected boolean isSelectable() {
      return this.packInfo instanceof HeroPackInfo && !this.parent.isSelected(this);
   }

   protected boolean isDeselectable() {
      return this.parent.isSelected(this);
   }

   public boolean mousePressed(int index, int x, int y, int mouseEvent, int relativeX, int relativeY) {
      if (this.isMoveable() && relativeX <= 32) {
         if (this.isSelectable()) {
            this.parent.select(this, true);
            return true;
         }

         if (this.isDeselectable()) {
            this.parent.select(this, false);
            return true;
         }
      }

      return false;
   }

   public void mouseReleased(int index, int x, int y, int mouseEvent, int relativeX, int relativeY) {
   }

   public int compareTo(HeroPackListEntry o) {
      return this.packInfo.getName().compareToIgnoreCase(o.packInfo.getName());
   }
}
