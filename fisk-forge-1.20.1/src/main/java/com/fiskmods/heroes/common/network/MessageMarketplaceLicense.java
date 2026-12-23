package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.gui.marketplace.GuiScreenMarketplaceLicense;
import com.fiskmods.heroes.marketplace.MarketplaceLicense;
import com.fiskmods.heroes.marketplace.ServerMarketplaceHandler;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.Minecraft;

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
         this.fileName = ByteBufUtils.readUTF8String(buf);
         int l = buf.readInt();
         byte[] data = buf.readBytes(l).array();
         this.text = new String(data, StandardCharsets.UTF_8);
      }

      public void toBytes(ByteBuf buf) {
         ByteBufUtils.writeUTF8String(buf, this.fileName);
         byte[] data = this.text.getBytes(StandardCharsets.UTF_8);
         buf.writeInt(data.length);
         buf.writeBytes(data);
      }

      @Override
      public void receive() {
         this.receiveClient();
      }

      @SideOnly(Side.CLIENT)
      private void receiveClient() {
         Minecraft mc = Minecraft.getMinecraft();
         MarketplaceLicense.LicenseCallback license = new MarketplaceLicense.LicenseCallback(
            this.fileName, this.text, response -> SHNetworkManager.wrapper.sendToServer(new MessageMarketplaceLicense.Respond(response))
         );
         mc.displayGuiScreen(new GuiScreenMarketplaceLicense(null, license));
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
            ((ServerMarketplaceHandler)FiskHeroes.proxy.getMarketplaceHandler()).respond(this.response);
         }
      }
   }
}
