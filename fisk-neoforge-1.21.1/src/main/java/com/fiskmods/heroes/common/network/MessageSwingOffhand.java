package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.SHHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de MessageSwingOffhand (1.7.10): swing da mao secundaria (ambas as direcoes). */
public class MessageSwingOffhand extends AbstractMessage<MessageSwingOffhand> {
   private int id;

   public MessageSwingOffhand() {
   }

   public MessageSwingOffhand(Player player) {
      this.id = player.getId();
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
   }

   @Override
   public void receive() {
      Player player = this.getSender(this.id);
      if (player != null) {
         if (!FiskHeroes.proxy.isClientPlayer(player)) {
            SHHelper.swingOffhandItem(player);
         }

         if (!FMLEnvironment.dist.isClient()) {
            SHNetworkManager.wrapper.sendToAllAround(
               new MessageSwingOffhand(player),
               player.level().dimension(),
               player.getX(), player.getY(), player.getZ(), 64.0
            );
         }
      }
   }
}
