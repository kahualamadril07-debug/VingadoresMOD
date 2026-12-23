package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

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
      EntityPlayer sender = this.getPlayer();
      ItemStack stack = sender.func_70694_bm();
      if (stack != null && stack.func_77973_b() instanceof MessageItemTrigger.IItemDataCallback && stack.func_77973_b() == Item.func_150899_d(this.id)) {
         ((MessageItemTrigger.IItemDataCallback)stack.func_77973_b()).receive(sender, stack, Unpooled.copiedBuffer(this.data));
      }
   }

   public interface IItemDataCallback {
      void receive(EntityPlayer var1, ItemStack var2, ByteBuf var3);

      default void sendToServer(ItemStack stack, Consumer<ByteBuf> c) {
         EntityPlayer from = FiskHeroes.proxy.getPlayer();
         if (from != null && from.field_70170_p.field_72995_K) {
            ByteBuf buf = Unpooled.buffer();
            c.accept(buf);
            SHNetworkManager.wrapper.sendToServer(new MessageItemTrigger(Item.func_150891_b(stack.func_77973_b()), buf.array()));
            this.receive(from, stack, buf);
         }
      }

      static void sendDataToServer(ItemStack stack, Consumer<ByteBuf> c) {
         if (stack != null && stack.func_77973_b() instanceof MessageItemTrigger.IItemDataCallback) {
            ((MessageItemTrigger.IItemDataCallback)stack.func_77973_b()).sendToServer(stack, c);
         }
      }
   }
}
