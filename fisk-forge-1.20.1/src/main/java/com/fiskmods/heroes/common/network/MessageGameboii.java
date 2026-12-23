package com.fiskmods.heroes.common.network;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.Engine;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.common.gameboii.MCGameboiiSave;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;

public class MessageGameboii {
   public MessageGameboii() {
   }

   public static class Load extends MessageGameboii.SaveLoad<MessageGameboii.Load> {
      public Load() {
      }

      public Load(Cartridge cartridge, byte[] data) {
         super(cartridge, data);
      }

      @Override
      public void receive() {
         try {
            Engine.get(this.cartridge).readSaveData(this.data);
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   public static class Open extends AbstractMessage<MessageGameboii.Open> {
      private Cartridge cartridge;

      public Open() {
      }

      public Open(Cartridge cartridge) {
         this.cartridge = cartridge;
      }

      public void fromBytes(ByteBuf buf) {
         this.cartridge = Cartridge.get(ByteBufUtils.readUTF8String(buf));
      }

      public void toBytes(ByteBuf buf) {
         ByteBufUtils.writeUTF8String(buf, this.cartridge.id);
      }

      @Override
      public void receive() {
         Player player = this.getPlayer();
         if (this.cartridge != null) {
            this.open();
         }
      }

      @SideOnly(Side.CLIENT)
      private void open() {
         Minecraft.getMinecraft().displayGuiScreen(new GuiGameboii(this.cartridge));
      }
   }

   public static class RequestStats extends AbstractMessage<MessageGameboii.RequestStats> {
      private Cartridge cartridge;

      public RequestStats() {
      }

      public RequestStats(Cartridge cartridge) {
         this.cartridge = cartridge;
      }

      public void fromBytes(ByteBuf buf) {
         this.cartridge = Cartridge.get(ByteBufUtils.readUTF8String(buf));
      }

      public void toBytes(ByteBuf buf) {
         ByteBufUtils.writeUTF8String(buf, this.cartridge.id);
      }

      @Override
      public void receive() {
         Player player = this.context.getServerHandler().playerEntity;

         try {
            byte[] data = new MCGameboiiSave(player).loadData(this.cartridge);
            if (data != null) {
               SHNetworkManager.wrapper.sendTo(new MessageGameboii.Load(this.cartridge, data), (ServerPlayer)player);
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   public static class Save extends MessageGameboii.SaveLoad<MessageGameboii.Save> {
      public Save() {
      }

      public Save(Cartridge cartridge, byte[] data) {
         super(cartridge, data);
      }

      @Override
      public void receive() {
         Player player = this.context.getServerHandler().playerEntity;

         try {
            new MCGameboiiSave(player).saveData(this.data, this.cartridge);
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   private abstract static class SaveLoad<T extends AbstractMessage<T>> extends AbstractMessage<T> {
      Cartridge cartridge;
      byte[] data;

      public SaveLoad() {
      }

      public SaveLoad(Cartridge cartridge, byte[] data) {
         this.cartridge = cartridge;
         this.data = data;
      }

      public void fromBytes(ByteBuf buf) {
         this.cartridge = Cartridge.get(ByteBufUtils.readUTF8String(buf));
         this.data = new byte[buf.readInt()];
         buf.readBytes(this.data);
      }

      public void toBytes(ByteBuf buf) {
         ByteBufUtils.writeUTF8String(buf, this.cartridge.id);
         buf.writeInt(this.data.length);
         buf.writeBytes(this.data);
      }
   }
}
