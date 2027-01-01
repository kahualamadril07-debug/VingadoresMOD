package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.arrow.GrappleArrowData;
import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.entity.arrow.EntityGrappleArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import io.netty.buffer.ByteBuf;
import java.util.Iterator;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de MessageGrappleArrowCut (1.7.10): cabo da flecha-gancho cortado (servidor -> cliente). */
public class MessageGrappleArrowCut extends AbstractMessage<MessageGrappleArrowCut> {
   private int id;
   private int arrowId;

   public MessageGrappleArrowCut() {
   }

   public MessageGrappleArrowCut(LivingEntity entity, EntityGrappleArrow arrow) {
      this.id = entity.getId();
      this.arrowId = arrow.getId();
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.arrowId = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeInt(this.arrowId);
   }

   @Override
   public void receive() {
      LivingEntity entity = this.getEntity(LivingEntity.class, this.id);
      if (entity != null) {
         Iterator<IArrowData> iter = DataManager.getArrowsInEntity(entity).iterator();

         for (IArrowData data = null; iter.hasNext(); data = iter.next()) {
            if (data instanceof GrappleArrowData) {
               EntityTrickArrow arrow = data.getEntity(entity.level());
               if (arrow != null && arrow.getId() == this.arrowId) {
                  ((GrappleArrowData) data).setIsCableCut(true);
               }
            }
         }
      }
   }
}
