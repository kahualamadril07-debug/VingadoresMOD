package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.texture.HashedBufferedImage;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.marketplace.LocalMarketplace;
import com.fiskmods.heroes.pack.AbstractHeroPackInfo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Rectangle;
import java.util.function.BiFunction;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class HeroPackListEntryMarketplace extends HeroPackListEntry {
   private final LocalMarketplace marketplace;
   protected ResourceLocation locationPackIconDisabled;

   public HeroPackListEntryMarketplace(GuiScreenHeroPacks screen, LocalMarketplace marketplace, AbstractHeroPackInfo info) {
      super(screen, info);
      this.marketplace = marketplace;
   }

   @Override
   public void func_148279_a(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX, int mouseY, boolean hovered) {
      super.func_148279_a(index, x, y, width, height, tessellator, mouseX, mouseY, hovered);
      this.mc.func_110434_K().func_110577_a(TEXTURE);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Rectangle r = new Rectangle(x + width - 10, y, 9, 11);
      boolean flag = r.contains(mouseX, mouseY);
      if (flag) {
         this.parent.marketplaceInfo = true;
      }

      Gui.func_146110_a(r.x, r.y, flag ? 9.0F : 0.0F, 64.0F, 9, 11, 256.0F, 256.0F);
      if (this.mc.field_71474_y.field_85185_A || hovered) {
         Gui.func_146110_a(x, y, this.isDisabled() ? 96.0F : 64.0F, mouseX - x < 32 ? 32.0F : 0.0F, 32, 32, 256.0F, 256.0F);
      }

      String s = I18n.func_135052_a("gui.heropacks.marketplace.icon", new Object[0]);
      this.mc
         .field_71466_p
         .func_78261_a(
            s, x + 30 - this.mc.field_71466_p.func_78256_a(s) / 2, y + 35 - this.mc.field_71466_p.field_78288_b, this.isDisabled() ? 16733525 : 16777045
         );
   }

   @Override
   protected String getName() {
      return this.isDisabled() ? EnumChatFormatting.DARK_GRAY + StringUtils.func_76338_a(super.getName()) : super.getName();
   }

   @Override
   protected String getDescription() {
      return this.isDisabled()
         ? EnumChatFormatting.RED + " " + I18n.func_135052_a("gui.heropacks.marketplace.disabled", new Object[0])
         : super.getDescription();
   }

   @Override
   protected void bindIcon() {
      HashedBufferedImage img = this.packInfo.getPackIcon();
      if (img != null && this.isDisabled()) {
         if (this.locationPackIconDisabled == null) {
            this.locationPackIconDisabled = this.getIcon(img, "-disabled", t -> TextureHelper.blackAndWhiteTexture(t.getImage()));
         }

         this.mc.func_110434_K().func_110577_a(this.locationPackIconDisabled);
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
   public boolean func_148278_a(int index, int x, int y, int mouseEvent, int relativeX, int relativeY) {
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
