package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.fisktag.common.world.FiskTagExplosion;
import com.fiskmods.heroes.common.network.TargetPoint;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * Port fiel de SFXType (1.7.10): efeitos especiais dispatchados aos jogadores próximos —
 * enum original integral com os mesmos handlers. Rede (MessageSFX/SHNetworkManager) na fase 7 —
 * o handler client roda direto no lado atual (semântica original preservada localmente).
 */
public enum SFXType {
   DWARF_STAR_EXPLODE(DwarfStarExplosion::executeClient),
   SMOKE_EXPLOSION(SmokeExplosion::executeClient),
   BULLET_IMPACT_ENTITY(SFXBulletImpact::executeClientEntity),
   BULLET_IMPACT_BLOCK(SFXBulletImpact::executeClientBlock),
   GUN_SHOOT(SFXGunShoot::executeClientBuf),
   GRENADE_EXPLODE(GrenadeExplosion::executeClient),
   FISKTAG_EXPLODE(FiskTagExplosion::executeClient);

   public final BiConsumer<Level, ByteBuf> handler;

   SFXType(BiConsumer<Level, ByteBuf> func) {
      this.handler = func;
   }

   // fiel: envia o SFX a um jogador (MessageSFX) — no cliente mantem o handler local dos call sites atuais
   public void execute(ServerPlayer player, Consumer<ByteBuf> c) {
      ByteBuf buf = Unpooled.buffer();
      c.accept(buf);
      if (player.level().isClientSide()) {
         this.handler.accept(player.level(), buf);
      } else {
         byte[] data = new byte[buf.readableBytes()];
         buf.readBytes(data);
         com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendTo(new com.fiskmods.heroes.common.network.MessageSFX(this, data), player);
      }
   }

   // fiel: envia o SFX a todos no alcance (MessageSFX via sendToAllAround; cliente = handler local)
   public void execute(Level world, double x, double y, double z, double range, Consumer<ByteBuf> c) {
      ByteBuf buf = Unpooled.buffer();
      c.accept(buf);
      if (world.isClientSide()) {
         this.handler.accept(world, buf);
      } else {
         byte[] data = new byte[buf.readableBytes()];
         buf.readBytes(data);
         com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToAllAround(
            new com.fiskmods.heroes.common.network.MessageSFX(this, data), world.dimension(), x, y, z, range);
      }
   }
}
