// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.resource;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.sound.ISoundDispatcher;
import java.io.IOException;
import java.io.InputStream;

public interface IResourceProvider {
   InputStream getInputStream(Cartridge var1, String var2) throws IOException;

   ISoundDispatcher loadSoundData(Cartridge var1, String var2) throws IOException;
}
