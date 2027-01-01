package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SaveHelper;
import com.fiskmods.heroes.util.TemperatureHelper;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageSyncBase (1.7.10): snapshot completo do jogador no join (superclasse de MessagePlayerJoin). */
public abstract class MessageSyncBase<REQ extends MessageSyncBase<REQ>> extends AbstractMessage<REQ> {
   protected DataContainer dataContainer;
   protected Map<ArrowType, Integer> arrowCollection;
   protected Set<HeroIteration> vanityCollection;
   protected HeroIteration wornSuit;
   protected List<StatusEffect> activeEffects;
   protected float temperature;

   public MessageSyncBase() {
   }

   protected MessageSyncBase(Player player) {
      SHPlayerData data = SHPlayerData.getData(player);
      this.dataContainer = data.dataContainer;
      this.arrowCollection = data.arrowCollection;
      this.vanityCollection = data.vanityCollection;
      this.wornSuit = data.wornSuit;
      this.activeEffects = StatusEffect.get(player);
      this.temperature = TemperatureHelper.getTemperature(player);
   }

   public void fromBytes(ByteBuf buf) {
      this.dataContainer = new DataContainer(DataSyncer.PLAYER);
      this.dataContainer.fromBytes(buf);
      if (buf.readBoolean()) {
         this.wornSuit = HeroIteration.get(SaveHelper.readUTF8String(buf));
      }

      this.arrowCollection = new HashMap<>();
      this.vanityCollection = new HashSet<>();
      this.activeEffects = new ArrayList<>();
      int i = buf.readByte() & 255;

      for (int j = 0; j < i; j++) {
         ArrowType arrow = ArrowType.getArrowById(buf.readShort());
         int b = buf.readByte() & 255;
         if (arrow != null) {
            this.arrowCollection.put(arrow, b);
         }
      }

      i = buf.readByte() & 255;

      for (int j = 0; j < i; j++) {
         HeroIteration iter = HeroIteration.lookup(SaveHelper.readUTF8String(buf));
         if (iter != null) {
            this.vanityCollection.add(iter);
         }
      }

      this.temperature = buf.readFloat();
      i = buf.readByte() & 255;

      for (int j = 0; j < i; j++) {
         StatusEffect effect = StatusEffect.fromBytes(buf);
         if (effect != null) {
            this.activeEffects.add(effect);
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      this.dataContainer.toBytes(buf);
      buf.writeBoolean(this.wornSuit != null);
      if (this.wornSuit != null) {
         SaveHelper.writeUTF8String(buf, this.wornSuit.getName());
      }

      buf.writeByte(this.arrowCollection.size());

      for (Entry<ArrowType, Integer> e : this.arrowCollection.entrySet()) {
         buf.writeShort(ArrowType.getIdFromArrow(e.getKey()));
         buf.writeByte(e.getValue());
      }

      buf.writeByte(this.vanityCollection.size());
      this.vanityCollection.forEach(t -> SaveHelper.writeUTF8String(buf, t.getName()));
      buf.writeFloat(this.temperature);
      buf.writeByte(this.activeEffects.size());
      this.activeEffects.forEach(t -> t.toBytes(buf));
   }
}
