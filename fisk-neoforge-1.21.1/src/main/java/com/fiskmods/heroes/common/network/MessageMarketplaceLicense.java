package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.marketplace.MarketplaceLicense;
import com.fiskmods.heroes.marketplace.ServerMarketplaceHandler;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de MessageMarketplaceLicense (1.7.10): Query (S2C) / Respond (C2S) de licenca. */
public class MessageMarketplaceLicense {
   public MessageMarketplaceLicense() {
   }

   public static class Query extends AbstractMessage<MessageMarketplaceLicense.Query> {
      private String fileName;
      private String text;

      public Query() {
      }

      public Query(String fileName, String text) {
         this.fileName = fileName;
         this.text = text;
      }

      public void fromBytes(ByteBuf buf) {
         this.fileName = SaveHelper.readUTF8String(buf);
         int l = buf.readInt();
         byte[] data = new byte[l];
         buf.readBytes(data);
         this.text = new String(data, StandardCharsets.UTF_8);
      }

      public void toBytes(ByteBuf buf) {
         SaveHelper.writeUTF8String(buf, this.fileName);
         byte[] data = this.text.getBytes(StandardCharsets.UTF_8);
         buf.writeInt(data.length);
         buf.writeBytes(data);
      }

      @Override
      public void receive() {
         this.receiveClient();
      }

      @OnlyIn(Dist.CLIENT)
      private void receiveClient() {
         // NOTA (1.21.1): GuiScreenMarketplaceLicense adiado (lote GUI) — o original abria a tela
         // com o LicenseCallback (resposta volta via MessageMarketplaceLicense.Respond).
         MarketplaceLicense.LicenseCallback license = new MarketplaceLicense.LicenseCallback(
            this.fileName, this.text, response -> SHNetworkManager.wrapper.sendToServer(new MessageMarketplaceLicense.Respond(response))
         );
      }
   }

   public static class Respond extends AbstractMessage<MessageMarketplaceLicense.Respond> {
      private boolean response;

      public Respond() {
      }

      private Respond(boolean response) {
         this.response = response;
      }

      public void fromBytes(ByteBuf buf) {
         this.response = buf.readBoolean();
      }

      public void toBytes(ByteBuf buf) {
         buf.writeBoolean(this.response);
      }

      @Override
      public void receive() {
         if (FiskHeroes.proxy.getMarketplaceHandler() instanceof ServerMarketplaceHandler) {
            ((ServerMarketplaceHandler) FiskHeroes.proxy.getMarketplaceHandler()).respond(this.response);
         }
      }
   }
}
