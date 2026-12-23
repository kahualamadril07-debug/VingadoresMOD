package com.fiskmods.fisktag.client;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class SpectatorHandler {
   private static Vec3 motion = Vec3.createVectorHelper(0.0, 0.0, 0.0);
   private static Vec3 offset = Vec3.createVectorHelper(0.0, 0.0, 0.0);
   private static Vec3 prevOffset = Vec3.createVectorHelper(0.0, 0.0, 0.0);

   public SpectatorHandler() {
   }

   public static void reset() {
      motion = Vec3.createVectorHelper(0.0, 0.0, 0.0);
      offset = Vec3.createVectorHelper(0.0, 0.0, 0.0);
      prevOffset = Vec3.createVectorHelper(0.0, 0.0, 0.0);
   }

   public static boolean isSpectating(Player player) {
      return FTHelper.isGameInProgress(player.level) && FTPlayerData.PlayerState.get(player) == FTPlayerData.PlayerState.SPECTATING;
   }

   public static void applyTransformation(Entity entity, boolean negate) {
      Vec3 v = Vectors.interpolate(offset, prevOffset, ClientRenderHandler.renderTick);
      if (negate) {
         v = Vec3.createVectorHelper(-v.x, -v.y, -v.z);
      }

      entity.posX = entity.posX + v.x;
      entity.posY = entity.posY + v.y;
      entity.posZ = entity.posZ + v.z;
      entity.xo = entity.xo + v.x;
      entity.yo = entity.yo + v.y;
      entity.zo = entity.zo + v.z;
      entity.lastTickPosX = entity.lastTickPosX + v.x;
      entity.lastTickPosY = entity.lastTickPosY + v.y;
      entity.lastTickPosZ = entity.lastTickPosZ + v.z;
   }

   public static void update(Minecraft mc) {
      prevOffset = Vectors.copy(offset);
      Vec3 impulse = Vec3.createVectorHelper(0.0, 0.0, 0.0);
      float speed = mc.gameSettings.keyBindSprint.getIsKeyPressed() ? 0.8F : 0.4F;
      if (mc.gameSettings.keyBindLeft.getIsKeyPressed()) {
         impulse.x++;
      }

      if (mc.gameSettings.keyBindRight.getIsKeyPressed()) {
         impulse.x--;
      }

      if (mc.gameSettings.keyBindForward.getIsKeyPressed()) {
         impulse.z++;
      }

      if (mc.gameSettings.keyBindBack.getIsKeyPressed()) {
         impulse.z--;
      }

      impulse.xRot(-SHRenderHelper.interpolate(mc.thePlayer.xRot, mc.thePlayer.xRotO) * (float) Math.PI / 180.0F);
      impulse.yRot(-SHRenderHelper.interpolate(mc.thePlayer.yRot, mc.thePlayer.yRotO) * (float) Math.PI / 180.0F);
      if (mc.gameSettings.keyBindJump.getIsKeyPressed()) {
         impulse.y++;
      }

      if (mc.gameSettings.keyBindSneak.getIsKeyPressed()) {
         impulse.y--;
      }

      motion = Vectors.add(Vectors.multiply(motion, 0.7), Vectors.multiply(impulse.normalize(), speed));
      offset = Vectors.add(offset, motion);
   }
}
