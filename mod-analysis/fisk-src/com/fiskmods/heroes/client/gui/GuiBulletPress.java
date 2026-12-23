package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.container.ContainerBulletPress;
import com.fiskmods.heroes.common.item.ItemBullet;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Rectangle;
import java.util.Collections;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiBulletPress extends GuiContainer {
   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/gui/container/bullet_press.png");
   private final ContainerBulletPress container = (ContainerBulletPress)this.field_147002_h;

   public GuiBulletPress(InventoryPlayer inventoryPlayer, TileEntityBulletPress tile) {
      super(new ContainerBulletPress(inventoryPlayer, tile));
      this.field_147000_g = 168;
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      String s = I18n.func_135052_a("gui.bullet_press", new Object[0]);
      this.field_146289_q.func_78276_b(s, (this.field_146999_f - this.field_146289_q.func_78256_a(s)) / 2, 6, 4210752);
      this.field_146289_q.func_78276_b(I18n.func_135052_a("container.inventory", new Object[0]), 8, this.field_147000_g - 94, 4210752);
      if (this.field_146297_k.field_71439_g.field_71071_by.func_70445_o() == null) {
         mouseX -= this.field_147003_i;
         mouseY -= this.field_147009_r;
         s = null;
         if (new Rectangle(69, 42, 30, 11).contains(mouseX, mouseY)) {
            BulletCasing casing = BulletCasing.REGISTRY.fromStack(this.container.craftMatrix.func_70301_a(1));
            if (casing != null) {
               s = I18n.func_135052_a(
                  "gui.bullet_press.tolerance",
                  new Object[]{ItemBullet.BAR_COLORS[casing.tolerance - 1].toString() + casing.tolerance + ItemBullet.getStrengthString(casing.tolerance)}
               );
            }
         }

         if (new Rectangle(69, 53, 30, 11).contains(mouseX, mouseY)) {
            BulletPropellant propellant = BulletPropellant.REGISTRY.fromStack(this.container.craftMatrix.func_70301_a(2));
            if (propellant != null) {
               s = I18n.func_135052_a(
                  "gui.bullet_press.power",
                  new Object[]{ItemBullet.BAR_COLORS[propellant.power - 1].toString() + propellant.power + ItemBullet.getStrengthString(propellant.power)}
               );
            }
         }

         if (s != null) {
            this.drawHoveringText(Collections.singletonList(s), mouseX, mouseY, this.field_146289_q);
            SHRenderHelper.setupRenderItemIntoGUI();
         }
      }
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.field_146297_k.func_110434_K().func_110577_a(TEXTURE);
      this.func_73729_b(this.field_147003_i, this.field_147009_r, 0, 0, this.field_146999_f, this.field_147000_g);
      BulletCasing casing = BulletCasing.REGISTRY.fromStack(this.container.craftMatrix.func_70301_a(1));
      BulletPropellant propellant = BulletPropellant.REGISTRY.fromStack(this.container.craftMatrix.func_70301_a(2));
      if (casing != null) {
         EnumChatFormatting c = ItemBullet.BAR_COLORS[casing.tolerance - 1];
         SHRenderHelper.setChatColor(c, false);
         this.func_73729_b(this.field_147003_i + 71, this.field_147009_r + 44, 176, 21, casing.tolerance * 5, 6);
         SHRenderHelper.setChatColor(c, true);
         this.func_73729_b(this.field_147003_i + 71, this.field_147009_r + 44, 176, 27, casing.tolerance * 5, 6);
      }

      if (propellant != null) {
         EnumChatFormatting c = ItemBullet.BAR_COLORS[propellant.power - 1];
         SHRenderHelper.setChatColor(c, false);
         this.func_73729_b(this.field_147003_i + 71, this.field_147009_r + 55, 176, 21, propellant.power * 5, 6);
         SHRenderHelper.setChatColor(c, true);
         this.func_73729_b(this.field_147003_i + 71, this.field_147009_r + 55, 176, 27, propellant.power * 5, 6);
         if (casing != null && propellant.power > casing.tolerance) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.func_73729_b(this.field_147003_i + 73, this.field_147009_r + 19, 176, 0, 28, 21);
         }
      }
   }
}
