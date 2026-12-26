// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.engine.InputKey;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import com.fiskmods.gameboii.graphics.screen.Screen;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;

public class ScreenCredits extends BatfishScreen {
   private final Map<String, String[]> credits = new LinkedHashMap<>();
   private final Screen prevScreen;
   private int ticks;

   public ScreenCredits(Screen screen) {
      super(STYLE);
      Batfish.INSTANCE.stopTitleTheme();
      BatfishSounds.whistle.play(1.0F, 1.0F);
      this.prevScreen = screen;
      this.credits.put("Coding", new String[]{"FiskFille"});
      this.credits.put("Story", new String[]{"FiskFille", "Marctron"});
      this.credits.put("Texturing", new String[]{"FiskFille", "Marctron"});
      this.credits.put("Music", new String[]{"Kevin MacLeod"});
      this.credits.put("Storyboarding", new String[]{"FiskFille", "Paint.NET"});
      this.credits.put("Sound design", new String[]{"Not in my house"});
      this.credits.put("Costume design", new String[]{"Joe Mama"});
      this.credits.put("Set design", new String[]{"Bob the Builder"});
      this.credits.put("Camera operator", new String[]{"Long-Neck Johnsson"});
      this.credits.put("Good use of time by", new String[]{"FiskFille"});
      Set<String> cast = new HashSet<>();
      Random rand = new Random();

      while (cast.size() < 20) {
         cast.add("Construction worker #" + (1 + rand.nextInt(100)));
      }

      this.credits.put("Cast", cast.toArray(new String[0]));
      this.credits.put("These aren't even", new String[]{"Credits A. Nymore"});
      this.credits.put("Wasting your time", new String[]{"FiskFille", "Thi S. Game"});
      this.credits.put("Based on characters by", new String[]{"FiskFille", "Marvel Comics", "Lucasfilm Ltd.", "Astrid Lindgren", "God, I guess..?"});
   }

   @Override
   public void update() {
      if (InputKey.UP.isPressed()) {
         this.ticks += 10;
      } else {
         this.ticks++;
      }

      if (this.ticks > 2500) {
         Engine.displayScreen(new ScreenMainMenu());
         Batfish.INSTANCE.titleThemeTicks = 0;
      } else if (this.ticks > 50 && Batfish.INSTANCE.player.ticksPlayed > 0) {
         Batfish.INSTANCE.player.gameBeaten = true;
         Batfish.INSTANCE.player.reset();
         BatfishCartridge.INSTANCE.trigger(0);
      }
   }

   @Override
   public void draw(Graphics2D g2d) {
      if (this.prevScreen != null) {
         this.prevScreen.draw(g2d);
      }

      float w = Math.min(Math.max(this.ticks - 10, 0) / 40.0F, 1.0F);
      int spacing = 10;
      int y = this.height + 100 - this.ticks;
      g2d.setColor(new Color(0.0F, 0.0F, 0.0F, w));
      g2d.fillRect(0, 0, this.width, this.height);
      g2d.setColor(Color.WHITE);
      g2d.setFont(BatfishGraphics.GAME_OVER);
      String s = "Batfish";
      g2d.drawString(s, this.width / 2 - this.fontRenderer.getStringWidth(s) / 2, y);
      g2d.setFont(BatfishGraphics.BUTTON_TEXT);
      y += 20;

      for (Entry<String, String[]> e : this.credits.entrySet()) {
         y += 40;
         g2d.drawString(e.getKey(), this.width / 2 - this.fontRenderer.getStringWidth(e.getKey()) - spacing, y);

         for (String s1 : e.getValue()) {
            g2d.drawString(s1, this.width / 2 + spacing, y);
            y += 30;
         }
      }

      w = Math.min(Math.max(this.ticks - 2300, 0) / 60.0F, 1.0F);
      w -= Math.min(Math.max(this.ticks - 2400, 0) / 60.0F, 1.0F);
      s = "Batfish will return";
      g2d.setFont(BatfishGraphics.GAME_OVER);
      g2d.setColor(new Color(1.0F, 1.0F, 1.0F, w));
      g2d.drawString(s, this.width / 2 - this.fontRenderer.getStringWidth(s) / 2, this.height / 2);
   }
}
