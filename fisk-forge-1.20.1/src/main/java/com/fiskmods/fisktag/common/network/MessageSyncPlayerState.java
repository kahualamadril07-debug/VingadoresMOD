package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.SpectatorHandler;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.FiskServerUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.player.Player;

public class MessageSyncPlayerState extends AbstractMessage<MessageSyncPlayerState> {
   private FTPlayerData.PlayerState state;
   private int id;

   public MessageSyncPlayerState() {
   }

   public MessageSyncPlayerState(Player player, FTPlayerData.PlayerState state) {
      this.id = player.getEntityId();
      this.state = state;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.state = FiskServerUtils.get(FTPlayerData.PlayerState.values(), buf.readUnsignedByte());
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.state.ordinal());
   }

   @Override
   public void receive() {
      Player player = this.getPlayer(this.id);
      if (player != null) {
         FTPlayerData.getData(player).setState(this.state);
         if (FiskHeroes.proxy.isClientPlayer(player)) {
            SpectatorHandler.reset();
         }
      }
   }
}
