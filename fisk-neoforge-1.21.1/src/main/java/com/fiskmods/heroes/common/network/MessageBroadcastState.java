package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.type.PlayerSize;
import com.fiskmods.heroes.util.TemperatureHelper;
import io.netty.buffer.ByteBuf;
import java.util.Collections;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageBroadcastState (1.7.10): estado completo de outro jogador (servidor -> cliente).
 *  NOTA (1.21.1): FTBroadcastData (fisktag) nao existe no port — bloco omitido nos dois lados
 *  (formato de producao difere do original nesse bloco, como em MessagePlayerJoin). */
public class MessageBroadcastState extends MessageSyncBase<MessageBroadcastState> {
   private int id;

   public MessageBroadcastState() {
   }

   public MessageBroadcastState(Player player) {
      super(player);
      this.id = player.getId();
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      super.fromBytes(buf);
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      super.toBytes(buf);
   }

   @Override
   public void receive() {
      Player player = this.getSender(this.id);
      if (player != null) {
         SHPlayerData data = SHPlayerData.getData(player);
         PlayerSize.get(player).apply(player);
         data.dataContainer = this.dataContainer;
         data.arrowCollection = this.arrowCollection;
         data.vanityCollection = this.vanityCollection;
         data.wornSuit = this.wornSuit;
         if (!this.activeEffects.isEmpty()) {
            Collections.sort(this.activeEffects);
         }

         SHEntityData.getData(player).activeEffects = this.activeEffects;
         TemperatureHelper.setTemperatureWithoutNotify(player, this.temperature);
         // NOTA: fisktag (FTBroadcastData.accept) adiado — ver javadoc da classe.
      }
   }
}
