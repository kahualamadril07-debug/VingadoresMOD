package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.sound.JsonSound;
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

   // fiel (fase 6n): beam renderers padrao (carregados no ciclo de load; ate la null)
   private com.fiskmods.heroes.client.pack.json.beam.JsonBeam beamHeatVision;
   private com.fiskmods.heroes.client.pack.json.beam.JsonBeam beamEnergyProj;
   private com.fiskmods.heroes.client.pack.json.beam.JsonBeam beamCharged;
   private com.fiskmods.heroes.client.pack.json.beam.JsonBeam beamEnergyManip;
   private com.fiskmods.heroes.client.pack.json.beam.JsonBeam beamLightning;
   private com.fiskmods.heroes.client.pack.json.beam.JsonBeam beamRepulsor;

   // fiel (fase 6n): carrega um beam padrao com fallback LASER embutido
   public void loadBeam(net.minecraft.server.packs.resources.ResourceManager manager, String name, java.util.function.Consumer<com.fiskmods.heroes.client.pack.json.beam.JsonBeam> c) {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath("fiskheroes", name);
      c.accept(null);

      try {
         c.accept(com.fiskmods.heroes.client.pack.json.beam.JsonBeam.READER.read(manager, location));
      } catch (java.io.IOException e) {
         e.printStackTrace();
         com.fiskmods.heroes.pack.HeroPackEngine.LOGGER.warn("Using fallback beam renderer for {}", new Object[]{location});

         try {
            c.accept(com.fiskmods.heroes.client.pack.json.beam.JsonBeam.READER.read(manager, new java.io.StringReader("{\"aspects\":[{\"type\":\"LASER\",\"core\":{},\"bloom\":{}}]}"), location));
         } catch (Exception e1) {
            throw new RuntimeException(
               "An error was caught while reading the fallback beam renderer, something has gone horribly, horribly wrong! (Please contact your local FiskFille.)",
               e1
            );
         }
      }
   }

   public static com.fiskmods.heroes.client.pack.json.beam.JsonBeam getHeatVisionBeam() {
      return INSTANCE.beamHeatVision;
   }

   public static com.fiskmods.heroes.client.pack.json.beam.JsonBeam getEnergyProjBeam() {
      return INSTANCE.beamEnergyProj;
   }

   public static com.fiskmods.heroes.client.pack.json.beam.JsonBeam getChargedBeam() {
      return INSTANCE.beamCharged;
   }

   public static com.fiskmods.heroes.client.pack.json.beam.JsonBeam getEnergyManipBeam() {
      return INSTANCE.beamEnergyManip;
   }

   public static com.fiskmods.heroes.client.pack.json.beam.JsonBeam getLightningBeam() {
      return INSTANCE.beamLightning;
   }

   public static com.fiskmods.heroes.client.pack.json.beam.JsonBeam getRepulsorBeam() {
      return INSTANCE.beamRepulsor;
   }

   // fiel (fase 6d): registro de texturas escutadas + cache de valores por tick
   // NOTA (1.21.1): o ItemStack do 1.7 era chave por identidade — aqui
   // IdentityHashMap preserva a semantica (o equals do 1.21 e por conteudo)
   private final java.util.Set<ResourceLocation> resources = new java.util.HashSet<>();
   // fiel: multimapa de eventos de som escutados por dominio do pack (disparo dos consumidores no reload integral do handler — fase propria)
   private final com.google.common.collect.Multimap<String, com.fiskmods.heroes.common.Pair<ResourceLocation, java.util.function.Consumer<JsonSound>>> soundEvents = com.google.common.collect.HashMultimap.create();
   private final java.util.Map<net.minecraft.world.entity.Entity, java.util.Map<net.minecraft.world.item.ItemStack, java.util.Map<com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx, ResourceLocation>>> resourceValues = new java.util.HashMap<>();

   public static void listen(ResourceLocation location) {
      INSTANCE.resources.add(location);
   }

   public static void listen(java.util.Collection<ResourceLocation> locations) {
      INSTANCE.resources.addAll(locations);
   }

   // fiel: listen(Pair) original — registra o consumidor de JsonSound sob o dominio corrente do pack
   public static void listen(com.fiskmods.heroes.common.Pair<ResourceLocation, java.util.function.Consumer<JsonSound>> p) {
      INSTANCE.soundEvents.put(com.fiskmods.heroes.pack.HeroPackEngine.getCurrentDomain(), p);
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
