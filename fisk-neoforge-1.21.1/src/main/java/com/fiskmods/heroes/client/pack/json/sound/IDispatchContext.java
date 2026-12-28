package com.fiskmods.heroes.client.pack.json.sound;

import io.netty.buffer.ByteBuf;

// fiel: IDispatchContext original (1.7.10) integral — contexto extra de um despacho de som
public interface IDispatchContext {
   DispatchContextType getContextType();

   Object createContext();

   void serializeContext(ByteBuf var1);
}
