package com.fiskmods.heroes.common.item.mode;

import com.fiskmods.heroes.client.hud.HudElementItemModeDial;
import com.fiskmods.heroes.common.item.IScrollAction;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;

public interface IModeChangingItem<T extends Enum<T>> extends IScrollAction, MessageItemTrigger.IItemDataCallback {
   ModeState<T> getState();

   @SideOnly(Side.CLIENT)
   @Override
   default boolean hasScrollAction(Player player, ItemStack stack) {
      return this.getState().test(player, stack);
   }

   @SideOnly(Side.CLIENT)
   @Override
   default void onScroll(Player player, ItemStack stack, int scroll) {
      HudElementItemModeDial hud = this.getState().getHud();
      if (hud.scrollCooldown == 0) {
         int index = this.getState().getIndex(stack);
         int i = this.getState().clamp(index + Mth.clamp_int(scroll, -1, 1));
         if (index != i) {
            hud.scrollCooldown = 3;
            this.sendToServer(stack, buf -> buf.writeByte(i));
         }
      }
   }

   @Override
   default void receive(Player sender, ItemStack stack, ByteBuf buf) {
      if (!sender.worldObj.isRemote) {
         T from = this.getState().get(stack);
         T to = this.getState().valueOf(this.getState().set(stack, buf.readByte() & 255));
         this.onChangeMode(sender, stack, from, to);
      }
   }

   void onChangeMode(Player var1, ItemStack var2, T var3, T var4);
}
