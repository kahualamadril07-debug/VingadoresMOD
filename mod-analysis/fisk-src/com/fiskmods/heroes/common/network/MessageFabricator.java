package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

public abstract class MessageFabricator {
   public MessageFabricator() {
   }

   public static class Load extends AbstractMessage<MessageFabricator.Load> {
      private FabricatorData fabricator;

      public Load() {
      }

      public Load(EntityPlayer player) {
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
         Minecraft mc = Minecraft.func_71410_x();
         SHPlayerData.getData(mc.field_71439_g).fabricator = this.fabricator;
         if (mc.field_71462_r instanceof IProgressMeter) {
            ((IProgressMeter)mc.field_71462_r).func_146509_g();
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
         EntityPlayerMP player = this.context.getServerHandler().field_147369_b;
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
         EntityPlayerMP player = this.context.getServerHandler().field_147369_b;
         FabricatorData.NodeEntry e = FabricatorData.get(player).get(this.name);
         if (e != null) {
            e.unlock(player);
         }
      }
   }
}
