package com.fiskmods.heroes.client.gui;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.IGame;
import com.fiskmods.gameboii.engine.InputKey;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.event.KeyEvent;
import java.util.stream.IntStream;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.input.Keyboard;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiGameboii extends GuiScreen {
   public final Cartridge cartridge;
   public final IGame game;
   public boolean fullscreen;

   public GuiGameboii(Cartridge gameCartridge) {
      this.cartridge = gameCartridge;
      this.game = Engine.get(this.cartridge);
   }

   public void initGui() {
      Engine.start(this.cartridge, 576, 432);
      this.mc.gameSettings.thirdPersonView = 0;
   }

   public void handleKeyboardInput() {
      char c = Keyboard.getEventCharacter();
      int key = Keyboard.getEventKey();
      if (Keyboard.getEventKeyState()) {
         this.keyTyped(c, key);
         InputKey.KEYS.stream().filter(in -> IntStream.of(in.keys).anyMatch(k -> k == this.convertKeyCodes(key, c))).forEach(in -> in.setPressed(true));
      } else {
         InputKey.KEYS.stream().filter(in -> IntStream.of(in.keys).anyMatch(k -> k == this.convertKeyCodes(key, c))).forEach(in -> in.setPressed(false));
      }

      this.mc.dispatchKeypresses();
   }

   protected void keyTyped(char c, int key) {
      if (isShiftKeyDown()) {
         super.keyTyped(c, key);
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

   public void updateScreen() {
      if (this.mc.thePlayer.isDead) {
         this.mc.thePlayer.closeScreen();
      } else {
         try {
            this.game.tick();
         } catch (Exception e) {
            e.printStackTrace();
            this.mc.thePlayer.closeScreen();
         }
      }
   }

   public void onGuiClosed() {
      Engine.exit();
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.fullscreen) {
         float scale = this.height * 4 / 3.0F;
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
         GL11.glDisable(3553);
         this.drawTexturedModalRect(0, 0, 0, 0, this.width, this.height);
         GL11.glEnable(3553);
         GL11.glPushMatrix();
         GL11.glTranslatef((this.width - scale) / 2.0F, 0.0F, this.zLevel);
         GL11.glScalef(scale, scale, scale);
         this.game.draw(partialTicks);
         GL11.glPopMatrix();
      }
   }
}
