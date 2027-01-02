package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageSelectWeapon (fisktag 1.7.10): troca a arma equipada do jogador.
 *  NOTA (1.21.1): o getPlayer() do AbstractMessage 1.7 (local no cliente/remetente no servidor)
 *  vira o campo sender do payload, que o dispatch preenche nos dois lados. */
public class MessageSelectWeapon extends AbstractMessage<MessageSelectWeapon> {
   private String key;

   public MessageSelectWeapon() {
   }

   public MessageSelectWeapon(String key) {
      this.key = key;
   }

   public void fromBytes(ByteBuf buf) {
      if ((this.key = SaveHelper.readUTF8String(buf)).isEmpty()) {
         this.key = null;
      }
   }

   public void toBytes(ByteBuf buf) {
      SaveHelper.writeUTF8String(buf, this.key != null ? this.key : "");
   }

   @Override
   public void receive() {
      Player player = this.sender;
      if (player != null) {
         FTPlayerData.getData(player).weapon.set(this.key);
      }
   }
}
