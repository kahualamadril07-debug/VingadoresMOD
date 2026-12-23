package com.fiskmods.fisktag.client;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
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
      return FTHelper.isGameInProgress(player.worldObj) && FTPlayerData.PlayerState.get(player) == FTPlayerData.PlayerState.SPECTATING;
   }

   public static void applyTransformation(Entity entity, boolean negate) {
      Vec3 v = Vectors.interpolate(offset, prevOffset, ClientRenderHandler.renderTick);
      if (negate) {
         v = Vec3.createVectorHelper(-v.xCoord, -v.yCoord, -v.zCoord);
      }

      entity.posX = entity.posX + v.xCoord;
      entity.posY = entity.posY + v.yCoord;
      entity.posZ = entity.posZ + v.zCoord;
      entity.prevPosX = entity.prevPosX + v.xCoord;
      entity.prevPosY = entity.prevPosY + v.yCoord;
      entity.prevPosZ = entity.prevPosZ + v.zCoord;
      entity.lastTickPosX = entity.lastTickPosX + v.xCoord;
      entity.lastTickPosY = entity.lastTickPosY + v.yCoord;
      entity.lastTickPosZ = entity.lastTickPosZ + v.zCoord;
   }

   public static void update(Minecraft mc) {
      prevOffset = Vectors.copy(offset);
      Vec3 impulse = Vec3.createVectorHelper(0.0, 0.0, 0.0);
      float speed = mc.gameSettings.keyBindSprint.getIsKeyPressed() ? 0.8F : 0.4F;
      if (mc.gameSettings.keyBindLeft.getIsKeyPressed()) {
         impulse.xCoord++;
      }

      if (mc.gameSettings.keyBindRight.getIsKeyPressed()) {
         impulse.xCoord--;
      }

      if (mc.gameSettings.keyBindForward.getIsKeyPressed()) {
         impulse.zCoord++;
      }

      if (mc.gameSettings.keyBindBack.getIsKeyPressed()) {
         impulse.zCoord--;
      }

      impulse.rotateAroundX(-SHRenderHelper.interpolate(mc.thePlayer.rotationPitch, mc.thePlayer.prevRotationPitch) * (float) Math.PI / 180.0F);
      impulse.rotateAroundY(-SHRenderHelper.interpolate(mc.thePlayer.rotationYaw, mc.thePlayer.prevRotationYaw) * (float) Math.PI / 180.0F);
      if (mc.gameSettings.keyBindJump.getIsKeyPressed()) {
         impulse.yCoord++;
      }

      if (mc.gameSettings.keyBindSneak.getIsKeyPressed()) {
         impulse.yCoord--;
      }

      motion = Vectors.add(Vectors.multiply(motion, 0.7), Vectors.multiply(impulse.normalize(), speed));
      offset = Vectors.add(offset, motion);
   }
}
