package com.fiskmods.fisktag.common.network;

import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de MessageReloadChunks (fisktag 1.7.10): força o reload dos chunks no cliente.
 *  NOTA (1.21.1): worldRenderer.func_72712_a (loadRenderers) vira levelRenderer.allChanged(). */
public class MessageReloadChunks extends AbstractMessage<MessageReloadChunks> {
   public MessageReloadChunks() {
   }

   public void fromBytes(ByteBuf buf) {
   }

   public void toBytes(ByteBuf buf) {
   }

   @Override
   public void receive() {
      this.reload();
   }

   @OnlyIn(Dist.CLIENT)
   public void reload() {
      net.minecraft.client.Minecraft.getInstance().levelRenderer.allChanged();
   }
}
