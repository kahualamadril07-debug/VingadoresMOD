package com.fiskmods.heroes.common.network;

import com.fiskmods.fisktag.FTJoinData;
import com.fiskmods.heroes.common.book.BookHandler;
import com.fiskmods.heroes.common.book.json.BookContainer;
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
import com.google.gson.Gson;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.world.level.entity.player.Player;

public class MessagePlayerJoin extends MessageSyncBase<MessagePlayerJoin> {
   private final Map<String, BookContainer> books = new HashMap<>();
   private final Map<Rule, Object> rules = new HashMap<>();
   protected Set<String> unlockedSuits;
   private SyncedConfig config;
   private int serverArrows;
   private float forceSlow;
   private FTJoinData fisktagData;

   public MessagePlayerJoin() {
   }

   public MessagePlayerJoin(Player player) {
      super(player);
      this.config = SHConfig.get();
      this.serverArrows = DataManager.serverArrows;
      this.unlockedSuits = FabricatorData.get(player).getUnlocks();
      this.books.putAll(BookHandler.INSTANCE.books);

      for (Rule rule : Rule.REGISTRY) {
         if (rule.requiresClientSync) {
            this.rules.put(rule, rule.get());
         }
      }

      this.forceSlow = TickrateHandler.getForceSlow();
      this.fisktagData = new FTJoinData(player);
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      super.fromBytes(buf);
      this.unlockedSuits = new HashSet<>();
      int i = buf.readShort() & '\uffff';

      for (int j = 0; j < i; j++) {
         this.unlockedSuits.add(ByteBufUtils.readUTF8String(buf));
      }

      Gson gson = new Gson();
      i = buf.readByte() & 255;

      for (int j = 0; j < i; j++) {
         this.books.put(ByteBufUtils.readUTF8String(buf), (BookContainer)gson.fromJson(ByteBufUtils.readUTF8String(buf), BookContainer.class));
      }

      i = buf.readShort() & '\uffff';

      for (int j = 0; j < i; j++) {
         short b = buf.readShort();
         Rule rule = Rule.REGISTRY.getObjectById(b);
         this.rules.put(rule, SaveHelper.fromBytes(buf, rule.getType()));
      }

      this.config = new SyncedConfig().fromBytes(buf);
      this.serverArrows = buf.readShort();
      this.forceSlow = buf.readFloat();
      this.fisktagData = new FTJoinData(buf);
   }

   @Override
   public void toBytes(ByteBuf buf) {
      super.toBytes(buf);
      buf.writeShort(this.unlockedSuits.size());
      this.unlockedSuits.forEach(t -> ByteBufUtils.writeUTF8String(buf, t));
      Gson gson = new Gson();
      buf.writeByte(this.books.size());

      for (Entry<String, BookContainer> e : this.books.entrySet()) {
         ByteBufUtils.writeUTF8String(buf, e.getKey());
         ByteBufUtils.writeUTF8String(buf, gson.toJson(e.getValue()));
      }

      buf.writeShort(this.rules.size());

      for (Entry<Rule, Object> e : this.rules.entrySet()) {
         buf.writeShort(Rule.REGISTRY.getIDForObject(e.getKey()));
         SaveHelper.toBytes(buf, e.getValue());
      }

      SHConfig.get().toBytes(buf);
      buf.writeShort(this.serverArrows);
      buf.writeFloat(this.forceSlow);
      this.fisktagData.toBytes(buf);
   }

   @Override
   public void receive() {
      Player player = this.getPlayer();
      SHPlayerData data = SHPlayerData.getData(player);
      SHConfig.get().set(this.config);
      DataManager.serverArrows = this.serverArrows;
      data.dataContainer = this.dataContainer;
      if (!this.activeEffects.isEmpty()) {
         Collections.sort(this.activeEffects);
      }

      SHEntityData.getData(player).activeEffects = this.activeEffects;
      TemperatureHelper.setTemperature(player, this.temperature);
      BookHandler.INSTANCE.books = this.books;

      for (Entry<Rule, Object> e : this.rules.entrySet()) {
         RuleHandler.getGlobal().put(e.getKey(), e.getValue());
      }

      data.arrowCollection = this.arrowCollection;
      data.vanityCollection = this.vanityCollection;
      data.wornSuit = this.wornSuit;
      data.fabricator.setUnlocks(this.unlockedSuits);
      TickrateHandler.INSTANCE.forceSlow = this.forceSlow;
      this.fisktagData.accept(player);
   }
}
