package com.fiskmods.heroes.client.gui;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.IGame;
import com.fiskmods.gameboii.engine.InputKey;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.event.KeyEvent;
import java.util.stream.IntStream;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiGameboii extends GuiScreen {
   public final Cartridge cartridge;
   public final IGame game;
   public boolean fullscreen;

   public GuiGameboii(Cartridge gameCartridge) {
      this.cartridge = gameCartridge;
      this.game = Engine.get(this.cartridge);
   }

   public void func_73866_w_() {
      Engine.start(this.cartridge, 576, 432);
      this.field_146297_k.field_71474_y.field_74320_O = 0;
   }

   public void func_146282_l() {
      char c = Keyboard.getEventCharacter();
      int key = Keyboard.getEventKey();
      if (Keyboard.getEventKeyState()) {
         this.func_73869_a(c, key);
         InputKey.KEYS.stream().filter(in -> IntStream.of(in.keys).anyMatch(k -> k == this.convertKeyCodes(key, c))).forEach(in -> in.setPressed(true));
      } else {
         InputKey.KEYS.stream().filter(in -> IntStream.of(in.keys).anyMatch(k -> k == this.convertKeyCodes(key, c))).forEach(in -> in.setPressed(false));
      }

      this.field_146297_k.func_152348_aa();
   }

   protected void func_73869_a(char c, int key) {
      if (func_146272_n()) {
         super.func_73869_a(c, key);
      }

      this.game.keyTyped(c, this.convertKeyCodes(key, c));
   }

   private int convertKeyCodes(int key, char c) {
      switch (key) {
         case 17:
            return 87;
         case 28:
            return 10;
         case 30:
            return 65;
         case 31:
            return 83;
         case 32:
            return 68;
         case 42:
            return 16;
         case 44:
            return 90;
         case 45:
            return 88;
         case 46:
            return 67;
         case 47:
            return 86;
         case 54:
            return 16;
         case 57:
            return 32;
         case 200:
            return 38;
         case 203:
            return 37;
         case 205:
            return 39;
         case 208:
            return 40;
         default:
            return KeyEvent.getExtendedKeyCodeForChar(c);
      }
   }

   public void func_73876_c() {
      if (this.field_146297_k.field_71439_g.field_70128_L) {
         this.field_146297_k.field_71439_g.func_71053_j();
      } else {
         try {
            this.game.tick();
         } catch (Exception e) {
            e.printStackTrace();
            this.field_146297_k.field_71439_g.func_71053_j();
         }
      }
   }

   public void func_146281_b() {
      Engine.exit();
   }

   public boolean func_73868_f() {
      return false;
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      if (this.fullscreen) {
         float scale = this.field_146295_m * 4 / 3.0F;
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
         GL11.glDisable(3553);
         this.func_73729_b(0, 0, 0, 0, this.field_146294_l, this.field_146295_m);
         GL11.glEnable(3553);
         GL11.glPushMatrix();
         GL11.glTranslatef((this.field_146294_l - scale) / 2.0F, 0.0F, this.field_73735_i);
         GL11.glScalef(scale, scale, scale);
         this.game.draw(partialTicks);
         GL11.glPopMatrix();
      }
   }
}
