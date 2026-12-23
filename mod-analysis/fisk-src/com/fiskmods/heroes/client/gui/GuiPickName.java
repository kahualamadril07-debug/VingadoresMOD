package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.util.GameProfileHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public abstract class GuiPickName extends GuiScreen {
   public static List<String> recentlyUsed = new ArrayList<>();
   private final String title;
   private String name = "";

   public GuiPickName(String title) {
      this.title = title;
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.field_146292_n
         .add(new GuiButton(0, this.field_146294_l / 2 - 155, this.field_146295_m / 2 + 25, 150, 20, I18n.func_135052_a("gui.disguise.done", new Object[0])));
      this.field_146292_n
         .add(new GuiButton(1, this.field_146294_l / 2 + 5, this.field_146295_m / 2 + 25, 150, 20, I18n.func_135052_a("gui.disguise.cancel", new Object[0])));
      this.field_146292_n
         .add(new GuiButton(2, this.field_146294_l / 2 - 132, this.field_146295_m / 2 - 12, 32, 20, I18n.func_135052_a("gui.disguise.clear", new Object[0])));
      this.field_146292_n
         .add(new GuiButton(3, this.field_146294_l / 2 + 100, this.field_146295_m / 2 - 12, 32, 20, I18n.func_135052_a("gui.disguise.sort", new Object[0])));
   }

   public abstract void onDone(String var1);

   protected void func_146284_a(GuiButton button) {
      int id = button.field_146127_k;
      if (id == 0) {
         this.select();
         this.field_146297_k.field_71439_g.func_71053_j();
      } else if (id == 1) {
         this.field_146297_k.field_71439_g.func_71053_j();
      } else if (id == 2) {
         recentlyUsed.clear();
      } else if (id == 3) {
         Collections.sort(recentlyUsed);
      }

      super.func_146284_a(button);
   }

   private void select() {
      this.onDone(this.name);
   }

   protected void func_73869_a(char character, int key) {
      super.func_73869_a(character, key);
      Keyboard.enableRepeatEvents(true);
      if (ChatAllowedCharacters.func_71566_a(character) && this.field_146289_q.func_78256_a(this.name + character + "_") < 170) {
         this.name = this.name + character;
      }

      if (this.name.length() > 0 && Keyboard.isKeyDown(14)) {
         if (func_146271_m()) {
            this.name = this.name.substring(0, this.name.contains(" ") ? this.name.lastIndexOf(" ") : 0);
         } else {
            this.name = this.name.substring(0, this.name.length() - 1);
         }
      }

      if (key == 28) {
         this.select();
         this.field_146297_k.field_71439_g.func_71053_j();
      }
   }

   public boolean func_73868_f() {
      return false;
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      this.func_146276_q_();
      int x = this.field_146294_l / 2 - 45;
      int y = this.field_146295_m / 2 - 30;
      int additionalWidth = 40;
      this.func_73732_a(this.field_146289_q, this.title, this.field_146294_l / 2, y - 15, 16777215);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.field_146297_k.field_71446_o.func_110577_a(new ResourceLocation("textures/gui/container/creative_inventory/tab_item_search.png"));
      this.func_73729_b(x, y, 80, 4, 90, 12);
      this.func_73729_b(x - additionalWidth, y, 80, 4, 89, 12);
      this.func_73729_b(x + additionalWidth, y, 81, 4, 89, 12);
      this.func_73731_b(
         this.field_146289_q, this.name + (this.field_146297_k.field_71439_g.field_70173_aa % 20 >= 10 ? "" : "_"), x + 2 - additionalWidth, y + 2, 16777215
      );
      int displayY = y + 20;
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
      this.func_73729_b(x - 10 - additionalWidth, displayY - 2, 0, 0, 191, 20);
      GL11.glEnable(3553);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

      for (int i = 0; i < recentlyUsed.size(); i++) {
         String s = recentlyUsed.get(i);
         int displayX = x - 8 - additionalWidth + i * 19;
         if (mouseX >= displayX && mouseX < displayX + 16 && mouseY >= displayY && mouseY < displayY + 16) {
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            SHRenderHelper.setGlColor(65280);
            this.func_73729_b(displayX - 2, displayY - 2, 0, 0, 20, 20);
            GL11.glEnable(3553);
            this.func_73732_a(this.field_146289_q, EnumChatFormatting.ITALIC + s, displayX + 8, displayY + 20, Color.LIGHT_GRAY.getRGB());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (Mouse.isButtonDown(0)) {
               this.onDone(this.name = s);
               this.field_146297_k.field_71439_g.func_71053_j();
            }
         }

         this.field_146297_k.field_71446_o.func_110577_a(GameProfileHelper.getSkinTexture(s));
         float scale = 0.5F;
         GL11.glPushMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(displayX, displayY, 0.0F);
         GL11.glScalef(scale, 0.5F * scale, scale);
         GL11.glTranslatef(-displayX, -displayY, 0.0F);
         this.func_73729_b(displayX, displayY, 32, 64, 32, 64);
         GL11.glPopMatrix();
         scale = 0.5625F;
         GL11.glPushMatrix();
         GL11.glTranslatef(displayX - 1, displayY - 1, 0.0F);
         GL11.glScalef(scale, 0.5F * scale, scale);
         GL11.glTranslatef(-displayX + 1, -displayY + 1, 0.0F);
         this.func_73729_b(displayX - 1, displayY - 1, 160, 64, 32, 64);
         GL11.glPopMatrix();
         GL11.glPopMatrix();
      }

      super.func_73863_a(mouseX, mouseY, partialTicks);
   }
}
