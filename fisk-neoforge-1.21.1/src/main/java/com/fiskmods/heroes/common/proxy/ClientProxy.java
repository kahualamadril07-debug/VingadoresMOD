package com.fiskmods.heroes.common.proxy;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.render.entity.RenderGrappleRope;
import com.fiskmods.heroes.client.render.entity.RenderIronMan;
import com.fiskmods.heroes.client.render.entity.effect.RenderEarthCrack;
import com.fiskmods.heroes.client.render.entity.effect.RenderGravityWave;
import com.fiskmods.heroes.client.render.entity.effect.RenderSpeedBlur;
import com.fiskmods.heroes.client.render.entity.effect.RenderSpellDuplicate;
import com.fiskmods.heroes.client.render.arrow.ArrowRendererManager;
import com.fiskmods.heroes.client.render.entity.effect.RenderInvisible;
import com.fiskmods.heroes.client.render.entity.projectile.RenderCactusSpike;
import com.fiskmods.heroes.client.render.entity.projectile.RenderFireBlast;
import com.fiskmods.heroes.client.render.entity.projectile.RenderGrapplingHook;
import com.fiskmods.heroes.client.render.entity.projectile.RenderTrickArrow;
import net.minecraft.world.entity.EntityType;
import com.fiskmods.heroes.client.render.entity.effect.RenderShadowDome;
import com.fiskmods.heroes.client.render.projectile.ProjectileRenderHandler;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.texture.HeroTextureMap;
import com.fiskmods.heroes.client.texture.IconTextureMap;
import com.fiskmods.heroes.client.render.tile.RenderBulletPress;
import com.fiskmods.heroes.client.render.tile.RenderCreetleJar;
import com.fiskmods.heroes.client.render.tile.RenderDensityAnomaly;
import com.fiskmods.heroes.client.render.tile.RenderDisplayHologram;
import com.fiskmods.heroes.client.render.tile.RenderDisplayStand;
import com.fiskmods.heroes.client.render.tile.RenderPizza;
import com.fiskmods.heroes.client.render.tile.RenderPizzaBox;
import com.fiskmods.heroes.client.render.tile.RenderPizzaOven;
import com.fiskmods.heroes.client.render.tile.RenderSuitDatabase;
import com.fiskmods.heroes.client.render.tile.RenderSuitFabricator;
import com.fiskmods.heroes.client.render.tile.RenderTreadmill;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaOven;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.fiskmods.heroes.common.entity.projectile.EntityRottenTomato;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.heroes.common.gameboii.MCDisplayScreen;
import com.fiskmods.heroes.common.gameboii.MCGameboiiSystem;
import com.fiskmods.heroes.common.network.MessageBatfish;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.client.sound.MovingSoundColdGun;
import com.fiskmods.heroes.client.sound.MovingSoundSpodermen;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.util.SHReflection;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel do ClientProxy (1.7.10): lado cliente do proxy.
 * Entram aqui apenas o que compila e roda no 1.21.1; o restante tem lote próprio:
 * - registros de keybind, ClientInputHandler, ClientEventHandler e do GuiOverlay:
 *   já no construtor de FiskHeroes (registro por evento no 1.21.1);
 * - Book/PageParserSH, WidgetType/ManualRecipeVialArrow, TextureGetter,
 *   HeroEffectManager/HeroEffects, RenderProps, AngelicaCompat, handler
 *   Battlegear, ClientSuitHandler, ProjectileRenderHandler (F4g),
 *   EffectRenderHandler (F4k) e JSHeroesResources — lotes book/effects(JS)/render/packs;
 * - formatos de conquista ALL_SUITS/ALL_ARROWS e renderers de entidade/item/tile,
 *   texturas (HeroTextureMap/IconTextureMap), SHVillagers — lotes
 *   render/texture (Fase 4 resto/F7);
 * - playSound: ramos spodermen/cold_gun implementados (MovingSoundSpodermen/
 *   ColdGun, lote sound F4i); absorb/creetle_fly com os lotes tile/entity;
 *   openReloadScreen (GuiScreenReloading): lote gui;
 * - createSoundDispatcher (SoundDispatcherClient): lote pack/sons;
 *   getMarketplaceHandler (ClientMarketplaceHandler): lote marketplace (Fase 7);
 *   tickSuitEntity (ClientSuitHandler): lote render hero.
 */
public class ClientProxy extends CommonProxy {
   // fiel: GuiOverlay do HUD (campo estatico no original; criacao preguiçosa aqui
   // porque a construcao do mod pode preceder Minecraft.getInstance())
   public static com.fiskmods.heroes.client.gui.GuiOverlay guiOverlay;

   private final CommonProxy.IMovementInput movementInput = new ClientProxy.MovementInputClient();

   public static com.fiskmods.heroes.client.gui.GuiOverlay getGuiOverlay() {
      if (guiOverlay == null) {
         guiOverlay = new com.fiskmods.heroes.client.gui.GuiOverlay();
      }

      return guiOverlay;
   }

   public ClientProxy() {
   }

   // fiel: playSound original (ClientProxy cliente)
   @Override
   public void playSound(net.minecraft.world.entity.LivingEntity entity, String sound, float volume, float pitch, int... args) {
      if (entity == null) {
         entity = mc().player;
      }

      if ("spodermen".equals(sound)) {
         mc().getSoundManager().play(new MovingSoundSpodermen(entity, volume, pitch));
      } else if ("cold_gun".equals(sound)) {
         mc().getSoundManager().play(new MovingSoundColdGun(entity, SHSounds.ITEM_COLDGUN_BEAM_START));
         mc().getSoundManager().playDelayed(new MovingSoundColdGun.Loop(entity), 25);
      }
      // NOTA (lotes tile/entity): ramos "absorb" (MovingSoundAbsorb, shell
      // TileEntityDensityAnomaly) e "creetle_fly" (MovingSoundCreetleFly, shell
      // EntityCreetle) entram com os campos dessas shells nos seus lotes.
   }

   private static Minecraft mc() {
      return Minecraft.getInstance();
   }

   @Override
   public void preInit() {
      super.preInit();
      SHReflection.client();
      // fiel: SHKeyBinds.register() — no 1.21.1 via RegisterKeyMappingsEvent em FiskHeroes
      // fiel: registerEventHandler(ClientEventHandler/ClientInputHandler/guiOverlay) em FiskHeroes
      // NOTA (auditoria F4h): ClientRenderHandler é registrado uma única vez no ctor
      // cliente de FiskHeroes (como os demais handlers de cliente); registrar aqui
      // também duplicaria os listeners no EVENT_BUS.
      this.registerEventHandler(ProjectileRenderHandler.INSTANCE);
      this.registerEventHandler(EffectRenderHandler.INSTANCE);
      ArrowRendererManager.register(); // fiel: ClientProxy original (preInit)
      // NOTA (lotes book/effects/render/compat): demais registros do preInit original
      // (ver javadoc da classe) entram com suas classes.
   }

   @Override
   public void init() {
      super.init();
      // fiel: SHAchievements.ALL_SUITS/ALL_ARROWS com formatos de estatística — lote advancements (Fase 7)
      // fiel: ArrowRendererManager.register()/EquipmentRenderer.register() — lotes render
      SHResourceHandler.register();
      HeroTextureMap.register();
      IconTextureMap.register();
      // fiel: SHVillagers.registerClient() — lote villager
      // fiel: registerEntityRenderers()/registerItemRenderers()/registerTileRenderers() — lotes render (Fase 4 resto)
      // fiel: Engine.init(MCGameboiiSystem, MCDisplayScreen) + reloadResources + triggers Batfish (lote gameboii F5f)
      Engine.init(new MCGameboiiSystem(), new MCDisplayScreen());
      Engine.reloadResources();
      BatfishCartridge.INSTANCE.registerTrigger(0, () -> SHNetworkManager.wrapper.sendToServer(new MessageBatfish(0)));
      BatfishCartridge.INSTANCE.registerTrigger(1, () -> SHNetworkManager.wrapper.sendToServer(new MessageBatfish(1)));
      SHResourceHandler.INSTANCE.freezeLoading = false;
   }

   @Override
   public void postInit() {
      super.postInit();
      HeroPackEngine.INSTANCE.init(true, null);
   }

   // fiel: registerEntityRenderers() — no 1.21.1 via EntityRenderersEvent.RegisterRenderers;
   // os demais renderers do original entram com os lotes model/item/tile/hero
   public void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer(SHEntities.IRON_MAN.get(), RenderIronMan::new);
      event.registerEntityRenderer(SHEntities.SHADOW_DOME.get(), RenderShadowDome::new);
      // NOTA: EntityEarthquake ainda sem EntityType no port (registro no lote entities)
      event.registerEntityRenderer(SHEntities.TENTACLE.get(), RenderInvisible::new);
      // fiel: registros originais (ClientProxy 1.7.10) — lote F4j
      event.registerEntityRenderer(SHEntities.EARTH_CRACK.get(), RenderEarthCrack::new);
      event.registerEntityRenderer(SHEntities.SPELL_DUPLICATE.get(), RenderSpellDuplicate::new);
      event.registerEntityRenderer(SHEntities.SPEED_BLUR.get(), RenderSpeedBlur::new);
      event.registerEntityRenderer(SHEntities.GRAVITY_WAVE.get(), RenderGravityWave::new);
      event.registerEntityRenderer(SHEntities.GRAPPLE_ROPE.get(), RenderGrappleRope::new);
      event.registerEntityRenderer(SHEntities.FIRE_BLAST.get(), RenderFireBlast::new);
      event.registerEntityRenderer(SHEntities.GRAPPLING_HOOK.get(), RenderGrapplingHook::new);
      // fiel: um renderer por tipo de flecha truque (RenderTrickArrow despacha por ArrowType)
      SHEntities.ARROW_TYPES.values().forEach(holder -> event.registerEntityRenderer((EntityType)holder.get(), RenderTrickArrow::new));
      event.registerEntityRenderer(SHEntities.ROTTEN_TOMATO.get(), ctx -> new ThrownItemRenderer<EntityRottenTomato>(ctx, 1.0F, false)); // 1.21.1: item via getDefaultItem()
   }

   // fiel: bindTileEntitySpecialRenderer do original (ClientProxy 1.7.10) —
   // lote tile: os 11 renderers registrados pelos tipos do RegistryBuilder
   // fiel: registerItemRenderers() do original (ClientProxy 1.7.10) — lote F4p:
   // no 1.21.1 o registro e via RegisterClientExtensionsEvent no mod bus
   // fiel (lote hero-render): camada do modelo bipede de heroi p/ bake
   // tardio (EntityModelLayers) — o ctor do 1.7 criava o modelo inline
   public void registerLayerDefinitions(net.neoforged.neoforge.client.event.RegisterLayerDefinitionsEvent event) {
      event.registerLayerDefinition(
         com.fiskmods.heroes.client.model.ModelBipedMultiLayer.MODEL_LAYER,
         com.fiskmods.heroes.client.model.ModelBipedMultiLayer::createBodyLayer
      );
   }

   // fiel: SHResourceHandler.onResourceManagerReload do 1.7 (HeroRendererLoader
   // .load/loadTextures) — no 1.21.1 via RegisterClientReloadListenersEvent
   public void registerClientReloadListeners(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event) {
      event.addListener(new net.minecraft.server.packs.resources.SimpleReloadableResourceListener<Void>() {
         @Override
         protected Void prepare(net.minecraft.server.packs.resources.ResourceManager manager, net.minecraft.util.profiling.ProfilerFiller filler) {
            // fiel: onResourceManagerReload chamava load() na fase de leitura
            com.fiskmods.heroes.client.HeroRendererLoader.load(manager);
            return null;
         }

         @Override
         protected void apply(Void prepared, net.minecraft.server.packs.resources.ResourceManager manager, net.minecraft.util.profiling.ProfilerFiller filler) {
            // fiel: loadTextures logo apos o load (mesmo reload do 1.7)
            com.fiskmods.heroes.client.HeroRendererLoader.loadTextures(manager);
         }
      });
   }

   public void registerItemRenderers(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
      com.fiskmods.heroes.client.render.item.ItemClientRenderers.register(event);
   }

   public void registerBlockEntityRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityBulletPress>)RegistryBuilder.getTileType("TileEntityBulletPress"), RenderBulletPress::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityCreetleJar>)RegistryBuilder.getTileType("TileEntityCreetleJar"), RenderCreetleJar::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityDensityAnomaly>)RegistryBuilder.getTileType("TileEntityDensityAnomaly"), RenderDensityAnomaly::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityDisplayHologram>)RegistryBuilder.getTileType("TileEntityDisplayHologram"), RenderDisplayHologram::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityDisplayStand>)RegistryBuilder.getTileType("TileEntityDisplayStand"), RenderDisplayStand::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityPizza>)RegistryBuilder.getTileType("TileEntityPizza"), RenderPizza::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityPizzaBox>)RegistryBuilder.getTileType("TileEntityPizzaBox"), RenderPizzaBox::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityPizzaOven>)RegistryBuilder.getTileType("TileEntityPizzaOven"), RenderPizzaOven::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntitySuitDatabase>)RegistryBuilder.getTileType("TileEntitySuitDatabase"), RenderSuitDatabase::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntitySuitFabricator>)RegistryBuilder.getTileType("TileEntitySuitFabricator"), RenderSuitFabricator::new);
      event.registerBlockEntityRenderer((BlockEntityType<TileEntityTreadmill>)RegistryBuilder.getTileType("Treadmill"), RenderTreadmill::new);
   }

   @Override
   public Player getPlayer() {
      return mc().player;
   }

   @Override
   public boolean isClientPlayer(Object entity) {
      return entity == this.getPlayer();
   }

   @Override
   public float getRenderTick() {
      return ClientRenderHandler.renderTick;
   }

   // fiel: raycast do mouse sobre blocos e entidades (código vanilla 1.7.10 adaptado)
   @Override
   public HitResult getMouseOver(float partialTicks, float dist) {
      LocalPlayer player = mc().player;
      if (player == null || mc().level == null) {
         return null;
      }

      HitResult objectMouseOver = player.pick(dist, partialTicks, false);
      double d1 = dist;
      Vec3 vec3 = player.getEyePosition(partialTicks);
      if (objectMouseOver != null) {
         d1 = objectMouseOver.getLocation().distanceTo(vec3);
      }

      Vec3 vec31 = player.getViewVector(partialTicks);
      Vec3 vec32 = vec3.add(vec31.x * dist, vec31.y * dist, vec31.z * dist);
      Entity pointedEntity = null;
      Vec3 pointedPos = null;
      float f1 = 1.0F;
      AABB box = player.getBoundingBox().expandTowards(vec31.x * dist, vec31.y * dist, vec31.z * dist).inflate(f1, f1, f1);
      double d2 = d1;

      for (Entity entity : mc().level.getEntities(player, box)) {
         if (entity.canBeCollidedWith()) {
            float f2 = entity.getPickRadius();
            AABB axisalignedbb = entity.getBoundingBox().inflate(f2, f2, f2);
            Optional<Vec3> hit = axisalignedbb.clip(vec3, vec32);
            if (axisalignedbb.contains(vec3)) {
               if (0.0 < d2 || d2 == 0.0) {
                  pointedEntity = entity;
                  pointedPos = vec3;
                  d2 = 0.0;
               }
            } else if (hit.isPresent()) {
               double d3 = vec3.distanceTo(hit.get());
               if (d3 < d2 || d2 == 0.0) {
                  pointedEntity = entity;
                  pointedPos = hit.get();
                  d2 = d3;
               }
            }
         }
      }

      if (pointedEntity != null && (d2 < d1 || objectMouseOver == null)) {
         return new EntityHitResult(pointedEntity, pointedPos != null ? pointedPos : vec3);
      }

      return objectMouseOver;
   }

   // fiel: input de movimento do jogador local (MovementInputClient original)
   @Override
   public CommonProxy.IMovementInput getMovementInput() {
      return this.movementInput;
   }

   private class MovementInputClient implements CommonProxy.IMovementInput {
      private MovementInputClient() {
      }

      @Override
      public float forward() {
         LocalPlayer player = mc().player;
         return player != null ? player.input.forwardImpulse : 0.0F;
      }

      @Override
      public float strafe() {
         LocalPlayer player = mc().player;
         return player != null ? player.input.leftImpulse : 0.0F;
      }

      @Override
      public boolean jump() {
         LocalPlayer player = mc().player;
         return player != null && mc().options.keyJump.isDown(); // 1.21.1: Input sem campo jump
      }

      @Override
      public boolean sneak() {
         LocalPlayer player = mc().player;
         return player != null && mc().options.keyShift.isDown(); // 1.21.1: Input sem campo shift
      }
   }
}
