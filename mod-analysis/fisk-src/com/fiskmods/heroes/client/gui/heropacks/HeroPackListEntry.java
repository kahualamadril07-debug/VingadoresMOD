package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.texture.HashedBufferedImage;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.pack.AbstractHeroPackInfo;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackInfo;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiListExtended.IGuiListEntry;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class HeroPackListEntry implements IGuiListEntry, Comparable<HeroPackListEntry> {
   public static final Map<String, ResourceLocation> PACK_ICONS = new HashMap<>();
   protected static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/gui/heropacks.png");
   protected static ResourceLocation missingPackIcon;
   protected final Minecraft mc = Minecraft.func_71410_x();
   protected final GuiScreenHeroPacks parent;
   public final AbstractHeroPackInfo packInfo;
   protected ResourceLocation locationPackIcon;

   public HeroPackListEntry(GuiScreenHeroPacks screen, AbstractHeroPackInfo info) {
      this.parent = screen;
      this.packInfo = info;
   }

   public void func_148279_a(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX, int mouseY, boolean hovered) {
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

         Gui.func_73734_a(x - 1, y - 1, x + width + 1, y + height + 1, c1);
         Gui.func_73734_a(x, y, x + width, y + height, c2);
      }

      this.bindIcon();
      Gui.func_146110_a(x, y, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
      if ((this.mc.field_71474_y.field_85185_A || hovered) && this.isMoveable()) {
         this.mc.func_110434_K().func_110577_a(TEXTURE);
         Gui.func_73734_a(x, y, x + 32, y + 32, -1601138544);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int dx = mouseX - x;
         if (this.isSelectable()) {
            Gui.func_146110_a(x, y, 0.0F, dx < 32 ? 32.0F : 0.0F, 32, 32, 256.0F, 256.0F);
         } else if (this.isDeselectable()) {
            Gui.func_146110_a(x, y, 32.0F, dx < 32 ? 32.0F : 0.0F, 32, 32, 256.0F, 256.0F);
         }
      }

      this.mc.field_71466_p.func_78261_a(SHRenderHelper.shortenStringToLength(this.mc.field_71466_p, this.getName(), 157), x + 32 + 2, y + 1, 16777215);
      List list = this.mc.field_71466_p.func_78271_c(this.getDescription(), 157);

      for (int i = 0; i < 2 && i < list.size(); i++) {
         this.mc.field_71466_p.func_78261_a((String)list.get(i), x + 32 + 2, y + 12 + 10 * i, 8421504);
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
         img.getHash() + variant, k -> this.mc.func_110434_K().func_110578_a("heropackicon", new DynamicTexture(func.apply(img)))
      );
   }

   protected void bindIcon() {
      HashedBufferedImage img = this.packInfo.getPackIcon();
      if (img != null) {
         if (this.locationPackIcon == null) {
            this.locationPackIcon = this.getIcon(img, "", HashedBufferedImage::getImage);
         }

         this.mc.func_110434_K().func_110577_a(this.locationPackIcon);
      } else {
         if (missingPackIcon == null) {
            HeroPackInfo info = HeroPackEngine.INSTANCE.getDefaultPack();
            DynamicTexture tex = TextureUtil.field_111001_a;
            if (info != null && (img = info.getPackIcon()) != null) {
               tex = new DynamicTexture(TextureHelper.blackAndWhiteTexture(img.getImage()));
            }

            missingPackIcon = this.mc.func_110434_K().func_110578_a("heropackicon", tex);
         }

         this.mc.func_110434_K().func_110577_a(missingPackIcon);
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

   public boolean func_148278_a(int index, int x, int y, int mouseEvent, int relativeX, int relativeY) {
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

   public void func_148277_b(int index, int x, int y, int mouseEvent, int relativeX, int relativeY) {
   }

   public int compareTo(HeroPackListEntry o) {
      return this.packInfo.getName().compareToIgnoreCase(o.packInfo.getName());
   }
}
