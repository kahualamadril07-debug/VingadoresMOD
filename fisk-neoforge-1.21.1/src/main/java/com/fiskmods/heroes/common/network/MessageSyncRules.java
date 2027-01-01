package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/** Port fiel de MessageSyncRules (1.7.10): regras globais sujas (servidor -> clientes). */
public class MessageSyncRules extends AbstractMessage<MessageSyncRules> {
   private final Map<Rule<?>, Object> rules = new HashMap<>();

   public MessageSyncRules() {
   }

   @SuppressWarnings("unchecked")
   public MessageSyncRules(Map<Rule, Object> map) {
      this.rules.putAll((java.util.Map) map);
   }

   @SuppressWarnings("unchecked")
   public void fromBytes(ByteBuf buf) {
      int l = buf.readUnsignedShort();

      for (int i = 0; i < l; i++) {
         Rule<Object> rule = (Rule<Object>) Rule.REGISTRY.getObjectById(buf.readUnsignedByte());
         this.rules.put(rule, SaveHelper.fromBytes(buf, ((Rule<Object>) rule).getType()));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeShort(this.rules.size());

      for (Entry<Rule<?>, Object> e : this.rules.entrySet()) {
         buf.writeByte(Rule.REGISTRY.getIDForObject(e.getKey()));
         SaveHelper.toBytes(buf, e.getValue());
      }
   }

   @SuppressWarnings("unchecked")
   @Override
   public void receive() {
      for (Entry<Rule<?>, Object> e : this.rules.entrySet()) {
         RuleHandler.getGlobal().put((Rule<Object>) e.getKey(), e.getValue());
      }
   }
}
