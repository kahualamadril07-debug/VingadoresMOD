package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de MessageShieldCreate (fisktag 1.7.10).
 *  NOTA (1.21.1): o receive() original adiciona a barreira a partida
 *  (FiskTagSession/getMatch — engine de partida ainda nao portada, lote proprio) e
 *  dispara o cooldown de escudo de quem criou; ate la o corpo fica adiado com NOTA
 *  (o wire format ja esta fiel). Equivalente moderno no recebimento futuro:
 *  Minecraft.getInstance().player.closeContainer() (func_71038_i). */
public class MessageShieldCreate extends AbstractMessage<MessageShieldCreate> {
   private ShieldBarrier shield;
   private int id;

   public MessageShieldCreate() {
   }

   public MessageShieldCreate(LivingEntity entity, ShieldBarrier shield) {
      this.id = entity.getId();
      this.shield = shield;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.shield = new ShieldBarrier(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      this.shield.toBytes(buf);
   }

   @Override
   public void receive() {
      // NOTA (1.21.1): match.shields.add(shield) + FTPlayerData.triggerShieldCooldown adiados com a engine de partida
   }
}
