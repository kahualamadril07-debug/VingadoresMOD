package com.fiskmods.gameboii.games.batfish.level();

import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.Level;
import com.fiskmods.gameboii.level.LevelObject;
import java.awt.Graphics2D;
import java.util.Comparator;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class PowerupObject extends LevelObject {
   public final PowerupObject.Type type;

   public PowerupObject(float x, float y, Random random) {
      super(x, y, 8, 8);
      this.type = PowerupObject.Type.values()[random.nextInt(PowerupObject.Type.values().length)];
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      int srcY = this.type.ordinal() * this.height;
      Draw.image(g2d, BatfishGraphics.powerups, x, y, this.width * scale, this.height * scale, 0, srcY, this.width, srcY + this.height);
   }

   @Override
   public void onCollideWith(LevelObject obj) {
      if (obj instanceof BatfishPlayer && !this.isDead) {
         ((BatfishPlayer)obj).pickup(this.type);
         BatfishSounds.pop.play(1.0F, 1.0F);
         this.destroy();
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return false;
   }

   public static void doBoost(BatfishPlayer player, float speed) {
      Level level = player.level();
      if (level != null) {
         Comparator<LevelObject> c = Comparator.comparing(t -> t.getY() - player.getY());
         player.getDeltaMovement().y += speed;

         for (LevelObject obj : level.objects.stream().filter(t -> t instanceof FloorGap).sorted(c).collect(Collectors.toList())) {
            if (player.getY() <= obj.getBoundingBox().minY) {
               player.motionX = (float)(player.getDeltaMovement().x * 0.5);
               player.motionX = player.getDeltaMovement().x + (obj.getX() - player.getX()) / Math.max((obj.getBoundingBox().minY - player.getY()) / player.getDeltaMovement().y, 1.0F);
               break;
            }
         }
      }
   }

   public static class Powerup {
      public final PowerupObject.Type type;
      public int time;

      public Powerup(PowerupObject.Type type, int time) {
         this.type = type;
         this.time = time;
      }

      public Powerup(PowerupObject.Type type) {
         this(type, type.duration);
      }

      public boolean tick(BatfishPlayer player) {
         this.type.consumer.accept(player);
         return this.type.useType == PowerupObject.UseType.STACKABLE ? this.time <= 0 : --this.time < 0;
      }
   }

   public enum Type {
      BOOST(PowerupObject.UseType.TIMED, 100, p -> PowerupObject.doBoost(p, 2.0F)),
      SUPERBOOST(PowerupObject.UseType.TIMED, 100, p -> PowerupObject.doBoost(p, 4.0F)),
      STOP(PowerupObject.UseType.INSTANT, 0, p -> p.ticksPlayed = 0),
      BLADE(PowerupObject.UseType.STACKABLE, 1, p -> {}),
      BOMB(PowerupObject.UseType.STACKABLE, 1, p -> {}),
      WORLD(PowerupObject.UseType.STACKABLE, 1, p -> {});

      public final PowerupObject.UseType useType;
      public final int duration;
      public final Consumer<BatfishPlayer> consumer;

      Type(PowerupObject.UseType useType, int duration, Consumer<BatfishPlayer> consumer) {
         this.useType = useType;
         this.duration = duration;
         this.consumer = consumer;
      }
   }

   public enum UseType {
      TIMED,
      INSTANT,
      STACKABLE;

      UseType() {
      }
   }
}
