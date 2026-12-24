package com.fiskmods.gameboii.games.batfish.level();

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.ISaveObject;
import com.fiskmods.gameboii.engine.Dialogue;
import com.fiskmods.gameboii.engine.InputKey;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.gameboii.games.batfish.BatfishDialogue;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.screen.BatfishScreen;
import com.fiskmods.gameboii.games.batfish.screen.ScreenIngame;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.graphics.screen.ScreenDialogue;
import com.fiskmods.gameboii.level.LivingLevelObject;
import com.fiskmods.gameboii.resource.GameResourceLoader;
import com.fiskmods.gameboii.resource.ImageResource;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;

public class BatfishPlayer extends LivingLevelObject implements ISaveObject {
   public boolean[] skinAvailable = new boolean[BatfishPlayer.Skin.values().length];
   private boolean[] skinUnlocked = new boolean[BatfishPlayer.Skin.values().length];
   private BatfishPlayer.Skin skin;
   private List<PowerupObject.Powerup> powerups = new ArrayList<>();
   public int ticksPlayed;
   public int totalCoins;
   public int currentCoins;
   public float highScore;
   public boolean onBossFloor;
   public boolean inDialogue;
   public int dialogueCooldown;
   public boolean bladeTutorial;
   public boolean bombTutorial;
   public boolean worldTutorial;
   public boolean gameBeaten;

   public BatfishPlayer() {
      super(0.0F, 0.0F, 0, 0, null);
      this.unlock(BatfishPlayer.Skin.BATFISH);
      this.setSkin(BatfishPlayer.Skin.BATFISH);

      for (int i = 0; i < this.skinAvailable.length; i++) {
         this.skinAvailable[i] = i != BatfishPlayer.Skin.SPODERMEN.ordinal();
      }
   }

   private void readSkins(ByteBuffer buf, int length) {
      for (int i = 0; i < length; i++) {
         this.skinUnlocked[i] = buf.get() > 0;
      }

      for (int i = 0; i < length; i++) {
         this.skinAvailable[i] = buf.get() > 0;
      }
   }

   @Override
   public void read(ByteBuffer buf, int protocol) {
      this.totalCoins = buf.getInt();
      BatfishPlayer.Skin skin = BatfishPlayer.Skin.values()[Math.min(Math.max(buf.get(), 0), BatfishPlayer.Skin.values().length - 1)];
      if (protocol == 0) {
         this.readSkins(buf, 9);
      } else {
         this.readSkins(buf, this.skinUnlocked.length);
      }

      this.setSkin(skin);
      this.highScore = buf.getFloat();
      this.bladeTutorial = buf.get() > 0;
      this.bombTutorial = buf.get() > 0;
      this.worldTutorial = buf.get() > 0;
      this.gameBeaten = buf.get() > 0;
   }

   @Override
   public void write(ByteBuffer buf) {
      buf.putInt(this.totalCoins);
      buf.put((byte)this.skin.ordinal());

      for (boolean b : this.skinUnlocked) {
         buf.put((byte)(b ? 1 : 0));
      }

      for (boolean b : this.skinAvailable) {
         buf.put((byte)(b ? 1 : 0));
      }

      buf.putFloat(this.highScore);
      buf.put((byte)(this.bladeTutorial ? 1 : 0));
      buf.put((byte)(this.bombTutorial ? 1 : 0));
      buf.put((byte)(this.worldTutorial ? 1 : 0));
      buf.put((byte)(this.gameBeaten ? 1 : 0));
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      int frameX = this.onBossFloor ? (this.walkDelta > 0.01 ? 2 + (int)this.walkAmount % 2 : this.tickCount / 8 % 2) : 0;
      if (!this.onBossFloor) {
         int max = 4;

         for (int i = 0; i < max; i++) {
            float f = (float)i / max;
            int x1 = Math.round(this.getDeltaMovement().x * 2.0F * f * scale);
            int y1 = Math.round(this.getDeltaMovement().y * 2.0F * f * scale);
            g2d.setComposite(AlphaComposite.getInstance(3, f * 0.3F));
            this.drawBody(g2d, screen, x, y, scale, this.skin.getResource(), frameX, 0, 20, 20);
         }

         g2d.setComposite(AlphaComposite.getInstance(3, 1.0F));
      }

      this.drawBody(g2d, screen, x, y, scale, this.skin.getResource(), frameX, 0, 20, 20);
   }

   @Override
   public void aiStep() {
      if (this.level() != null) {
         if (this.onBossFloor) {
            this.skinAvailable[BatfishPlayer.Skin.SPODERMEN.ordinal()] = true;
         }

         float boost = 1.0F + this.ticksPlayed / 1000.0F;
         float speed = 1.0F + (boost - 1.0F) / 2.0F;
         if (Batfish.INSTANCE.currentScreen instanceof ScreenIngame) {
            if (this.onBossFloor) {
               if (!this.powerups.isEmpty()) {
                  this.powerups.clear();
               }

               if (this.onGround && InputKey.UP.isPressed()) {
                  this.getDeltaMovement().y += 10.0F;
               }

               speed = 1.0F;
            } else {
               if (Batfish.INSTANCE.worldPowerup == 0) {
                  this.motionY = (float)(this.getDeltaMovement().y + 0.25 * boost);
               } else {
                  this.getDeltaMovement().y *= 0.8F;
               }

               if (InputKey.UP.isPressed()) {
                  this.getDeltaMovement().y += 2.0F;
               }
            }

            if (InputKey.LEFT.isPressed()) {
               this.getDeltaMovement().x -= speed;
            }

            if (InputKey.RIGHT.isPressed()) {
               this.getDeltaMovement().x += speed;
            }

            this.motionX = (float)(this.getDeltaMovement().x * Math.max(1.0 - speed * 0.05, 0.8));
         }

         boolean flag = this.hasPowerup(PowerupObject.Type.BOOST) || this.hasPowerup(PowerupObject.Type.SUPERBOOST);
         this.powerups.removeIf(t -> t.tick(this));
         this.ticksPlayed++;
         if (flag && !this.hasPowerup(PowerupObject.Type.BOOST) && !this.hasPowerup(PowerupObject.Type.SUPERBOOST)) {
            this.motionX = 0.0F;
            this.motionY = 0.25F * boost;
         }

         if (this.dialogueCooldown > 0) {
            this.dialogueCooldown--;
         } else {
            this.inDialogue = false;
         }
      }
   }

   @Override
   public boolean hasGravity() {
      return this.onBossFloor;
   }

   public void reset() {
      this.totalCoins = this.totalCoins + this.currentCoins;
      this.currentCoins = 0;
      this.ticksPlayed = 0;
      this.powerups.clear();
      if (this.getY() > this.highScore) {
         this.highScore = this.getY();
      }

      this.facing = false;
      this.walkAmount = 0.0F;
      this.walkDelta = 0.0F;
      this.dialogueCooldown = 0;
      this.inDialogue = false;
      this.onBossFloor = false;
      this.motionX = 0.0F;
      this.motionY = 0.0F;
      this.setPos(0.0F, 0.0F);
      Batfish.INSTANCE.worldPowerup = 0;
      Engine.save();
   }

   public void setSkin(BatfishPlayer.Skin newSkin) {
      float f = newSkin.height - this.height;
      this.refreshDimensions(newSkin.width, newSkin.height);
      this.setPos(this.getX(), this.getY() + f);
      this.skin = newSkin;
      if (Batfish.INSTANCE.player != null) {
         Engine.save();
      }
   }

   public BatfishPlayer.Skin getSkin() {
      return this.skin;
   }

   public boolean isSkinAvailable(BatfishPlayer.Skin skin) {
      return this.skinAvailable[skin.ordinal()];
   }

   public boolean hasSkin(BatfishPlayer.Skin skin) {
      return this.skinUnlocked[skin.ordinal()];
   }

   public boolean unlock(BatfishPlayer.Skin skin) {
      if (!this.hasSkin(skin) && this.totalCoins >= skin.price) {
         this.skinUnlocked[skin.ordinal()] = true;
         this.totalCoins = this.totalCoins - skin.price;
         if (Batfish.INSTANCE.player != null) {
            Engine.save();
            if (skin == BatfishPlayer.Skin.SPODERMEN) {
               BatfishCartridge.INSTANCE.trigger(1);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void pickup(PowerupObject.Type type) {
      if (!this.bladeTutorial && type == PowerupObject.Type.BLADE) {
         Batfish.INSTANCE.player.startDialogue(BatfishDialogue.TUTORIAL_BLADE, true);
         this.bladeTutorial = true;
      } else if (!this.bombTutorial && type == PowerupObject.Type.BOMB) {
         Batfish.INSTANCE.player.startDialogue(BatfishDialogue.TUTORIAL_BOMB, true);
         this.bombTutorial = true;
      } else if (!this.worldTutorial && type == PowerupObject.Type.WORLD) {
         Batfish.INSTANCE.player.startDialogue(BatfishDialogue.TUTORIAL_WORLD, true);
         this.worldTutorial = true;
      }

      if (type.duration > 0) {
         PowerupObject.Powerup powerup = this.getPowerup(type);
         if (powerup != null) {
            powerup.time = powerup.time + type.duration;
            return;
         }

         this.powerups.add(new PowerupObject.Powerup(type));
      } else {
         type.consumer.accept(this);
      }

      if (type == PowerupObject.Type.WORLD) {
         Screen screen = Engine.getScreen();
         if (screen instanceof ScreenIngame) {
            screen.onOpenScreen();
         }
      }
   }

   public boolean hasPowerup(PowerupObject.Type type) {
      return this.powerups.stream().anyMatch(t -> t.type == type);
   }

   public PowerupObject.Powerup getPowerup(PowerupObject.Type type) {
      return this.powerups.stream().filter(t -> t.type == type).findFirst().orElse(null);
   }

   public boolean isInvulnerable() {
      return this.hasPowerup(PowerupObject.Type.BOOST) || this.hasPowerup(PowerupObject.Type.SUPERBOOST);
   }

   public void startDialogue(Dialogue dialogue, boolean pause) {
      if (!this.inDialogue) {
         Engine.displayScreen(new ScreenDialogue(BatfishScreen.STYLE, dialogue, pause));
         this.inDialogue = true;
      }

      this.dialogueCooldown = 2;
   }

   public enum Skin {
      BATFISH("Batfish", 8, 18, 0),
      FISK("FiskFille", 8, 17, 100),
      HAWK("Hawk-dude", 10, 16, 500),
      BUILDER("Panicked Builder", 8, 16, 1000, (l, s) -> l.loadGIF(s, 80, 20, 2)),
      KARLSSON("Karlsson", 6, 12, 1000),
      OBAMA("Barack Obama", 6, 14, 5000),
      VADER("Darth Vader", 8, 14, 7500),
      JESUS("Jesus Christ", 6, 14, 10000),
      SPODERMEN("Spodermen", 8, 15, 100000),
      MARC("Marctron", 8, 18, 750),
      ARNOLD("Arnold Schwarzenegger", 8, 17, 7500),
      PUTIN("Wide Putin", 8, 12, 5000);

      public static final BatfishPlayer.Skin[] SKINS;
      public int ordinal;
      public final String name;
      public final int price;
      public final int width;
      public final int height;
      public final BiFunction<GameResourceLoader, String, ImageResource> resource;

      Skin(String name, int width, int height, int price, BiFunction<GameResourceLoader, String, ImageResource> resource) {
         this.name = name;
         this.price = price;
         this.width = width;
         this.height = height;
         this.resource = resource;
      }

      Skin(String name, int width, int height, int price) {
         this(name, width, height, price, (l, s) -> l.load(s, 80, 20));
      }

      public ImageResource getResource() {
         return BatfishGraphics.player[this.ordinal()];
      }

      static {
         List<BatfishPlayer.Skin> list = new ArrayList<>(Arrays.asList(values()));
         list.sort(Comparator.comparing(t -> t.price));
         SKINS = list.toArray(new BatfishPlayer.Skin[0]);
         int i = 0;

         while (i < SKINS.length) {
            SKINS[i].ordinal = i++;
         }
      }
   }
}
