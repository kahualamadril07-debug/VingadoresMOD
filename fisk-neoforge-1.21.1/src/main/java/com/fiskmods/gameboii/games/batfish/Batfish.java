// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish;

import com.fiskmods.gameboii.Abstract2DGame;
import com.fiskmods.gameboii.games.batfish.level.BatfishPlayer;
import com.fiskmods.gameboii.games.batfish.screen.ScreenLoading;
import com.fiskmods.gameboii.games.batfish.screen.ScreenMainMenu;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.resource.IResourceListener;
import com.fiskmods.gameboii.sound.ISoundInstance;
import java.nio.ByteBuffer;
import java.util.function.Consumer;

public class Batfish extends Abstract2DGame {
   public static final Batfish INSTANCE = new Batfish();
   public static final float DIFFICULTY_SPEED = 1000.0F;
   public static final float SPACE_ALTITUDE = 8000.0F;
   public static final int TRIGGER_COMPLETE = 0;
   public static final int TRIGGER_SPODERMEN = 1;
   public BatfishPlayer player;
   public int titleThemeTicks = -1;
   public int worldPowerup;
   private boolean launched;
   public static ISoundInstance titleTheme;

   public Batfish() {
      super(1024, 1);
   }

   @Override
   public void register(Consumer<IResourceListener> listeners) {
      listeners.accept(BatfishGraphics.INSTANCE);
      listeners.accept(BatfishSounds.INSTANCE);
   }

   @Override
   public void read(ByteBuffer buf, int protocol) {
      this.player.read(buf, protocol);
   }

   @Override
   public void write(ByteBuffer buf) {
      this.player.write(buf);
   }

   @Override
   public void preInit(int width, int height) {
      if (this.player == null) {
         this.player = new BatfishPlayer();
      }
   }

   @Override
   public void postInit(int width, int height) {
   }

   @Override
   public void tick() {
      super.tick();
      if (this.titleThemeTicks > 0) {
         this.titleThemeTicks--;
      } else if (this.titleThemeTicks == 0) {
         if (titleTheme != null) {
            titleTheme.stop();
         }

         titleTheme = BatfishSounds.title.play(1.0F, 1.0F);
         this.titleThemeTicks = 1160;
      }

      if (this.worldPowerup > 0) {
         this.worldPowerup--;
      }
   }

   @Override
   public void exit() {
      super.exit();
      this.player = null;
      this.launched = false;
      this.titleThemeTicks = -1;
      this.worldPowerup = 0;
   }

   @Override
   public Screen displayMenuScreen() {
      if (!this.launched) {
         this.launched = true;
         return new ScreenLoading();
      } else {
         return new ScreenMainMenu();
      }
   }

   public void stopTitleTheme() {
      this.titleThemeTicks = -1;
      if (titleTheme != null) {
         titleTheme.stop();
         titleTheme = null;
      }
   }
}
