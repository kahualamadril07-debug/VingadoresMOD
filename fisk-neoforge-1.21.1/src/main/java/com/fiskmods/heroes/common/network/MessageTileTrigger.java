package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.NotNull;

/** Port fiel de MessageTileTrigger (1.7.10): trigger de tile entity (ambas as direcoes). */
public class MessageTileTrigger extends AbstractMessage<MessageTileTrigger> {
   private DimensionalCoords coords;
   private int id;
   private byte[] data;

   public MessageTileTrigger() {
   }

   private MessageTileTrigger(DimensionalCoords coords, @NotNull Player player, byte[] data) {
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
      boolean isClient = FMLEnvironment.dist.isClient();
      if (sender != null && (!isClient || sender != FiskHeroes.proxy.getPlayer())) {
         Level level = this.getWorld(this.coords.dimension);
         if (level != null) {
            BlockEntity tile = level.getBlockEntity(this.coords.toBlockPos());
            if (tile instanceof ITileDataCallback) {
               ((ITileDataCallback) tile).receive(sender, new FriendlyByteBuf(Unpooled.copiedBuffer(this.data)));
               if (!isClient) {
                  SHNetworkManager.wrapper.sendToDimension(new MessageTileTrigger(this.coords, sender, this.data), this.coords.dimension);
               }
            }
         }
      }
   }

   public interface ITileDataCallback {
      void receive(Player var1, FriendlyByteBuf var2);

      default void sendToServer(Consumer<FriendlyByteBuf> c) {
         BlockEntity tile = (BlockEntity) this;
         if (tile.getLevel().isClientSide()) {
            Player from = FiskHeroes.proxy.getPlayer();
            if (from != null) {
               FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
               c.accept(buf);
               byte[] data = new byte[buf.readableBytes()];
               buf.getBytes(buf.readerIndex(), data);
               SHNetworkManager.wrapper.sendToServer(new MessageTileTrigger(new DimensionalCoords(tile), from, data));
               this.receive(from, buf);
            }
         }
      }
   }
}
