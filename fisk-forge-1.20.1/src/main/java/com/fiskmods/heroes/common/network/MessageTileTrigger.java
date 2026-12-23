package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public class MessageTileTrigger extends AbstractMessage<MessageTileTrigger> {
   private DimensionalCoords coords;
   private int id;
   private byte[] data;

   public MessageTileTrigger() {
   }

   private MessageTileTrigger(DimensionalCoords coords, @Nonnull Player player, byte[] data) {
      this.coords = coords;
      this.data = data;
      this.id = player.getId();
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
      Player sender = this.getSender(this.id);
      if (sender != null && (!this.context.side.isClient() || sender != FiskHeroes.proxy.getPlayer())) {
         try {
            BlockEntity tile = this.getWorld(this.coords.dimension)
               .getBlockEntity(this.coords.getX(), this.coords.getY(), this.coords.getZ());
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
      void receive(Player var1, ByteBuf var2);

      default void sendToServer(Consumer<ByteBuf> c) {
         BlockEntity tile = (BlockEntity)this;
         if (tile.getWorld().isClientSide) {
            Player from = FiskHeroes.proxy.getPlayer();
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
