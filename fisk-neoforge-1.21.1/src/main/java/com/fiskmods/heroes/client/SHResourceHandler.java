package com.fiskmods.heroes.client;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.pack.HPObjectReader;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx;
import com.fiskmods.heroes.client.pack.json.model.JsonModel;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.fisktag.client.render.shader.ShieldShader;
import com.fiskmods.fisktag.client.render.shader.SilhouetteShader;
import com.fiskmods.heroes.client.pack.json.sound.JsonSound;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.pack.JSHeroesResources;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.JSVarInterpreter;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.io.IOException;
import java.io.StringReader;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

// fiel: SHResourceHandler original (1.7.10) integral — handler de recursos do cliente: reload recarrega trail V9/modelo sombrero/beams/hero renderers/texturas e dispara os consumidores de JsonSound escutados (listen(Pair)); cache de ResourceVarTx limpo por tick
// NOTA (1.21.1): o original era enum + IResourceManagerReloadListener registrado no FML bus e no manager de reload; aqui classe com INSTANCE (forma do stub) implementando ResourceManagerReloadListener, registrada no RegisterClientReloadListenersEvent em FiskHeroes (lote de reload F6bj); onClientTick vira ClientTickEvent.Post no EVENT_BUS. Fora por ausencia no port (NOTA inline): WeaponRendererLoader (fisktag), shaders Silhouette/Shield, reload dos atlas Icon/HeroTextureMap, bindTexture da loadQueue, JSHeroesResources.onFinishLoading, ItemMetahumanLog.clearCache, HeroPackListEntry.PACK_ICONS, ProgressManager do FML (padrao HeroRendererLoader), e a remocao do mapa interno do TextureManager em clearTextures (SHReflection sem o framework GenericField; texturas do manager recarregam sozinhas).
public class SHResourceHandler implements ResourceManagerReloadListener {
   public static final SHResourceHandler INSTANCE = new SHResourceHandler();
   private static final String MISSING_TRAIL = "{\"fade\":10,\"lightning\":{\"color\":0xFF4D00,\"density\":6,\"differ\":0.435}}";
   private static final String MISSING_BEAM = "{\"aspects\":[{\"type\":\"LASER\",\"core\":{},\"bloom\":{}}]}";
   // fiel (fase 6d): cache de valores por tick — ItemStack por identidade (equals moderno e por conteudo)
   private final Map<net.minecraft.world.entity.Entity, Map<net.minecraft.world.item.ItemStack, Map<ResourceVarTx, ResourceLocation>>> resourceValues = new HashMap<>();
   private final Set<ResourceLocation> resources = new HashSet<>();
   private final Set<ResourceLocation> loadQueue = new HashSet<>();
   // fiel: multimapa de eventos de som escutados por dominio do pack (disparados em loadSounds no reload)
   private final Multimap<String, Pair<ResourceLocation, Consumer<JsonSound>>> soundEvents = HashMultimap.create();
   // NOTA: pre-reload valem os fallbacks do stub (JsonTrail.DEFAULT / dispatcher EMPTY) — loadV9Trail/loadV9Sounds substituem no reload, como o original anulava e relia
   private V9SoundHandler soundHandlerV9 = new V9SoundHandler(SoundDispatcher.EMPTY);
   private JsonHeroRenderer missingRenderer;
   private JsonTrail trailV9 = JsonTrail.DEFAULT;
   private TblModelBase modelSombrero;
   private JsonBeam beamHeatVision;
   private JsonBeam beamEnergyProj;
   private JsonBeam beamCharged;
   private JsonBeam beamEnergyManip;
   private JsonBeam beamLightning;
   private JsonBeam beamRepulsor;
   private SilhouetteShader silhouetteShader;
   private ShieldShader shieldShader;
   public boolean freezeLoading = true;
   public boolean initialized;
   boolean logWarnings;
   public String currentDomain;

   public SHResourceHandler() {
   }

   public static String getCurrentDomain(String _default) {
      return INSTANCE.currentDomain != null ? INSTANCE.currentDomain : _default;
   }

   public static void listen(ResourceLocation location) {
      INSTANCE.resources.add(location);
   }

   public static void loadAndListen(ResourceLocation location) {
      INSTANCE.loadQueue.add(location);
      listen(location);
   }

   public static void listen(Collection<ResourceLocation> locations) {
      INSTANCE.resources.addAll(locations);
   }

   public static ResourceLocation compute(
      ResourceVarTx tx, net.minecraft.world.entity.Entity entity, net.minecraft.world.item.ItemStack stack
   ) {
      return INSTANCE.resourceValues
         .computeIfAbsent(entity, k -> new java.util.IdentityHashMap<>())
         .computeIfAbsent(stack, k -> new HashMap<>())
         .computeIfAbsent(tx, k -> k.compute(entity, stack));
   }

   // fiel: listen(Pair) original — registra o consumidor de JsonSound sob o dominio corrente do pack
   public static void listen(Pair<ResourceLocation, Consumer<JsonSound>> p) {
      INSTANCE.soundEvents.put(HeroPackEngine.getCurrentDomain(), p);
   }

   // fiel: register() original — bus de eventos (tick); o listener de reload e registrado em FiskHeroes via RegisterClientReloadListenersEvent (F6bj)
   public static void register() {
      NeoForge.EVENT_BUS.register(INSTANCE);
   }

   // fiel: onClientTick (Phase.END) original — limpa o cache de valores de recurso a cada tick
   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      this.resourceValues.values().forEach(Map::clear);
   }

   // fiel: func_110549_a original — entrada do ResourceManagerReloadListener (metodo abstrato do 1.21.1)
   @Override
   public void onResourceManagerReload(ResourceManager manager) {
      this.onResourceManagerReload(manager, false);
   }

   // fiel: onResourceManagerReload original — recarga completa dos recursos do cliente sob o dominio fiskheroes
   public void onResourceManagerReload(ResourceManager manager, boolean packs) {
      if (!this.freezeLoading) {
         if (!this.initialized) {
            this.initialized = true;
            packs = true;
         }

         if (packs) {
            this.clearCaches();
            this.clearTextures();
            JSVarInterpreter.clear();
            this.logWarnings = true;
            this.currentDomain = "fiskheroes";
            this.loadV9Trail(manager);
            this.loadSombreroModel(manager);
            HeroRendererLoader.load(manager);
            com.fiskmods.fisktag.client.WeaponRendererLoader.load(manager);
            this.currentDomain = "fiskheroes";
            this.loadBeam(manager, "heat_vision", t -> this.beamHeatVision = t);
            this.loadBeam(manager, "energy_projection", t -> this.beamEnergyProj = t);
            this.loadBeam(manager, "charged_beam", t -> this.beamCharged = t);
            this.loadBeam(manager, "energy_discharge", t -> this.beamEnergyManip = t);
            this.loadBeam(manager, "lightning_cast", t -> this.beamLightning = t);
            this.loadBeam(manager, "repulsor_blast", t -> this.beamRepulsor = t);

            // NOTA: IconTextureMap/HeroTextureMap reload adiados — lote pack/atlas; ShaderProgram/SilhouetteShader/ShieldShader registram via RegisterShadersEvent (lote F9k, ver FiskHeroes)

            HeroRendererLoader.loadTextures(manager);
            com.fiskmods.fisktag.client.WeaponRendererLoader.loadTextures(manager);

            this.currentDomain = "fiskheroes";
            this.loadV9Sounds(manager);
            this.loadSounds(manager);
            // NOTA: bindTexture da loadQueue sem equivalente no 1.21.1 (textura resolve por ResourceLocation no draw)
            this.loadQueue.clear();
            this.logWarnings = false;
            this.currentDomain = null;
            this.clearCaches();
            JSHeroesResources.onFinishLoading(); // fiel: fim do onResourceManagerReload original
         }

         // NOTA: ItemMetahumanLog.clearCache e HeroPackListEntry.PACK_ICONS.clear adiados (metodo ausente / GUI F7)
      }
   }

   // fiel: loadSounds original — le cada JsonSound escutado do seu dominio e dispara o consumidor (ProgressManager do FML omitido, padrao HeroRendererLoader)
   public void loadSounds(ResourceManager manager) {
      for (Map.Entry<String, Collection<Pair<ResourceLocation, Consumer<JsonSound>>>> e : this.soundEvents.asMap().entrySet()) {
         this.currentDomain = e.getKey();

         for (Pair<ResourceLocation, Consumer<JsonSound>> p : e.getValue()) {
            try {
               p.getValue().accept(JsonSound.READER.read(manager, p.getKey()));
            } catch (Exception e1) {
               e1.printStackTrace();
            }
         }
      }

      this.soundEvents.clear();
   }

   // fiel: loadV9Sounds original
   public void loadV9Sounds(ResourceManager manager) {
      Map<String, Set<String>> map = new HashMap<>();
      map.put(SoundTrigger.MOVE.name(), Set.of("fiskheroes:super_speed_move_loop_cw"));
      map.put(SoundTrigger.SPRINT.name(), Set.of("fiskheroes:super_speed_sprint_zoom"));
      map.put(SoundTrigger.STOP.name(), Set.of("fiskheroes:super_speed_stop_zoom"));
      this.soundHandlerV9 = new V9SoundHandler(FiskHeroes.proxy.createSoundDispatcher(map));
   }

   // fiel: loadV9Trail original (fallback embutido em caso de falha)
   public void loadV9Trail(ResourceManager manager) {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath("fiskheroes", "velocity_nine");
      this.trailV9 = null;

      try {
         this.trailV9 = JsonTrail.READER.read(manager, location);
      } catch (IOException e) {
         e.printStackTrace();
         HeroPackEngine.LOGGER.warn("Using fallback trail renderer for {}", new Object[]{location});

         try {
            this.trailV9 = JsonTrail.READER.read(manager, new StringReader(MISSING_TRAIL), location);
         } catch (Exception e1) {
            throw new RuntimeException(
               "An error was caught while reading the fallback trail renderer, something has gone horribly, horribly wrong! (Please contact your local FiskFille.)",
               e1
            );
         }
      }
   }

   // fiel: loadSombreroModel original
   public void loadSombreroModel(ResourceManager manager) {
      this.modelSombrero = null;

      try {
         this.modelSombrero = JsonModel.read(manager, ResourceLocation.fromNamespaceAndPath("fiskheroes", "sombrero")).create();
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   // fiel: loadBeam original (fase 6n) — fallback LASER embutido
   public void loadBeam(ResourceManager manager, String name, Consumer<JsonBeam> c) {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath("fiskheroes", name);
      c.accept(null);

      try {
         c.accept(JsonBeam.READER.read(manager, location));
      } catch (IOException e) {
         e.printStackTrace();
         HeroPackEngine.LOGGER.warn("Using fallback beam renderer for {}", new Object[]{location});

         try {
            c.accept(JsonBeam.READER.read(manager, new StringReader(MISSING_BEAM), location));
         } catch (Exception e1) {
            throw new RuntimeException(
               "An error was caught while reading the fallback beam renderer, something has gone horribly, horribly wrong! (Please contact your local FiskFille.)",
               e1
            );
         }
      }
   }

   // fiel: clearCaches original — NOTA: JSHeroRenderer/JSWeaponRenderer (caches JS) adiados com a engine JS (F7)
   public void clearCaches() {
      HPObjectReader.clearAllCaches();
      JsonModel.clearCache();
      FskAnimation.clearCache();
   }

   // fiel: clearTextures original — NOTA (1.21.1): a remocao do mapa interno do TextureManager via SHReflection nao tem acesso publico; o manager recarrega as proprias texturas no reload vanilla
   public void clearTextures() {
      this.resources.clear();
   }

   public static JsonHeroRenderer getDefaultRenderer() {
      return INSTANCE.missingRenderer;
   }

   public static JsonTrail getV9Trail() {
      return INSTANCE.trailV9;
   }

   public static V9SoundHandler getV9Sounds() {
      return INSTANCE.soundHandlerV9;
   }

   public static TblModelBase getSombreroModel() {
      return INSTANCE.modelSombrero;
   }

   // fiel: getters estaticos do original (SHResourceHandler.getSilhouetteShader/getShieldShader);
   // as instancias chegam pelo callback do RegisterShadersEvent (lote F9k, ver FiskHeroes)
   public static SilhouetteShader getSilhouetteShader() {
      return INSTANCE.silhouetteShader;
   }

   public static ShieldShader getShieldShader() {
      return INSTANCE.shieldShader;
   }

   public void setSilhouetteShader(SilhouetteShader silhouetteShader) {
      this.silhouetteShader = silhouetteShader;
   }

   public void setShieldShader(ShieldShader shieldShader) {
      this.shieldShader = shieldShader;
   }

   public static JsonBeam getHeatVisionBeam() {
      return INSTANCE.beamHeatVision;
   }

   public static JsonBeam getEnergyProjBeam() {
      return INSTANCE.beamEnergyProj;
   }

   public static JsonBeam getChargedBeam() {
      return INSTANCE.beamCharged;
   }

   public static JsonBeam getEnergyManipBeam() {
      return INSTANCE.beamEnergyManip;
   }

   public static JsonBeam getLightningBeam() {
      return INSTANCE.beamLightning;
   }

   public static JsonBeam getRepulsorBeam() {
      return INSTANCE.beamRepulsor;
   }
}
