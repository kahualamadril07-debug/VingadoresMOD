package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de SHResourceHandler (1.7.10): recursos de cliente — render/som na fase 4. */
public class SHResourceHandler {
   public static final SHResourceHandler INSTANCE = new SHResourceHandler();
   // fiel: trava de carregamento durante o init do cliente (ClientProxy libera no fim do init)
   public boolean freezeLoading = true;

   public SHResourceHandler() {
   }

   // fiel: registro de recursos de cliente (agendamento real de texturas/sons — lote pack/render)
   public static void register() {
   }

   // fiel: sons do Velocidade 9 (V9SoundHandler original — dispatcher na fase 4)
   public static V9SoundHandler getV9Sounds() {
      return new V9SoundHandler(SoundDispatcher.EMPTY);
   }

   // fiel: trail do Velocidade 9 (cliente — fase 4)
   public static JsonTrail getV9Trail() {
      return JsonTrail.DEFAULT;
   }

   // fiel: escuta textura (cliente — fase 4)
   public static void loadAndListen(ResourceLocation texture) {
   }
}
