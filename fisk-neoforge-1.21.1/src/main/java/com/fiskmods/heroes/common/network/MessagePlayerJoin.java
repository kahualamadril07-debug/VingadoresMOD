package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.config.SyncedConfig;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.util.SaveHelper;
import com.fiskmods.heroes.util.TemperatureHelper;
import io.netty.buffer.ByteBuf;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessagePlayerJoin (1.7.10): sincroniza todo o estado do jogador no login (servidor -> cliente).
 *  NOTA (1.21.1): livros (BookHandler/BookContainer) e FTJoinData (fisktag) nao existem no port ainda;
 *  os blocos sao omitidos nos dois lados (formato do payload de producao, nao o do original). */
public class MessagePlayerJoin extends MessageSyncBase<MessagePlayerJoin> {
   private final Map<Rule<?>, Object> rules = new HashMap<>();
   protected Set<String> unlockedSuits;
   private SyncedConfig config;
   private int serverArrows;
   private float forceSlow;

   public MessagePlayerJoin() {
   }

   public MessagePlayerJoin(Player player) {
      super(player);
      this.config = SHConfig.get();
      this.serverArrows = DataManager.serverArrows;
      this.unlockedSuits = FabricatorData.get(player).getUnlocks();

      for (Rule<?> rule : Rule.REGISTRY.getValues()) {
         if (rule.requiresClientSync) {
            Object value;
            try {
               @SuppressWarnings("unchecked")
               Rule<Object> typed = (Rule<Object>) rule;
               value = typed.get();
            } catch (RuntimeException | Error e) {
               value = null;
            }
            if (value != null) {
               this.rules.put(rule, value);
            }
         }
      }

      this.forceSlow = TickrateHandler.INSTANCE.forceSlow;
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      super.fromBytes(buf);
      this.unlockedSuits = new HashSet<>();
      int i = buf.readShort() & 65535;

      for (int j = 0; j < i; j++) {
         this.unlockedSuits.add(SaveHelper.readUTF8String(buf));
      }

      i = buf.readShort() & 65535;

      for (int j = 0; j < i; j++) {
         short b = buf.readShort();
         Rule<?> rule = Rule.REGISTRY.getObjectById(b);
         this.rules.put(rule, SaveHelper.fromBytes(buf, rule.getType()));
      }

      this.config = new SyncedConfig().fromBytes(buf);
      this.serverArrows = buf.readShort();
      this.forceSlow = buf.readFloat();
   }

   @Override
   public void toBytes(ByteBuf buf) {
      super.toBytes(buf);
      buf.writeShort(this.unlockedSuits.size());
      this.unlockedSuits.forEach(t -> SaveHelper.writeUTF8String(buf, t));

      buf.writeShort(this.rules.size());

      for (Entry<Rule<?>, Object> e : this.rules.entrySet()) {
         buf.writeShort(Rule.REGISTRY.getIDForObject(e.getKey()));
         SaveHelper.toBytes(buf, e.getValue());
      }

      SHConfig.get().toBytes(buf);
      buf.writeShort(this.serverArrows);
      buf.writeFloat(this.forceSlow);
   }

   @Override
   public void receive() {
      Player player = this.getPlayer();
      SHPlayerData data = SHPlayerData.getData(player);
      SHConfig.set(this.config);
      DataManager.serverArrows = this.serverArrows;
      data.dataContainer = this.dataContainer;
      if (!this.activeEffects.isEmpty()) {
         Collections.sort(this.activeEffects);
      }

      SHEntityData.getData(player).activeEffects = this.activeEffects;
      TemperatureHelper.setTemperatureWithoutNotify(player, this.temperature);
      // NOTA: livros (BookHandler) e fisktag (FTJoinData) adiados — ver javadoc da classe.

      for (Entry<Rule<?>, Object> e : this.rules.entrySet()) {
         this.putRule(e);
      }

      data.arrowCollection = this.arrowCollection;
      data.vanityCollection = this.vanityCollection;
      data.wornSuit = this.wornSuit;
      data.fabricator.setUnlocks(this.unlockedSuits);
      TickrateHandler.INSTANCE.forceSlow = this.forceSlow;
   }

   @SuppressWarnings("unchecked")
   private void putRule(Entry<Rule<?>, Object> e) {
      RuleHandler.getGlobal().put((Rule<Object>) e.getKey(), e.getValue());
   }
}
