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

/**
 * Port fiel de SpectatorHandler (fisktag 1.7.10): voo livre do espectador via offset
 * de renderização temporário na entidade da câmera.
 * NOTA (1.21.1): Vec3 imutável — as operações usam Vectors (add/multiply/copy) como no
 * original; rotateAroundY/X do 1.7 viram Vec3.yRot/xRot (mesma ordem e sinais).
 */
public class SpectatorHandler {
   private static Vec3 motion = Vec3.ZERO;
   private static Vec3 offset = Vec3.ZERO;
   private static Vec3 prevOffset = Vec3.ZERO;

   public SpectatorHandler() {
   }

   public static void reset() {
      motion = Vec3.ZERO;
      offset = Vec3.ZERO;
      prevOffset = Vec3.ZERO;
   }

   public static boolean isSpectating(Player player) {
      return FTHelper.isGameInProgress(player.level()) && FTPlayerData.PlayerState.get(player) == FTPlayerData.PlayerState.SPECTATING;
   }

   public static void applyTransformation(Entity entity, boolean negate) {
      Vec3 v = Vectors.interpolate(offset, prevOffset, ClientRenderHandler.renderTick);
      if (negate) {
         v = new Vec3(-v.x, -v.y, -v.z);
      }

      entity.setPos(entity.getX() + v.x, entity.getY() + v.y, entity.getZ() + v.z);
      entity.xo += v.x;
      entity.yo += v.y;
      entity.zo += v.z;
   }

   public static void update(Minecraft mc) {
      prevOffset = Vectors.copy(offset);
      Vec3 impulse = Vec3.ZERO;
      float speed = mc.options.keySprint.isDown() ? 0.8F : 0.4F;
      if (mc.options.keyLeft.isDown()) {
         impulse = impulse.add(1.0, 0.0, 0.0);
      }

      if (mc.options.keyRight.isDown()) {
         impulse = impulse.add(-1.0, 0.0, 0.0);
      }

      if (mc.options.keyUp.isDown()) {
         impulse = impulse.add(0.0, 0.0, 1.0);
      }

      if (mc.options.keyDown.isDown()) {
         impulse = impulse.add(0.0, 0.0, -1.0);
      }

      impulse = impulse.yRot(-(float)SHRenderHelper.interpolate(mc.player.getYRot(), mc.player.yRotO) * (float)Math.PI / 180.0F);
      impulse = impulse.xRot(-(float)SHRenderHelper.interpolate(mc.player.getXRot(), mc.player.xRotO) * (float)Math.PI / 180.0F);
      if (mc.options.keyJump.isDown()) {
         impulse = impulse.add(0.0, 1.0, 0.0);
      }

      if (mc.options.keyShift.isDown()) {
         impulse = impulse.add(0.0, -1.0, 0.0);
      }

      motion = Vectors.add(Vectors.multiply(motion, 0.7), Vectors.multiply(impulse.normalize(), speed));
      offset = Vectors.add(offset, motion);
   }
}
