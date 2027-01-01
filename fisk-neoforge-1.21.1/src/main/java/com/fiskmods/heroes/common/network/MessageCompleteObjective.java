package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.gui.GuiOverlay;
import com.fiskmods.heroes.common.fabricator.Condition;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRegistry;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de MessageCompleteObjective (1.7.10): criterio completado (servidor -> cliente). */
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
      this.node = FabricatorRegistry.get(SaveHelper.readUTF8String(buf));
      this.critKey = SaveHelper.readUTF8String(buf);
   }

   public void toBytes(ByteBuf buf) {
      SaveHelper.writeUTF8String(buf, this.node.getName());
      SaveHelper.writeUTF8String(buf, this.critKey);
   }

   @Override
   public void receive() {
      this.receiveClient();
   }

   @OnlyIn(Dist.CLIENT)
   public void receiveClient() {
      Condition crit;
      if (this.node != null && this.critKey != null && (crit = this.node.getCondition(this.critKey)) != null) {
         GuiOverlay.hudObjective.trigger(this.node, crit);
      }
   }
}
