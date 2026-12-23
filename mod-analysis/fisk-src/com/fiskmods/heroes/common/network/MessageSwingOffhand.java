package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class MessageSwingOffhand extends AbstractMessage<MessageSwingOffhand> {
   private int id;

   public MessageSwingOffhand() {
   }

   public MessageSwingOffhand(EntityPlayer player) {
      this.id = player.func_145782_y();
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
   }

   @Override
   public void receive() {
      EntityPlayer player = this.getSender(this.id);
      if (player != null) {
         if (!FiskHeroes.proxy.isClientPlayer(player)) {
            SHHelper.swingOffhandItem(player);
         }

         if (this.context.side.isServer()) {
            SHNetworkManager.wrapper
               .sendToAllAround(
                  new MessageSwingOffhand(player),
                  new TargetPoint(player.field_71093_bK, player.field_70165_t, player.field_70163_u, player.field_70161_v, 64.0)
               );
         }
      }
   }
}
