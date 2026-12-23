package com.fiskmods.heroes.client.pack;

import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;

public interface IHPObject<T extends IHPObject<T>> {
   default void init(ResourceManager manager) throws IOException {
   }

   default void postInit(ResourceManager manager) throws IOException {
   }
}
