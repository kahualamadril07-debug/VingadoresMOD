package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.pack.exception.HeroPackMarketplaceException;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;

/** Port fiel de MessageMarketplaceMissing (1.7.10): pacotes de marketplace faltantes (servidor -> cliente).
 *  NOTA (1.21.1): MissingInfo do port usa installation.domain/removalReason (o original tinha
 *  domain/version/reason) — codec adaptado p/ os campos do port; tela GuiMarketplacePackMissing
 *  adiada (lote GUI): receiveClient nao abre tela ainda. */
public class MessageMarketplaceMissing extends AbstractMessage<MessageMarketplaceMissing> {
   private List<HeroPackMarketplaceException.MissingInfo> exceptions;

   public MessageMarketplaceMissing() {
   }

   public MessageMarketplaceMissing(List<HeroPackMarketplaceException.MissingInfo> exceptions) {
      this.exceptions = exceptions;
   }

   public void fromBytes(ByteBuf buf) {
      this.exceptions = new ArrayList<>();
      int i = buf.readByte();

      for (int j = 0; j < i; j++) {
         this.exceptions.add(HeroPackMarketplaceException.MissingInfo.fromBytes(buf));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.exceptions.size());
      this.exceptions.forEach(t -> t.toBytes(buf));
   }

   @Override
   public void receive() {
      // NOTA (1.21.1): GuiMarketplacePackMissing adiado (lote GUI) — o original abria a tela com
      // as exceptions; codec e lista fieis.
   }
}
