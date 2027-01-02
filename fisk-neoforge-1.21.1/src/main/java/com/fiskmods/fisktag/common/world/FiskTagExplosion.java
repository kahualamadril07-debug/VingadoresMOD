package com.fiskmods.fisktag.common.world;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de FiskTagExplosion (fisktag 1.7.10): explosão fisktag (servidor -> cliente via MessageSFX FISKTAG_EXPLODE).
 *  NOTA (1.21.1): execute() (servidor) adiado com o lote do sistema de armas — seus únicos
 *  chamadores são os projéteis FT; aqui só o lado cliente do SFX (movimento do jogador local
 *  fiel; partícula "largeexplode" vira EXPLOSION_EMITTER moderno e a onda do FTExplosionRenderer
 *  (renderização da explosão) foi restaurada no lote F9f). */
public class FiskTagExplosion {
   public FiskTagExplosion() {
   }

   public static void executeClient(Level world, ByteBuf buf) {
      int id = buf.readInt();
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      float radius = buf.readFloat();
      world.addParticle(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 0.0, 0.0, 0.0);
      // fiel: onda visual da explosao (FTExplosionRenderer restaurado no lote F9f)
      com.fiskmods.fisktag.client.render.world.FTExplosionRenderer.addExplosion(x, y, z, radius, world.getEntity(id));
      if (buf.isReadable()) {
         applyClientMotion(buf);
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static void applyClientMotion(ByteBuf buf) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         // fiel: ordem do buffer no servidor = (dx, dz, dy)
         double dx = buf.readFloat();
         double dz = buf.readFloat();
         double dy = buf.readFloat();
         player.setDeltaMovement(player.getDeltaMovement().add(dx, dy, dz));
         if (player.getDeltaMovement().y >= -0.5) {
            player.resetFallDistance();
         }
      }
   }
}
