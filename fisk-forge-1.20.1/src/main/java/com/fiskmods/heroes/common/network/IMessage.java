package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Port fiel da interface IMessage (cpw.mods.fml 1.7.10).
 * fromBytes/toBytes usam o mesmo ByteBuf de sempre.
 */
public interface IMessage {
   void fromBytes(FriendlyByteBuf buf);

   void toBytes(FriendlyByteBuf buf);
}
