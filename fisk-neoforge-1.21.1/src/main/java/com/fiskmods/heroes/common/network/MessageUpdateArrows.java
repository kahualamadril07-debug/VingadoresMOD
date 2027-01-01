package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.SHPlayerData;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageUpdateArrows (1.7.10): colecao de flechas do jogador (servidor -> cliente). */
public class MessageUpdateArrows extends AbstractMessage<MessageUpdateArrows> {
   private Map<ArrowType, Integer> arrowCollection;

   public MessageUpdateArrows() {
   }

   public MessageUpdateArrows(Player player) {
      this.arrowCollection = SHPlayerData.getData(player).arrowCollection;
   }

   public void fromBytes(ByteBuf buf) {
      this.arrowCollection = new HashMap<>();
      int count = buf.readByte() & 255;

      for (int j = 0; j < count; j++) {
         ArrowType arrow = ArrowType.getArrowById(buf.readShort());
         int amount = buf.readByte();
         if (arrow != null) {
            this.arrowCollection.put(arrow, amount);
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.arrowCollection.size());

      for (Entry<ArrowType, Integer> entry : this.arrowCollection.entrySet()) {
         buf.writeShort(ArrowType.getIdFromArrow(entry.getKey()));
         buf.writeByte(entry.getValue());
      }
   }

   @Override
   public void receive() {
      SHPlayerData.getData(this.getPlayer()).arrowCollection = this.arrowCollection;
   }
}
