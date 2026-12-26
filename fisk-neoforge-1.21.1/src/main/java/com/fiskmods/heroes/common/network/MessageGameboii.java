// Port fiel do original 1.7.10 (Fase 5f) - rede do gameboii (transporte na Fase 7).
package com.fiskmods.heroes.common.network;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.Engine;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.common.gameboii.MCGameboiiSave;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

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
         this.cartridge = Cartridge.get(readUTF8String(buf));
      }

      public void toBytes(ByteBuf buf) {
         writeUTF8String(buf, this.cartridge.id);
      }

      @Override
      public void receive() {
         // fiel: jogador local + cartucho — abre a tela do gameboii
         this.getPlayer();
         if (this.cartridge != null) {
            this.open();
         }
      }

      @OnlyIn(Dist.CLIENT)
      private void open() {
         Minecraft.getInstance().setScreen(new GuiGameboii(this.cartridge));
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
         this.cartridge = Cartridge.get(readUTF8String(buf));
      }

      public void toBytes(ByteBuf buf) {
         writeUTF8String(buf, this.cartridge.id);
      }

      @Override
      public void receive() {
         // NOTA (Fase 7): remetente via sender do transporte (original: context do canal)
         if (this.sender instanceof ServerPlayer player) {
            try {
               byte[] data = new MCGameboiiSave(player).loadData(this.cartridge);
               if (data != null) {
                  SHNetworkManager.wrapper.sendTo(new MessageGameboii.Load(this.cartridge, data), player);
               }
            } catch (Exception e) {
               e.printStackTrace();
            }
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
         // NOTA (Fase 7): remetente via sender do transporte (original: context do canal)
         if (this.sender != null) {
            try {
               new MCGameboiiSave(this.sender).saveData(this.data, this.cartridge);
            } catch (Exception e) {
               e.printStackTrace();
            }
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
         this.cartridge = Cartridge.get(readUTF8String(buf));
         this.data = new byte[buf.readInt()];
         buf.readBytes(this.data);
      }

      public void toBytes(ByteBuf buf) {
         writeUTF8String(buf, this.cartridge.id);
         buf.writeInt(this.data.length);
         buf.writeBytes(this.data);
      }
   }

   // NOTA (1.21.1): ByteBufUtils do FML 1.7.x nao existe — UTF no formato
   // dele (comprimento short + bytes), suficiente p/ o transporte da Fase 7
   static String readUTF8String(ByteBuf buf) {
      int len = buf.readShort();
      byte[] bytes = new byte[len];
      buf.readBytes(bytes);
      return new String(bytes, StandardCharsets.UTF_8);
   }

   static void writeUTF8String(ByteBuf buf, String s) {
      byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
      buf.writeShort(bytes.length);
      buf.writeBytes(bytes);
   }
}
