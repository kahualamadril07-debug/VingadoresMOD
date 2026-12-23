package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class MessageSyncRules extends AbstractMessage<MessageSyncRules> {
   private final Map<Rule, Object> rules = new HashMap<>();

   public MessageSyncRules() {
   }

   public MessageSyncRules(Map<Rule, Object> map) {
      this.rules.putAll(map);
   }

   public void fromBytes(ByteBuf buf) {
      int l = buf.readUnsignedShort();

      for (int i = 0; i < l; i++) {
         Rule rule = Rule.REGISTRY.getObjectById(buf.readUnsignedByte());
         this.rules.put(rule, SaveHelper.fromBytes(buf, rule.getType()));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeShort(this.rules.size());

      for (Entry<Rule, Object> e : this.rules.entrySet()) {
         buf.writeByte(Rule.REGISTRY.getIDForObject(e.getKey()));
         SaveHelper.toBytes(buf, e.getValue());
      }
   }

   @Override
   public void receive() {
      for (Entry<Rule, Object> e : this.rules.entrySet()) {
         RuleHandler.getGlobal().put(e.getKey(), e.getValue());
      }
   }
}
