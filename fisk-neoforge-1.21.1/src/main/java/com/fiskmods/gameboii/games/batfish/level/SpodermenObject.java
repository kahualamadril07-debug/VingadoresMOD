// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishDialogue;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.LevelObject;
import com.fiskmods.gameboii.level.LivingLevelObject;
import java.awt.Graphics2D;
import java.util.Random;

public class SpodermenObject extends LivingLevelObject {
   public boolean unmasked;
   public boolean gunPointed;

   public SpodermenObject(float x, float y, Random rand) {
      super(x, y, 20, BatfishPlayer.Skin.SPODERMEN.height, rand);
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      this.drawBody(
         g2d,
         screen,
         x,
         y,
         scale,
         this.unmasked ? BatfishGraphics.robo_spodermen : BatfishPlayer.Skin.SPODERMEN.getResource(),
         this.walkDelta > 0.01 ? 2 + (int)this.walkAmount % 2 : this.ticksExisted / 8 % 2,
         this.gunPointed ? 1 : 0,
         20,
         20
      );
   }

   @Override
   public void onUpdate() {
      if (Batfish.INSTANCE.worldPowerup > 0) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
      } else {
         super.onUpdate();
      }
   }

   @Override
   public void onLivingUpdate() {
   }

   public void unmask() {
      if (!this.unmasked) {
         SpodermenMask mask = new SpodermenMask(this.posX, this.posY);
         OldSpice ship = new OldSpice(Engine.getWidth() / 3 / 2 + 18, this.posY + 40.0F);
         mask.motionX = mask.motionX + (this.facing ? -1 : 1) * 6;
         mask.motionY += 3.0F;
         ship.motionY = (float)(ship.motionY + 0.2);
         this.level.addObject(mask);
         this.level.addObject(ship);
         this.unmasked = true;
      }
   }

   public void pointGun(boolean pointed) {
      this.gunPointed = pointed;
   }

   @Override
   public void onCollideWith(LevelObject obj) {
      if (obj instanceof BatfishPlayer) {
         BatfishPlayer player = (BatfishPlayer)obj;
         this.facing = !player.facing;
         player.startDialogue(BatfishDialogue.EPI_1, false);
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return !(obj instanceof BatfishPlayer);
   }
}
