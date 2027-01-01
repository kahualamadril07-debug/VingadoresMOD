package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.interaction.Interaction;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.util.Side;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de MessageInteraction (1.7.10): interacao de tecla/clique (ambas as direcoes). */
public class MessageInteraction extends AbstractMessage<MessageInteraction> {
   private int id;
   private Interaction interaction;
   private InteractionInfo info;

   public MessageInteraction() {
   }

   public MessageInteraction(Player player, Interaction interaction, InteractionInfo info) {
      this.id = player.getId();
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
      Player sender;
      if (this.interaction != null && (sender = this.getSender(this.id)) != null) {
         Player clientPlayer = this.getPlayer();
         if (FMLEnvironment.dist.isClient()) {
            if (sender != clientPlayer) {
               this.interaction.tryListen(sender, clientPlayer, this.info, Side.CLIENT);
            }
         } else if (this.interaction.tryListen(sender, clientPlayer, this.info, Side.SERVER)) {
            TargetPoint target = this.interaction.getTargetPoint(sender, this.info);
            if (target == null) {
               SHNetworkManager.wrapper.sendToDimension(this, sender.level().dimension());
            } else if (target.range > 0.0) {
               SHNetworkManager.wrapper.sendToAllAround(this, sender.level().dimension(), target.x, target.y, target.z, target.range);
            }
         }
      }
   }
}
