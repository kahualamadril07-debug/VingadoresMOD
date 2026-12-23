package com.fiskmods.heroes.common.network;

import com.fiskmods.fisktag.FTBroadcastData;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.type.PlayerSize;
import com.fiskmods.heroes.util.TemperatureHelper;
import io.netty.buffer.ByteBuf;
import java.util.Collections;
import net.minecraft.entity.player.EntityPlayer;

public class MessageBroadcastState extends MessageSyncBase<MessageBroadcastState> {
   private int id;
   private FTBroadcastData fisktagData;

   public MessageBroadcastState() {
   }

   public MessageBroadcastState(EntityPlayer player) {
      super(player);
      this.id = player.func_145782_y();
      this.fisktagData = new FTBroadcastData(player);
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.fisktagData = new FTBroadcastData(buf);
      super.fromBytes(buf);
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      this.fisktagData.toBytes(buf);
      super.toBytes(buf);
   }

   @Override
   public void receive() {
      EntityPlayer player = this.getSender(this.id);
      if (player != null) {
         SHPlayerData data = SHPlayerData.getData(player);
         PlayerSize.get(player).apply(player);
         data.dataContainer = this.dataContainer;
         data.arrowCollection = this.arrowCollection;
         data.vanityCollection = this.vanityCollection;
         data.wornSuit = this.wornSuit;
         if (!this.activeEffects.isEmpty()) {
            Collections.sort(this.activeEffects);
         }

         SHEntityData.getData(player).activeEffects = this.activeEffects;
         TemperatureHelper.setTemperatureWithoutNotify(player, this.temperature);
         this.fisktagData.accept(player);
      }
   }
}
