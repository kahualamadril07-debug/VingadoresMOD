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

   // fiel (fase 6d): registro de texturas escutadas + cache de valores por tick
   // NOTA (1.21.1): o ItemStack do 1.7 era chave por identidade — aqui
   // IdentityHashMap preserva a semantica (o equals do 1.21 e por conteudo)
   private final java.util.Set<ResourceLocation> resources = new java.util.HashSet<>();
   private final java.util.Map<net.minecraft.world.entity.Entity, java.util.Map<net.minecraft.world.item.ItemStack, java.util.Map<com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx, ResourceLocation>>> resourceValues = new java.util.HashMap<>();

   public static void listen(ResourceLocation location) {
      INSTANCE.resources.add(location);
   }

   public static void listen(java.util.Collection<ResourceLocation> locations) {
      INSTANCE.resources.addAll(locations);
   }

   public static ResourceLocation compute(
      com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx tx, net.minecraft.world.entity.Entity entity, net.minecraft.world.item.ItemStack stack
   ) {
      return INSTANCE.resourceValues
         .computeIfAbsent(entity, k -> new java.util.IdentityHashMap<>())
         .computeIfAbsent(stack, k -> new java.util.HashMap<>())
         .computeIfAbsent(tx, k -> k.compute(entity, stack));
   }

   // fiel: escuta textura (cliente — fase 4)
   public static void loadAndListen(ResourceLocation texture) {
      listen(texture);
   }
}
