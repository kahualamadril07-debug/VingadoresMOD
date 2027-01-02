package com.fiskmods.heroes.client.pack.json.sound;

import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.world.level.Level;

// fiel: DispatchContextType original (1.7.10) integral — tipos de contexto de som com factory de leitura
// F9g: CONTROL_POINT ligado a factories fiéis de ControlPoint (fisktag), que passa a existir no port neste lote.
public enum DispatchContextType {
   NONE(null),
   ENTITY(EntityContext::fromBytes),
   CONTROL_POINT(com.fiskmods.fisktag.common.game.ControlPoint::fromBytes);

   private final Function<ByteBuf, Function<Level, ?>> func;

   DispatchContextType(Function<ByteBuf, Function<Level, ?>> f) {
      this.func = f;
   }

   public Function<Level, ?> fromBytes(ByteBuf buf) {
      return this.func.apply(buf);
   }
}
