package com.fiskmods.heroes.client.pack.json;

import com.fiskmods.heroes.client.pack.IHPObject;
import java.io.IOException;

public interface IJsonObject<T extends IJsonObject<T>> extends IHPObject<T> {
   String getParent();

   void inherit(T var1) throws IOException;
}
