package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;

public class MessageTileTrigger extends AbstractMessage<MessageTileTrigger> {
   private DimensionalCoords coords;
   private int id;
   private byte[] data;

   public MessageTileTrigger() {
   }

   private MessageTileTrigger(DimensionalCoords coords, @Nonnull EntityPlayer player, byte[] data) {
      this.coords = coords;
      this.data = data;
      this.id = player.func_145782_y();
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.coords = SaveHelper.fromBytes(buf, DimensionalCoords.class);
      this.data = new byte[buf.readableBytes()];
      buf.readBytes(this.data);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      SaveHelper.toBytes(buf, this.coords);
      buf.writeBytes(this.data);
   }

   @Override
   public void receive() {
      EntityPlayer sender = this.getSender(this.id);
      if (sender != null && (!this.context.side.isClient() || sender != FiskHeroes.proxy.getPlayer())) {
         try {
            TileEntity tile = this.getWorld(this.coords.dimension)
               .func_147438_o(this.coords.field_71574_a, this.coords.field_71572_b, this.coords.field_71573_c);
            if (tile instanceof MessageTileTrigger.ITileDataCallback) {
               ((MessageTileTrigger.ITileDataCallback)tile).receive(sender, Unpooled.copiedBuffer(this.data));
               if (this.context.side.isServer()) {
                  SHNetworkManager.wrapper.sendToDimension(new MessageTileTrigger(this.coords, sender, this.data), this.coords.dimension);
               }
            }
         } catch (AbstractMessage.MessageException e) {
            e.printStackTrace();
         }
      }
   }

   public interface ITileDataCallback {
      void receive(EntityPlayer var1, ByteBuf var2);

      default void sendToServer(Consumer<ByteBuf> c) {
         TileEntity tile = (TileEntity)this;
         if (tile.func_145831_w().field_72995_K) {
            EntityPlayer from = FiskHeroes.proxy.getPlayer();
            if (from != null) {
               ByteBuf buf = Unpooled.buffer();
               c.accept(buf);
               SHNetworkManager.wrapper.sendToServer(new MessageTileTrigger(new DimensionalCoords(tile), from, buf.array()));
               this.receive(from, buf);
            }
         }
      }
   }
}
