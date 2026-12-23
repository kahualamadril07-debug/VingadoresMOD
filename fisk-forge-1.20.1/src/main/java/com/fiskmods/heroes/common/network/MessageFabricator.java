package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.IProgressMeter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;

public abstract class MessageFabricator {
   public MessageFabricator() {
   }

   public static class Load extends AbstractMessage<MessageFabricator.Load> {
      private FabricatorData fabricator;

      public Load() {
      }

      public Load(Player player) {
         this.fabricator = FabricatorData.get(player);
      }

      public void fromBytes(ByteBuf buf) {
         this.fabricator = new FabricatorData();
         this.fabricator.fromBytes(buf);
      }

      public void toBytes(ByteBuf buf) {
         this.fabricator.toBytes(buf);
      }

      @Override
      public void receive() {
         this.receiveClient();
      }

      @SideOnly(Side.CLIENT)
      public void receiveClient() {
         Minecraft mc = Minecraft.getMinecraft();
         SHPlayerData.getData(mc.thePlayer).fabricator = this.fabricator;
         if (mc.currentScreen instanceof IProgressMeter) {
            ((IProgressMeter)mc.currentScreen).doneLoading();
         }
      }
   }

   public static class Request extends AbstractMessage<MessageFabricator.Request> {
      public Request() {
      }

      public void fromBytes(ByteBuf buf) {
      }

      public void toBytes(ByteBuf buf) {
      }

      @Override
      public void receive() {
         ServerPlayer player = this.context.getServerHandler().playerEntity;
         SHNetworkManager.wrapper.sendTo(new MessageFabricator.Load(player), player);
      }
   }

   public static class Unlock extends AbstractMessage<MessageFabricator.Unlock> {
      private String name;

      public Unlock() {
      }

      public Unlock(FabricatorData.NodeEntry entry) {
         this.name = entry.nodeName;
      }

      public void fromBytes(ByteBuf buf) {
         this.name = ByteBufUtils.readUTF8String(buf);
      }

      public void toBytes(ByteBuf buf) {
         ByteBufUtils.writeUTF8String(buf, this.name);
      }

      @Override
      public void receive() {
         ServerPlayer player = this.context.getServerHandler().playerEntity;
         FabricatorData.NodeEntry e = FabricatorData.get(player).get(this.name);
         if (e != null) {
            e.unlock(player);
         }
      }
   }
}
