package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class MessageItemTrigger extends AbstractMessage<MessageItemTrigger> {
   private int id;
   private byte[] data;

   public MessageItemTrigger() {
   }

   private MessageItemTrigger(int id, byte[] data) {
      this.id = id;
      this.data = data;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.data = new byte[buf.readableBytes()];
      buf.readBytes(this.data);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeBytes(this.data);
   }

   @Override
   public void receive() {
      Player sender = this.getPlayer();
      ItemStack stack = sender.getHeldItem();
      if (stack != null && stack.getItem() instanceof MessageItemTrigger.IItemDataCallback && stack.getItem() == Item.getItemById(this.id)) {
         ((MessageItemTrigger.IItemDataCallback)stack.getItem()).receive(sender, stack, Unpooled.copiedBuffer(this.data));
      }
   }

   public interface IItemDataCallback {
      void receive(Player var1, ItemStack var2, ByteBuf var3);

      default void sendToServer(ItemStack stack, Consumer<ByteBuf> c) {
         Player from = FiskHeroes.proxy.getPlayer();
         if (from != null && from.worldObj.isRemote) {
            ByteBuf buf = Unpooled.buffer();
            c.accept(buf);
            SHNetworkManager.wrapper.sendToServer(new MessageItemTrigger(Item.getIdFromItem(stack.getItem()), buf.array()));
            this.receive(from, stack, buf);
         }
      }

      static void sendDataToServer(ItemStack stack, Consumer<ByteBuf> c) {
         if (stack != null && stack.getItem() instanceof MessageItemTrigger.IItemDataCallback) {
            ((MessageItemTrigger.IItemDataCallback)stack.getItem()).sendToServer(stack, c);
         }
      }
   }
}
