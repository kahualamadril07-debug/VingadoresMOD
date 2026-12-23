package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.interaction.Interaction;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class MessageInteraction extends AbstractMessage<MessageInteraction> {
   private int id;
   private Interaction interaction;
   private InteractionInfo info;

   public MessageInteraction() {
   }

   public MessageInteraction(EntityPlayer player, Interaction interaction, InteractionInfo info) {
      this.id = player.func_145782_y();
      this.interaction = interaction;
      this.info = info;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.interaction = Interaction.getInteraction(buf.readByte() & 255);
      this.info = new InteractionInfo(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.interaction.id());
      this.info.toBytes(buf);
   }

   @Override
   public void receive() {
      EntityPlayer sender;
      if (this.interaction != null && (sender = this.getSender(this.id)) != null) {
         EntityPlayer clientPlayer = this.getPlayer();
         if (this.context.side.isClient()) {
            if (sender != clientPlayer) {
               this.interaction.tryListen(sender, clientPlayer, this.info, Side.CLIENT);
            }
         } else if (this.interaction.tryListen(sender, clientPlayer, this.info, Side.SERVER)) {
            TargetPoint target = this.interaction.getTargetPoint(sender, this.info);
            if (target == null) {
               SHNetworkManager.wrapper.sendToDimension(this, sender.field_71093_bK);
            } else if (target.range > 0.0) {
               SHNetworkManager.wrapper.sendToAllAround(this, target);
            }
         }
      }
   }
}
