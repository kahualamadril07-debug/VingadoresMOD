// Port fiel do original 1.7.10 (Fase 6m) - leitor funcional de um valor JSON.
package com.fiskmods.heroes.client.pack.json;

import com.google.gson.stream.JsonReader;
import java.io.IOException;

public interface JsonReaderFunc<T> {
   T read(JsonReader var1) throws IOException;
}
