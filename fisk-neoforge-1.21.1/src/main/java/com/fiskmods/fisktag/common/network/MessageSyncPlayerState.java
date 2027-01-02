package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.SpectatorHandler;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.FiskServerUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageSyncPlayerState (fisktag 1.7.10): estado do jogador (inativo/espectador/jogando).
 *  NOTA (1.21.1): o SpectatorHandler.reset() do cliente ainda nao existe no port (espectador é lote próprio). */
public class MessageSyncPlayerState extends AbstractMessage<MessageSyncPlayerState> {
   private FTPlayerData.PlayerState state;
   private int id;

   public MessageSyncPlayerState() {
   }

   public MessageSyncPlayerState(Player player, FTPlayerData.PlayerState state) {
      this.id = player.getId();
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
      Player player = this.getSender(this.id);
      if (player != null) {
         FTPlayerData.getData(player).setState(this.state);
         if (player == net.minecraft.client.Minecraft.getInstance().player) {
            SpectatorHandler.reset();
         }
      }
   }
}
