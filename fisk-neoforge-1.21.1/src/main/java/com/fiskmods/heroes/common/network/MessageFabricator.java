package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

/** Port fiel de MessageFabricator (1.7.10): Load/Request/Unlock do fabricador. */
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

      @OnlyIn(Dist.CLIENT)
      public void receiveClient() {
         Player player = net.minecraft.client.Minecraft.getInstance().player;
         if (player != null) {
            SHPlayerData.getData(player).fabricator = this.fabricator;
         }
         // NOTA (1.21.1): IProgressMeter (loading screen) sem equivalente direto — o original
         // chamava func_146509_g() se a tela atual fosse IProgressMeter; adiado com a GUI.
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
         Player player = this.sender;
         if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            SHNetworkManager.wrapper.sendTo(new MessageFabricator.Load(player), serverPlayer);
         }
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
         this.name = SaveHelper.readUTF8String(buf);
      }

      public void toBytes(ByteBuf buf) {
         SaveHelper.writeUTF8String(buf, this.name);
      }

      @Override
      public void receive() {
         Player player = this.sender;
         if (player != null) {
            FabricatorData.NodeEntry e = FabricatorData.get(player).get(this.name);
            if (e != null) {
               e.unlock(player);
            }
         }
      }
   }
}
