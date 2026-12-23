package com.fiskmods.heroes.client.pack;

import java.io.IOException;
import net.minecraft.client.resources.language.IResourceManager;

public interface IHPObject<T extends IHPObject<T>> {
   default void init(IResourceManager manager) throws IOException {
   }

   default void postInit(IResourceManager manager) throws IOException {
   }
}
