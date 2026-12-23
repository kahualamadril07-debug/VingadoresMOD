package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.ContainerDisplayHologram;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiDisplayHologram extends GuiContainer {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/display_hologram.png");
   private final TileEntityDisplayHologram tileentity;
   private GuiButton scaleButton;
   private GuiButton animationButton;

   public GuiDisplayHologram(InventoryPlayer inventoryPlayer, TileEntityDisplayHologram tile) {
      super(new ContainerDisplayHologram(inventoryPlayer, tile));
      this.tileentity = tile;
      this.field_147000_g = 176;
   }

   public void func_73866_w_() {
      super.func_73866_w_();
      this.field_146292_n
         .add(this.scaleButton = new GuiDisplayHologram.Button(0, this.field_147003_i + 17, this.field_147009_r + 19, () -> this.tileentity.normalizeScale));
      this.field_146292_n
         .add(
            this.animationButton = new GuiDisplayHologram.Button(1, this.field_147003_i + 17, this.field_147009_r + 35, () -> !this.tileentity.idleAnimations)
         );
   }

   protected void func_146284_a(GuiButton button) {
      if (button.field_146127_k == 0 || button.field_146127_k == 1) {
         this.tileentity.sendToServer(buf -> buf.writeByte(button.field_146127_k + 1));
      }
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      String s = I18n.func_135052_a(this.tileentity.func_145825_b(), new Object[0]);
      this.field_146289_q.func_78276_b(s, this.field_146999_f / 2 - this.field_146289_q.func_78256_a(s) / 2, 6, 4210752);
      this.field_146289_q.func_78276_b(I18n.func_135052_a("container.inventory", new Object[0]), 8, this.field_147000_g - 94, 4210752);
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.field_146297_k.func_110434_K().func_110577_a(TEXTURES);
      this.func_73729_b(this.field_147003_i, this.field_147009_r, 0, 0, this.field_146999_f, this.field_147000_g);
      GuiInventory.func_147046_a(
         this.field_147003_i + 124,
         this.field_147009_r + 85,
         30,
         this.field_147003_i + 124 - mouseX,
         this.field_147009_r + 85 - 50 - mouseY,
         this.field_146297_k.field_71439_g
      );
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      super.func_73863_a(mouseX, mouseY, partialTicks);
      if (this.scaleButton != null && this.scaleButton.func_146115_a()) {
         this.drawHoveringText(this.makeHoveringText("scaling", "accurate", "normalized", this.tileentity.normalizeScale), mouseX, mouseY, this.field_146289_q);
      } else if (this.animationButton != null && this.animationButton.func_146115_a()) {
         this.drawHoveringText(this.makeHoveringText("animations", "enabled", "disabled", !this.tileentity.idleAnimations), mouseX, mouseY, this.field_146289_q);
      }
   }

   private List<String> makeHoveringText(String title, String a, String b, boolean state) {
      List<String> list = new ArrayList<>();
      list.add(I18n.func_135052_a("gui.display_hologram." + title, new Object[0]));
      if (state) {
         list.add("  " + EnumChatFormatting.GRAY + I18n.func_135052_a("gui.display_hologram." + title + "." + a, new Object[0]));
         list.add("> " + EnumChatFormatting.YELLOW + I18n.func_135052_a("gui.display_hologram." + title + "." + b, new Object[0]));
      } else {
         list.add("> " + EnumChatFormatting.YELLOW + I18n.func_135052_a("gui.display_hologram." + title + "." + a, new Object[0]));
         list.add("  " + EnumChatFormatting.GRAY + I18n.func_135052_a("gui.display_hologram." + title + "." + b, new Object[0]));
      }

      return list;
   }

   private static class Button extends GuiButton {
      private final BooleanSupplier state;

      public Button(int id, int x, int y, BooleanSupplier state) {
         super(id, x, y, 13, 13, "");
         this.state = state;
      }

      public void func_146112_a(Minecraft mc, int mouseX, int mouseY) {
         if (this.field_146125_m) {
            this.field_146123_n = mouseX >= this.field_146128_h
               && mouseY >= this.field_146129_i
               && mouseX < this.field_146128_h + this.field_146120_f
               && mouseY < this.field_146129_i + this.field_146121_g;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3042);
            OpenGlHelper.func_148821_a(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            mc.func_110434_K().func_110577_a(GuiDisplayHologram.TEXTURES);
            this.func_73729_b(
               this.field_146128_h,
               this.field_146129_i,
               176 + (this.field_146123_n ? this.field_146120_f : 0),
               this.field_146127_k * 2 * this.field_146121_g + (this.state.getAsBoolean() ? this.field_146121_g : 0),
               this.field_146120_f,
               this.field_146121_g
            );
         }
      }
   }
}
