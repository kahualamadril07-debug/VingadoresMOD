// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii;

import com.fiskmods.gameboii.graphics.GameboiiFont;
import com.fiskmods.gameboii.graphics.screen.Screen;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.Buffer;
import java.nio.ByteBuffer;

public abstract class Abstract2DGame implements IGame, ISaveObject {
   protected BufferedImage canvas;
   protected Graphics2D graphics;
   public static GameboiiFont fontRenderer;
   public Screen currentScreen;
   public final int saveAllocation;
   public final int saveVersion;

   public Abstract2DGame(int allocation, int version) {
      this.saveAllocation = allocation;
      this.saveVersion = version;
   }

   @Override
   public void init(int width, int height) {
      this.preInit(width, height);
      if (this.canvas == null || this.canvas.getWidth() != width || this.canvas.getHeight() != height) {
         this.canvas = new BufferedImage(width, height, 1);
         this.graphics = (Graphics2D)this.canvas.getGraphics();
         fontRenderer = new GameboiiFont(this.graphics);
         Engine.getDisplayScreen().init(this.canvas, width, height);
         if (this.currentScreen != null) {
            this.currentScreen.onOpenScreen();
         }
      }

      if (this.currentScreen == null) {
         this.displayScreen(null);
      }

      this.postInit(width, height);
      this.draw(1.0F);
   }

   public abstract void preInit(int var1, int var2);

   public abstract void postInit(int var1, int var2);

   @Override
   public void readSaveData(byte[] data) {
      ByteBuffer buf = ByteBuffer.wrap(data);
      int protocol = buf.get() & 255;
      Engine.system().read(buf, protocol);
      this.read(buf, protocol);
   }

   @Override
   public byte[] writeSaveData() {
      ByteBuffer buf = ByteBuffer.allocate(this.saveAllocation);
      buf.put((byte)this.saveVersion);
      Engine.system().write(buf);
      this.write(buf);
      byte[] data = new byte[buf.position()];
      ((ByteBuffer)((Buffer)buf).rewind()).get(data);
      return data;
   }

   @Override
   public void keyTyped(char character, int keyCode) {
      if (this.currentScreen != null) {
         this.currentScreen.keyTyped(character, keyCode);
      }
   }

   @Override
   public void draw(float partialTicks) {
      if (this.canvas != null) {
         if (this.currentScreen != null) {
            try {
               this.currentScreen.draw(this.graphics);
            } catch (Exception e) {
               e.printStackTrace();
            }
         }

         Engine.getDisplayScreen().draw(this.canvas);
      }
   }

   @Override
   public void tick() {
      if (this.currentScreen != null) {
         this.currentScreen.update();
      }
   }

   @Override
   public void exit() {
      this.canvas = null;
      this.graphics = null;
      Engine.getDisplayScreen().clear();
      fontRenderer = null;
      this.currentScreen = null;
   }

   @Override
   public int getWidth() {
      return this.canvas != null ? this.canvas.getWidth() : 0;
   }

   @Override
   public int getHeight() {
      return this.canvas != null ? this.canvas.getHeight() : 0;
   }

   @Override
   public Screen getScreen() {
      return this.currentScreen;
   }

   @Override
   public void displayScreen(Screen screen) {
      if (screen == null) {
         screen = this.displayMenuScreen();
      }

      this.currentScreen = screen;
      screen.onOpenScreen();
   }

   public abstract Screen displayMenuScreen();
}
