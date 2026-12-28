package com.fiskmods.heroes.client.pack.json.sound;

import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.world.level.Level;

// fiel: DispatchContextType original (1.7.10) integral — tipos de contexto de som com factory de leitura
// NOTA (1.21.1): CONTROL_POINT (fisktag) adiado — a classe ControlPoint nao existe no port (F7); entry preservada com factory null como NONE.
public enum DispatchContextType {
   NONE(null),
   ENTITY(EntityContext::fromBytes),
   CONTROL_POINT(null);

   private final Function<ByteBuf, Function<Level, ?>> func;

   DispatchContextType(Function<ByteBuf, Function<Level, ?>> f) {
      this.func = f;
   }

   public Function<Level, ?> fromBytes(ByteBuf buf) {
      return this.func.apply(buf);
   }
}
