// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.GameboiiMath;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishDialogue;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import com.fiskmods.gameboii.games.batfish.level.BatfishLevel;
import com.fiskmods.gameboii.games.batfish.level.BatfishPlayer;
import com.fiskmods.gameboii.games.batfish.level.PowerupObject;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.FilteredLevelCanvas;
import com.fiskmods.gameboii.graphics.screen.ConsoleButtonType;
import com.fiskmods.gameboii.level.LevelObject;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class ScreenIngame extends BatfishScreen {
   private static final Comparator<LevelObject> RENDER_ORDER = Comparator.comparingInt(LevelObject::depthPlane);
   public static final boolean DEBUG = false;
   public static final int SCALE = 3;
   private final BatfishLevel level = new BatfishLevel().reset();
   private FilteredLevelCanvas canvas;
   private boolean dialoguePrompt;

   public ScreenIngame(boolean newGame) {
      super(STYLE);
      this.dialoguePrompt = newGame;
   }

   @Override
   public void initScreen() {
      this.canvas = new FilteredLevelCanvas(this.width, this.height, this::filterPixels);
      PowerupObject.Powerup p = Batfish.INSTANCE.player.getPowerup(PowerupObject.Type.WORLD);
      if (p != null && p.time > 0) {
         this.addConsoleButton(ConsoleButtonType.C, "Use 'World'", () -> this.useWorld(Batfish.INSTANCE.player));
      }

      this.addConsoleButton(ConsoleButtonType.Z, "Pause", () -> Engine.displayScreen(new ScreenPause(this)));
   }

   private void useWorld(BatfishPlayer player) {
      PowerupObject.Powerup p = player.getPowerup(PowerupObject.Type.WORLD);
      if (p != null && p.time > 0) {
         p.time--;
         Batfish.INSTANCE.worldPowerup = 100;
         BatfishSounds.world.play(1.0F, 1.0F);
         this.onOpenScreen();
      }
   }

   @Override
   public void update() {
      this.level.onUpdate();
      if (this.dialoguePrompt) {
         Batfish.INSTANCE.player.startDialogue(BatfishDialogue.PRO_1, true);
         this.dialoguePrompt = false;
      }
   }

   @Override
   public void draw(Graphics2D g2d) {
      float prevRenderTick = Engine.system().partialTicks();
      if (Engine.getScreen() != this) {
         Engine.system().setPartialTicks(1.0F);
      }

      BatfishPlayer p = Batfish.INSTANCE.player;
      this.drawLevel(this.canvas.graphics, p);
      g2d.drawImage(this.canvas.image, this.canvas, 0, 0);
      this.drawHUD(g2d, p);
      super.draw(g2d);
      Engine.system().setPartialTicks(prevRenderTick);
   }

   public void drawLevel(Graphics2D g2d, BatfishPlayer p) {
      double altitude = GameboiiMath.interpolate(p.posY, p.prevPosY);
      g2d.setColor(new Color(BatfishGraphics.sky_gradient[0]));
      g2d.fillRect(0, 0, this.width, this.height);
      if (BatfishGraphics.sky_gradient.length > 0) {
         double heightPos = altitude * 64.0 / 9.0 / 8000.0;
         int i = Math.min(GameboiiMath.floor(heightPos), BatfishGraphics.sky_gradient.length - 1);
         if (i > 1) {
            g2d.setColor(new Color(BatfishGraphics.sky_gradient[i]));
            g2d.fillRect(0, 0, this.width, this.height);
         }

         Random rand = new Random();

         for (int var12 = 0; var12 < this.height; var12++) {
            rand.setSeed(GameboiiMath.floor(heightPos / 64.0 * 9.0 * 8000.0 / 8.0 - var12) * 184594917L);

            for (int x = 0; x < this.width; x++) {
               if (rand.nextFloat() < 0.001) {
                  int opacity = GameboiiMath.clamp((int)(Math.min(heightPos / 100.0, 1.0) * rand.nextInt(200) * rand.nextDouble()), 0, 255);
                  if (opacity > 0) {
                     g2d.setColor(new Color(opacity << 24 | 16777215, true));
                     g2d.fillRect(x - 1, var12 - 1, 2, 2 + GameboiiMath.floor(Math.max(p.motionY, 0.0F) * 0.5));
                  }
               }
            }
         }
      }

      for (LevelObject obj : this.level.objects.stream().sorted(RENDER_ORDER).collect(Collectors.toList())) {
         int x = getScreenPosX(this.width, GameboiiMath.interpolate(obj.posX, obj.prevPosX) - obj.width / 2.0F);
         int y = getScreenPosY(this.height, altitude, GameboiiMath.interpolate(obj.posY, obj.prevPosY));
         obj.draw(g2d, this, x, y, this.width, this.height, 3);
      }
   }

   public void drawHUD(Graphics2D g2d, BatfishPlayer p) {
      List<PowerupObject.Powerup> powerups = new ArrayList<>();
      int x = 70;
      this.drawCoinCount(g2d, x, 30, p.currentCoins, false);

      for (PowerupObject.Type type : PowerupObject.Type.values()) {
         PowerupObject.Powerup powerup = p.getPowerup(type);
         if (powerup != null) {
            powerups.add(powerup);
         }
      }

      g2d.setFont(BatfishGraphics.BUTTON_TEXT);
      this.fontRenderer.drawStringWithShadow(String.format("%.1f m", p.posY / 9.0F), x - 16, 74, 16777215, 0);
      powerups.sort(Comparator.comparing(t -> -t.time));
      int w = 32;

      for (int i = 0; i < powerups.size(); i++) {
         PowerupObject.Powerup powerup = powerups.get(i);
         int srcY = powerup.type.ordinal() * 8;
         int y = 120 + (w + 10) * i;
         Draw.imageCentered(g2d, BatfishGraphics.powerups, x, y, w, w, 0, srcY, 8, srcY + 8);
         this.fontRenderer
            .drawStringWithShadow(
               powerup.type.useType == PowerupObject.UseType.STACKABLE ? "x" + powerup.time : ticksToElapsedTime(powerup.time),
               x + w / 2 + 10,
               y + 8,
               16777215,
               0
            );
      }
   }

   public static String ticksToElapsedTime(int ticks) {
      int j = ticks / 20;
      int k = j / 60;
      j %= 60;
      return j < 10 ? k + ":0" + j : k + ":" + j;
   }

   public void filterPixels(int[] pixels) {
      int p = Batfish.INSTANCE.worldPowerup;
      if (p > 0) {
         float m = 50.0F;
         double f = Math.min(Math.sin(Math.PI * (p - m / 2.0F) / m) + 1.0, 1.0);
         if (f > 0.0) {
            BatfishPlayer player = Batfish.INSTANCE.player;
            int cx = getScreenPosX(this.width, GameboiiMath.interpolate(player.posX, player.prevPosX));
            int cy = getScreenPosY(this.height, player.height / 2.0F, 0.0);

            for (int i = 0; i < pixels.length; i++) {
               int rgb = pixels[i];
               int r = (rgb & 0xFF0000) >> 16;
               int g = (rgb & 0xFF00) >> 8;
               int b = rgb & 0xFF;
               int x = i % this.width - cx;
               int y = i / this.width - cy;
               double d = Math.max((1.0 - Math.abs(Math.sin(Math.sqrt(x * x + y * y) / this.height - f))) * Math.sin(f * Math.PI), 0.0);
               r = (int)GameboiiMath.interpolate(r, 255 - r, d);
               g = (int)GameboiiMath.interpolate(g, 255 - g, d);
               b = (int)GameboiiMath.interpolate(b, 255 - b, d);
               pixels[i] = r << 16 | g << 8 | b;
            }
         }
      }
   }

   public static int getScreenPosX(int width, double minX) {
      return width / 2 + (int)Math.round(minX) * 3;
   }

   public static int getScreenPosY(int height, double playerY, double maxY) {
      return height / 3 * 2 + (int)Math.round(playerY - maxY) * 3;
   }
}
