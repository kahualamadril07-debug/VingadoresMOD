package com.fiskmods.heroes.client;

import com.fiskmods.fisktag.client.WeaponRendererLoader;
import com.fiskmods.fisktag.client.render.shader.ShieldShader;
import com.fiskmods.fisktag.client.render.shader.SilhouetteShader;
import com.fiskmods.fisktag.client.render.weapon.JSWeaponRenderer;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.gui.heropacks.HeroPackListEntry;
import com.fiskmods.heroes.client.pack.HPObjectReader;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.ResourceVarTx;
import com.fiskmods.heroes.client.pack.json.model.JsonModel;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.client.pack.json.sound.JsonSound;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.render.hero.JSHeroRenderer;
import com.fiskmods.heroes.client.render.shader.ShaderProgram;
import com.fiskmods.heroes.client.texture.HeroTextureMap;
import com.fiskmods.heroes.client.texture.IconTextureMap;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.item.ItemMetahumanLog;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.JSHeroesResources;
import com.fiskmods.heroes.pack.JSVarInterpreter;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import java.io.IOException;
import java.io.StringReader;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.language.IReloadableResourceManager;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.server.packs.resources.language.IResourceManagerReloadListener;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

public enum SHResourceHandler implements IResourceManagerReloadListener {
   INSTANCE;

   private static final String MISSING_TRAIL = "{\"fade\":10,\"lightning\":{\"color\":0xFF4D00,\"density\":6,\"differ\":0.435}}";
   private static final String MISSING_BEAM = "{\"aspects\":[{\"type\":\"LASER\",\"core\":{},\"bloom\":{}}]}";
   private final WeakHashMap<Entity, Map<ItemStack, Map<ResourceVarTx, ResourceLocation>>> resourceValues = new WeakHashMap<>();
   private final Set<ResourceLocation> resources = new HashSet<>();
   private final Set<ResourceLocation> loadQueue = new HashSet<>();
   private final Multimap<String, Pair<ResourceLocation, Consumer<JsonSound>>> soundEvents = HashMultimap.create();
   private V9SoundHandler soundHandlerV9;
   private JsonHeroRenderer missingRenderer;
   private JsonTrail trailV9;
   private TblModelBase modelSombrero;
   private SilhouetteShader silhouetteShader;
   private ShieldShader shieldShader;
   private JsonBeam beamHeatVision;
   private JsonBeam beamEnergyProj;
   private JsonBeam beamCharged;
   private JsonBeam beamEnergyManip;
   private JsonBeam beamRepulsor;
   private JsonBeam beamLightning;
   public boolean freezeLoading = true;
   public boolean initialized;
   boolean logWarnings;
   public String currentDomain;

   SHResourceHandler() {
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

   public static ResourceLocation compute(ResourceVarTx tx, Entity entity, ItemStack stack) {
      return INSTANCE.resourceValues
         .computeIfAbsent(entity, k -> new HashMap<>())
         .computeIfAbsent(stack, k -> new HashMap<>())
         .computeIfAbsent(tx, k -> k.compute(entity, stack));
   }

   public static void listen(Pair<ResourceLocation, Consumer<JsonSound>> p) {
      INSTANCE.soundEvents.put(HeroPackEngine.getCurrentDomain(), p);
   }

   public static void register() {
      FMLCommonHandler.instance().bus().register(INSTANCE);
      ((IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager()).registerReloadListener(INSTANCE);
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         this.resourceValues.values().forEach(Map::clear);
      }
   }

   public void onResourceManagerReload(IResourceManager manager) {
      this.onResourceManagerReload(manager, false);
   }

   public void onResourceManagerReload(IResourceManager manager, boolean packs) {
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
            WeaponRendererLoader.load(manager);
            this.currentDomain = "fiskheroes";
            this.loadBeam(manager, "heat_vision", t -> this.beamHeatVision = t);
            this.loadBeam(manager, "energy_projection", t -> this.beamEnergyProj = t);
            this.loadBeam(manager, "charged_beam", t -> this.beamCharged = t);
            this.loadBeam(manager, "energy_discharge", t -> this.beamEnergyManip = t);
            this.loadBeam(manager, "lightning_cast", t -> this.beamLightning = t);
            this.loadBeam(manager, "repulsor_blast", t -> this.beamRepulsor = t);

            try {
               if (IconTextureMap.getInstance() != null) {
                  IconTextureMap.getInstance().loadTexture(manager);
               }

               ShaderProgram.deletePrograms();
               this.silhouetteShader = new SilhouetteShader();
               this.shieldShader = new ShieldShader();
            } catch (Exception e) {
               e.printStackTrace();
            }

            HeroRendererLoader.loadTextures(manager);
            WeaponRendererLoader.loadTextures(manager);

            try {
               if (HeroTextureMap.getInstance() != null) {
                  HeroTextureMap.getInstance().loadTexture(manager);
               }
            } catch (IOException e) {
               e.printStackTrace();
            }

            this.currentDomain = "fiskheroes";
            this.loadV9Sounds(manager);
            this.loadSounds(manager);
            this.loadQueue.forEach(Minecraft.getMinecraft().getTextureManager()::bindTexture);
            this.loadQueue.clear();
            this.logWarnings = false;
            this.currentDomain = null;
            this.clearCaches();
            JSHeroesResources.onFinishLoading();
         }

         ItemMetahumanLog.clearCache("fiskheroes");
         HeroPackListEntry.PACK_ICONS.clear();
      }
   }

   public void loadSounds(IResourceManager manager) {
      ProgressBar bar = ProgressManager.push("Loading sound events", this.soundEvents.size(), false);

      for (Entry<String, Collection<Pair<ResourceLocation, Consumer<JsonSound>>>> e : this.soundEvents.asMap().entrySet()) {
         this.currentDomain = e.getKey();

         for (Pair<ResourceLocation, Consumer<JsonSound>> p : e.getValue()) {
            bar.step(p.getKey().toString());

            try {
               p.getValue().accept(JsonSound.READER.read(manager, p.getKey()));
            } catch (Exception e1) {
               e1.printStackTrace();
            }
         }
      }

      ProgressManager.pop(bar);
      this.soundEvents.clear();
   }

   public void loadV9Sounds(IResourceManager manager) {
      Map<String, Set<String>> map = new HashMap<>();
      map.put(SoundTrigger.MOVE.name(), Sets.newHashSet(new String[]{"fiskheroes:super_speed_move_loop_cw"}));
      map.put(SoundTrigger.SPRINT.name(), Sets.newHashSet(new String[]{"fiskheroes:super_speed_sprint_zoom"}));
      map.put(SoundTrigger.STOP.name(), Sets.newHashSet(new String[]{"fiskheroes:super_speed_stop_zoom"}));
      this.soundHandlerV9 = new V9SoundHandler(FiskHeroes.proxy.createSoundDispatcher(map));
   }

   public void loadV9Trail(IResourceManager manager) {
      ResourceLocation location = new ResourceLocation("fiskheroes", "velocity_nine");
      this.trailV9 = null;

      try {
         this.trailV9 = JsonTrail.READER.read(manager, location);
      } catch (IOException e) {
         e.printStackTrace();
         HeroPackEngine.LOGGER.warn("Using fallback trail renderer for {}", new Object[]{location});

         try {
            this.trailV9 = JsonTrail.READER
               .read(manager, new StringReader("{\"fade\":10,\"lightning\":{\"color\":0xFF4D00,\"density\":6,\"differ\":0.435}}"), location);
         } catch (Exception e1) {
            throw new RuntimeException(
               "An error was caught while reading the fallback trail renderer, something has gone horribly, horribly wrong! (Please contact your local FiskFille.)",
               e1
            );
         }
      }
   }

   public void loadSombreroModel(IResourceManager manager) {
      this.modelSombrero = null;

      try {
         this.modelSombrero = JsonModel.read(manager, new ResourceLocation("fiskheroes", "sombrero")).create();
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   public void loadBeam(IResourceManager manager, String name, Consumer<JsonBeam> c) {
      ResourceLocation location = new ResourceLocation("fiskheroes", name);
      c.accept(null);

      try {
         c.accept(JsonBeam.READER.read(manager, location));
      } catch (IOException e) {
         e.printStackTrace();
         HeroPackEngine.LOGGER.warn("Using fallback beam renderer for {}", new Object[]{location});

         try {
            c.accept(JsonBeam.READER.read(manager, new StringReader("{\"aspects\":[{\"type\":\"LASER\",\"core\":{},\"bloom\":{}}]}"), location));
         } catch (Exception e1) {
            throw new RuntimeException(
               "An error was caught while reading the fallback beam renderer, something has gone horribly, horribly wrong! (Please contact your local FiskFille.)",
               e1
            );
         }
      }
   }

   public void clearCaches() {
      JSHeroRenderer.READER.clearCache();
      JSWeaponRenderer.READER.clearCache();
      HPObjectReader.clearAllCaches();
      JsonModel.clearCache();
      FskAnimation.clearCache();
   }

   public void clearTextures() {
      Map map = SHReflection.mapTextureObjectsField.get(Minecraft.getMinecraft().getTextureManager());

      for (ResourceLocation location : this.resources) {
         map.remove(location);
      }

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

   public static SilhouetteShader getSilhouetteShader() {
      return INSTANCE.silhouetteShader;
   }

   public static ShieldShader getShieldShader() {
      return INSTANCE.shieldShader;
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
