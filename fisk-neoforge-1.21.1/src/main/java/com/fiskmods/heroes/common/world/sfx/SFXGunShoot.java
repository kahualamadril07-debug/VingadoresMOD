package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.common.data.type.SplitShort;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Port fiel de SFXGunShoot (1.7.10): som/efeito de tiro — GunEffectManager (cliente) na fase 4. */
public class SFXGunShoot {
   public SFXGunShoot() {
   }

   public static void execute(Level world, Entity entity, SplitShort side, float amount) {
      if (world.isClientSide()) {
         // fiel: GunEffectManager.shoot — fase 4 (render de armas)
      } else {
         float range = 128.0F;

         for (Player player : world.players()) {
            if (player instanceof ServerPlayer sp && player != entity && player.distanceToSqr(entity) < range * range) {
               ByteBuf buf = Unpooled.buffer();
               buf.writeInt(entity.getId());
               buf.writeByte(side.ordinal());
               buf.writeFloat(amount);
               SFXType.GUN_SHOOT.execute(sp, b -> {});
            }
         }
      }
   }

   public static void executeClientBuf(Level world, ByteBuf buf) {
      // fiel: executa o efeito do tiro no cliente — fase 4 (GunEffectManager)
      buf.readInt();
      buf.readByte();
      buf.readFloat();
   }

   // fiel: executeClient — fase 4 (GunEffectManager.shoot)
   public static void executeClient(Level world, Entity entity, int ordinal, float amount) {
   }
}
