// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.GameboiiMath;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.screen.ScreenIngame;
import com.fiskmods.gameboii.level.Level;
import com.fiskmods.gameboii.level.LevelObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BatfishSection {
   public static final int HEIGHT = 160;
   private final List<LevelObject> objects = new ArrayList<>();
   private boolean generator;
   private boolean prepareBoss;
   public final Random random;
   public final int yCoord;

   public BatfishSection(Random rand, int index, boolean flag) {
      int x = Engine.getWidth() / 3 / 2 - 10;
      int y = index * 160;
      this.yCoord = y;
      this.random = rand;
      this.generator = flag;
      this.prepareBoss = this.yCoord >= 72000.0F && (!flag || rand.nextInt(1) == 0);
      this.objects.add(new SupportBeam(-x, y));
      this.objects.add(new SupportBeam(x, y));
      if (index > 0) {
         int w = Engine.getWidth() / 3 / 2;
         int padding = 20;
         int x1 = w - 15;
         int i = 13;
         int left = -x1;
         int right = x1;
         int mid = GameboiiMath.getRandomIntegerInRange(rand, left + padding, right - padding);
         boolean wood = rand.nextBoolean();
         boolean hasPowerup = rand.nextInt(10) == 0;
         this.objects.add(new FloorObject(left, y, mid - left - i, wood, this.prepareBoss));
         this.objects.add(new FloorObject(mid + i, y, right - mid - i, wood, this.prepareBoss));
         this.objects.add(new FloorGap(mid - i, y, -1, wood, this.prepareBoss));
         this.objects.add(new FloorGap(mid - i, y, 1, wood, this.prepareBoss));
         if (!this.prepareBoss) {
            this.objects.add(new WarningTape(mid - i, y));
         }

         if (this.prepareBoss) {
            this.generator = false;
            this.objects.add(new SpodermenObject(this.getSafePosX(rand, left + 4, right - 4, mid, i), y, rand));
            this.objects.add(new SupportBeam(-x, y + 160));
            this.objects.add(new SupportBeam(x, y + 160));
         } else {
            float builders = rand.nextFloat() * rand.nextFloat() * 3.0F;

            for (int j = 0; j <= builders; j++) {
               this.objects.add(new BuilderObject(this.getSafePosX(rand, left + 4, right - 4, mid, i), y, rand));
            }

            int var18 = 0;
            y -= 16 + rand.nextInt(8) * 8;

            for (int j = 0; j < 3; j++) {
               for (int var19 = -2; var19 <= 2; var19++) {
                  hasPowerup = this.spawnCoin(var18 + var19 * 8, y - 8 * (j + Math.abs(var19)), rand, hasPowerup);
               }
            }
         }
      }
   }

   private int getSafePosX(Random rand, int min, int max, int mid, int midR) {
      int x = mid;

      while (x > mid - midR && x < mid + midR) {
         x = GameboiiMath.getRandomIntegerInRange(rand, min, max);
      }

      return x;
   }

   private boolean spawnCoin(int x, int y, Random rand, boolean hasPowerup) {
      if (hasPowerup && rand.nextInt(5) == 0) {
         this.objects.add(new PowerupObject(x, y, rand));
         return false;
      } else {
         this.objects.add(new CoinObject(x, y));
         return hasPowerup;
      }
   }

   public void onUpdate() {
      BatfishPlayer p = Batfish.INSTANCE.player;
      int h = Engine.getHeight();
      int minY = ScreenIngame.getScreenPosY(h, p.posY, this.yCoord);
      if (minY >= 0 && this.generator) {
         new BatfishSection(this.random, this.yCoord / 160 + 1, !this.prepareBoss).addTo((BatfishLevel)p.level);
         this.generator = false;
      }

      if (minY > h * 1.5 && !this.prepareBoss) {
         this.removeFrom(p.level);
      }
   }

   public void addTo(BatfishLevel level) {
      this.objects.forEach(level::addObject);
      level.sections.add(this);
   }

   public void removeFrom(Level level) {
      this.objects.forEach(LevelObject::destroy);
      this.objects.clear();
   }

   public boolean isEmpty() {
      return this.objects.isEmpty();
   }
}
