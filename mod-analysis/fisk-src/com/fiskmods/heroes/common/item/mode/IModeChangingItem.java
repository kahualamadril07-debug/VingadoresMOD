package com.fiskmods.heroes.common.item.mode;

import com.fiskmods.heroes.client.hud.HudElementItemModeDial;
import com.fiskmods.heroes.common.item.IScrollAction;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

public interface IModeChangingItem<T extends Enum<T>> extends IScrollAction, MessageItemTrigger.IItemDataCallback {
   ModeState<T> getState();

   @SideOnly(Side.CLIENT)
   @Override
   default boolean hasScrollAction(EntityPlayer player, ItemStack stack) {
      return this.getState().test(player, stack);
   }

   @SideOnly(Side.CLIENT)
   @Override
   default void onScroll(EntityPlayer player, ItemStack stack, int scroll) {
      HudElementItemModeDial hud = this.getState().getHud();
      if (hud.scrollCooldown == 0) {
         int index = this.getState().getIndex(stack);
         int i = this.getState().clamp(index + MathHelper.func_76125_a(scroll, -1, 1));
         if (index != i) {
            hud.scrollCooldown = 3;
            this.sendToServer(stack, buf -> buf.writeByte(i));
         }
      }
   }

   @Override
   default void receive(EntityPlayer sender, ItemStack stack, ByteBuf buf) {
      if (!sender.field_70170_p.field_72995_K) {
         T from = this.getState().get(stack);
         T to = this.getState().valueOf(this.getState().set(stack, buf.readByte() & 255));
         this.onChangeMode(sender, stack, from, to);
      }
   }

   void onChangeMode(EntityPlayer var1, ItemStack var2, T var3, T var4);
}
