package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.gui.GuiOverlay;
import com.fiskmods.heroes.common.fabricator.Condition;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRegistry;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;

public class MessageCompleteObjective extends AbstractMessage<MessageCompleteObjective> {
   private FabricatorNode node;
   private String critKey;

   public MessageCompleteObjective() {
   }

   public MessageCompleteObjective(FabricatorNode node, Condition condition) {
      this.node = node;
      this.critKey = condition.key;
   }

   public void fromBytes(ByteBuf buf) {
      this.node = FabricatorRegistry.get(ByteBufUtils.readUTF8String(buf));
      this.critKey = ByteBufUtils.readUTF8String(buf);
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.node.getName());
      ByteBufUtils.writeUTF8String(buf, this.critKey);
   }

   @Override
   public void receive() {
      this.receiveClient();
   }

   @SideOnly(Side.CLIENT)
   public void receiveClient() {
      Condition crit;
      if (this.node != null && this.critKey != null && (crit = this.node.getCondition(this.critKey)) != null) {
         GuiOverlay.hudObjective.trigger(this.node, crit);
      }
   }
}
