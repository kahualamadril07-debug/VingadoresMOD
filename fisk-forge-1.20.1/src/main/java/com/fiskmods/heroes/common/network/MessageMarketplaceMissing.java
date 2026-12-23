package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.gui.marketplace.GuiMarketplacePackMissing;
import com.fiskmods.heroes.pack.exception.HeroPackMarketplaceException;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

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
      this.receiveClient();
   }

   @SideOnly(Side.CLIENT)
   private void receiveClient() {
      Minecraft mc = Minecraft.getMinecraft();
      mc.displayGuiScreen(new GuiMarketplacePackMissing(null, this.exceptions));
   }
}
