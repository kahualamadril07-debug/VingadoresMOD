package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.fisktag.common.game.ControlPoint;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.world.World;

public enum DispatchContextType {
   NONE(null),
   ENTITY(EntityContext::fromBytes),
   CONTROL_POINT(ControlPoint::fromBytes);

   private final Function<ByteBuf, Function<World, ?>> func;

   DispatchContextType(Function<ByteBuf, Function<World, ?>> f) {
      this.func = f;
   }

   public Function<World, ?> fromBytes(ByteBuf buf) {
      return this.func.apply(buf);
   }
}
