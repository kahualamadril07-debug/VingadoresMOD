package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.SHPlayerData;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;

public class MessageUpdateArrows extends AbstractMessage<MessageUpdateArrows> {
   private Map<ArrowType, Integer> arrowCollection;

   public MessageUpdateArrows() {
   }

   public MessageUpdateArrows(EntityPlayer player) {
      this.arrowCollection = SHPlayerData.getData(player).arrowCollection;
   }

   public void fromBytes(ByteBuf buf) {
      this.arrowCollection = new HashMap<>();
      int i = buf.readByte() & 255;

      for (int j = 0; j < i; j++) {
         ArrowType arrow = ArrowType.getArrowById(buf.readShort());
         int b = buf.readByte();
         if (arrow != null) {
            this.arrowCollection.put(arrow, b);
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.arrowCollection.size());

      for (Entry<ArrowType, Integer> e : this.arrowCollection.entrySet()) {
         buf.writeShort(ArrowType.getIdFromArrow(e.getKey()));
         buf.writeByte(e.getValue());
      }
   }

   @Override
   public void receive() {
      SHPlayerData.getData(this.getPlayer()).arrowCollection = this.arrowCollection;
   }
}
